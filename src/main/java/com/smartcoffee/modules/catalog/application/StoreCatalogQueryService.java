package com.smartcoffee.modules.catalog.application;

import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.catalog.api.*;
import com.smartcoffee.modules.catalog.domain.StoreProductId;
import com.smartcoffee.modules.catalog.persistence.*;
import com.smartcoffee.modules.organization.persistence.StoreRepository;
import java.util.UUID;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreCatalogQueryService {
    private final StoreRepository stores;
    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final StoreProductRepository storeProducts;
    private final ProductCustomizationQueryService customizations;
    private final CatalogImageUrlResolver images;

    public StoreCatalogQueryService(StoreRepository stores, ProductRepository products,
            ProductCategoryRepository categories, StoreProductRepository storeProducts,
            ProductCustomizationQueryService customizations, CatalogImageUrlResolver images) {
        this.stores = stores;
        this.products = products;
        this.categories = categories;
        this.storeProducts = storeProducts;
        this.customizations = customizations;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> list(UUID storeId, String search, UUID categoryId, boolean availableOnly,
            int page, int size) {
        requireStore(storeId);
        return storeProducts
                .catalog(storeId, search == null ? "" : search.trim(), categoryId, availableOnly,
                        PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100)))
                .map(p -> new ProductSummaryResponse(p.getProductId(), p.getProductCode(), p.getCategoryId(),
                        p.getCategoryName(), p.getProductName(), p.getDescription(),
                        images.resolvePublic(p.getImageObjectKey()), p.getPrice(), p.getCurrencyCode(),
                        p.getAvailable(), p.getPreparationMinutes(), p.getCustomizable()));
    }

    @Transactional(readOnly = true)
    public ProductDetailsResponse details(UUID storeId, UUID productId) {
        requireStore(storeId);
        var product = products.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        var storeProduct = storeProducts.findById(new StoreProductId(storeId, productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product is not offered by this store"));
        var category = categories.findByIdAndActiveTrue(product.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        var price = storeProduct.overridePrice() == null ? product.basePrice() : storeProduct.overridePrice();
        return new ProductDetailsResponse(product.id(), product.code(), category.id(), category.name(), product.name(),
                product.description(), images.resolvePublic(product.imageObjectKey()), price, product.currencyCode(),
                storeProduct.available(), product.preparationMinutes(), customizations.forProduct(productId));
    }

    private void requireStore(UUID id) {
        if (stores.findByIdAndActiveTrue(id).isEmpty())
            throw new ResourceNotFoundException("Store not found");
    }
}
