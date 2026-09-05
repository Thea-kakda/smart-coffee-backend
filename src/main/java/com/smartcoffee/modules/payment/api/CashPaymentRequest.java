package com.smartcoffee.modules.payment.api;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record CashPaymentRequest(@NotNull UUID orderId, @NotNull UUID storeId,
        @NotNull @DecimalMin("0.0001") BigDecimal amountReceived, @NotBlank String tenderCurrency,
        @DecimalMin("0.00000001") BigDecimal exchangeRate) {
}
