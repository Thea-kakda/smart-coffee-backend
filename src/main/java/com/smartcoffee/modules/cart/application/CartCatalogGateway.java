package com.smartcoffee.modules.cart.application;
import java.math.BigDecimal;
import java.util.*;
public interface CartCatalogGateway {
 ProductOffer product(UUID storeId,UUID productId);
 List<GroupRule> groupRules(UUID productId);
 record ProductOffer(UUID productId,String productCode,String productName,BigDecimal unitPrice,String currency,boolean available){}
 record GroupRule(UUID groupId,String groupName,String selectionType,int minimum,Integer maximum,List<OptionRule> options){}
 record OptionRule(UUID optionId,String optionName,BigDecimal additionalPrice,boolean active){}
}
