package com.smartcoffee.modules.cart.application;
import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.catalog.domain.StoreProductId;
import com.smartcoffee.modules.catalog.persistence.*;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class JpaCartCatalogGateway implements CartCatalogGateway {
 private final ProductRepository products; private final StoreProductRepository storeProducts; private final CustomizationGroupRepository groups; private final CustomizationOptionRepository options;
 public JpaCartCatalogGateway(ProductRepository p,StoreProductRepository s,CustomizationGroupRepository g,CustomizationOptionRepository o){products=p;storeProducts=s;groups=g;options=o;}
 @Transactional(readOnly=true) public ProductOffer product(UUID storeId,UUID productId){var p=products.findByIdAndActiveTrue(productId).orElseThrow(()->new ResourceNotFoundException("Product not found"));var sp=storeProducts.findById(new StoreProductId(storeId,productId)).orElseThrow(()->new ResourceNotFoundException("Product is not offered by this store"));var price=sp.overridePrice()==null?p.basePrice():sp.overridePrice();return new ProductOffer(p.id(),p.code(),p.name(),price,p.currencyCode(),sp.available());}
 @Transactional(readOnly=true) public List<GroupRule> groupRules(UUID productId){return groups.findForProduct(productId).stream().map(g->new GroupRule(g.id(),g.name(),g.selectionType().name(),g.minimumSelections(),g.maximumSelections(),options.findByGroupIdAndActiveTrueOrderByDisplayOrderAscNameAsc(g.id()).stream().map(o->new OptionRule(o.id(),o.name(),o.additionalPrice(),o.active())).toList())).toList();}
}
