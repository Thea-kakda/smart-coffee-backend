package com.smartcoffee.modules.ordering.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcoffee.common.exception.*;
import com.smartcoffee.infrastructure.idempotency.*;
import com.smartcoffee.infrastructure.messaging.*;
import com.smartcoffee.infrastructure.messaging.outbox.OutboxEventWriter;
import com.smartcoffee.modules.cart.application.CurrentCustomerResolver;
import com.smartcoffee.modules.cart.domain.Cart;
import com.smartcoffee.modules.cart.domain.CartItem;

import com.smartcoffee.modules.cart.persistence.CartRepository;
import com.smartcoffee.modules.inventory.application.InventoryReservationService;
import com.smartcoffee.modules.ordering.api.*;
import com.smartcoffee.modules.ordering.domain.FulfillmentType;
import com.smartcoffee.modules.ordering.domain.Order;
import com.smartcoffee.modules.ordering.domain.OrderItem;
import com.smartcoffee.modules.ordering.domain.OrderItemCustomization;
import com.smartcoffee.modules.ordering.persistence.OrderRepository;
import com.smartcoffee.modules.organization.persistence.StoreRepository;
import com.smartcoffee.modules.recipe.application.RecipeDemandService;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderCheckoutService {
    private final CartRepository carts;
    private final OrderRepository orders;
    private final CheckoutCatalogPort catalog;
    private final RecipeDemandService recipes;
    private final InventoryReservationService inventory;
    private final CurrentCustomerResolver customers;
    private final StoreRepository stores;
    private final OrderNumberGenerator numbers;
    private final OrderMapper mapper;
    private final IdempotencyService idem;
    private final CanonicalRequestHasher hasher;
    private final OutboxEventWriter outbox;
    private final ObjectMapper json;

    public OrderCheckoutService(CartRepository c, OrderRepository o, CheckoutCatalogPort cat, RecipeDemandService r,
            InventoryReservationService i, CurrentCustomerResolver cu, StoreRepository s, OrderNumberGenerator n,
            OrderMapper m, IdempotencyService id, CanonicalRequestHasher h, OutboxEventWriter out, ObjectMapper j) {
        carts = c;
        orders = o;
        catalog = cat;
        recipes = r;
        inventory = i;
        customers = cu;
        stores = s;
        numbers = n;
        mapper = m;
        idem = id;
        hasher = h;
        outbox = out;
        json = j;
    }

    @Transactional
    public OrderResponse checkout(UUID userId, UUID idempotencyKey, CreateOrderRequest request) {
        UUID customer = customers.customerId(userId);
        String hash = hasher.hash(request);
        var claim = idem.claim("ORDER_CREATE", "USER", userId, idempotencyKey, hash, Duration.ofDays(7));
        if (claim.status() == IdempotencyStatus.COMPLETED) {
            try {
                return json.readValue(claim.responseBody(), OrderResponse.class);
            } catch (Exception e) {
                throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot replay response");
            }
        }
        Cart cart = carts.lockOwned(request.cartId(), customer)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.requireActive();
        if (cart.items().isEmpty())
            throw new ConflictException("EMPTY_CART", "Cart is empty");
        if (orders.existsByCartId(cart.id()))
            throw new ConflictException("CART_ALREADY_CHECKED_OUT", "Cart already checked out");
        FulfillmentType fulfillment;
        try {
            fulfillment = FulfillmentType.valueOf(request.fulfillmentType());
        } catch (Exception e) {
            throw new ValidationException("Invalid fulfillment type");
        }
        var store = stores.findByIdAndActiveTrue(cart.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
        List<OrderItem> items = new ArrayList<>();
        List<RecipeDemandService.ProductDemand> recipeDemand = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO, tax = BigDecimal.ZERO;
        for (CartItem ci : cart.items()) {
            var selected = ci.customizations().stream()
                    .map(x -> new CheckoutCatalogPort.SelectedOption(x.groupId(), x.optionId(), x.quantity())).toList();
            var valid = catalog.validate(cart.storeId(), ci.productId(), ci.quantity(), selected);
            if (!valid.currency().equals(cart.currencyCode()))
                throw new ConflictException("CURRENCY_MISMATCH", "Currency changed");
            if (valid.basePrice().compareTo(ci.unitBasePrice()) != 0
                    || valid.customizationPrice().compareTo(ci.unitCustomizationPrice()) != 0)
                throw new ConflictException("PRICE_CHANGED", "Catalog price changed");
            BigDecimal lineBeforeTax = valid.basePrice().add(valid.customizationPrice())
                    .multiply(BigDecimal.valueOf(ci.quantity()));
            BigDecimal lineTax = lineBeforeTax.multiply(valid.taxRate()).setScale(4, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineBeforeTax.add(lineTax);
            var custom = valid.options().stream().map(x -> new OrderItemCustomization(x.groupId(), x.optionId(),
                    x.groupName(), x.optionName(), x.price(), x.quantity())).toList();
            items.add(new OrderItem(valid.productId(), null, valid.stationCode(), valid.code(), valid.name(),
                    ci.quantity(), valid.basePrice(), valid.customizationPrice(), lineTax, lineTotal, ci.note(),
                    custom));
            subtotal = subtotal.add(lineBeforeTax);
            tax = tax.add(lineTax);
            recipeDemand.add(new RecipeDemandService.ProductDemand(valid.productId(), ci.quantity()));
        }
        BigDecimal total = subtotal.add(tax).setScale(4, RoundingMode.HALF_UP);
        Order order = orders.save(Order.create(numbers.next(store.code()), cart.storeId(), customer, cart.id(),
                fulfillment, cart.currencyCode(), subtotal, tax, total, items));
        Map<UUID, BigDecimal> demand = recipes.calculate(recipeDemand);
        inventory.reserve(cart.storeId(), order.id(), demand, Duration.ofMinutes(15));
        cart.checkout();
        var payload = json.createObjectNode().put("orderId", order.id().toString()).put("orderNumber", order.number())
                .put("storeId", order.storeId().toString()).put("customerId", customer.toString())
                .put("status", order.status().name()).put("totalAmount", order.total().toPlainString())
                .put("currencyCode", order.currency());
        outbox.append(new EventEnvelope(UUID.randomUUID(), EventTypes.ORDER_PLACED, 1, "ORDER", order.id(),
                order.storeId(), Instant.now(), null, null, payload), "order.placed.v1");
        OrderResponse response = mapper.response(order, false);
        try {
            claim.complete(201, json.writeValueAsString(response));
        } catch (Exception e) {
            throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot store response");
        }
        return response;
    }
}
