package com.smartcoffee.modules.catalog.persistence;
import com.smartcoffee.modules.catalog.domain.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface StoreProductRepository extends JpaRepository<StoreProduct,StoreProductId> {
 @Query(value="""
 select p.product_id as productId,p.product_code as productCode,p.category_id as categoryId,c.category_name as categoryName,
 p.product_name as productName,p.description as description,p.image_object_key as imageObjectKey,
 coalesce(sp.override_price,p.base_price) as price,p.currency_code as currencyCode,
 (sp.available and (sp.sold_out_until is null or sp.sold_out_until < current_timestamp)) as available,
 p.preparation_minutes as preparationMinutes,p.customizable as customizable
 from catalog.store_products sp join catalog.products p on p.product_id=sp.product_id
 join catalog.product_categories c on c.category_id=p.category_id
 where sp.store_id=:storeId and p.active=true and c.active=true
 and (:categoryId is null or p.category_id=:categoryId)
 and (:availableOnly=false or (sp.available=true and (sp.sold_out_until is null or sp.sold_out_until<current_timestamp)))
 and (:search='' or lower(p.product_name) like lower(concat('%',:search,'%')) or lower(p.product_code) like lower(concat('%',:search,'%')))
 order by p.product_name asc
 """, countQuery="""
 select count(*) from catalog.store_products sp join catalog.products p on p.product_id=sp.product_id
 join catalog.product_categories c on c.category_id=p.category_id
 where sp.store_id=:storeId and p.active=true and c.active=true
 and (:categoryId is null or p.category_id=:categoryId)
 and (:availableOnly=false or (sp.available=true and (sp.sold_out_until is null or sp.sold_out_until<current_timestamp)))
 and (:search='' or lower(p.product_name) like lower(concat('%',:search,'%')) or lower(p.product_code) like lower(concat('%',:search,'%')))
 """, nativeQuery=true)
 Page<CatalogProductProjection> catalog(@Param("storeId")UUID storeId,@Param("search")String search,@Param("categoryId")UUID categoryId,@Param("availableOnly")boolean availableOnly,Pageable pageable);
 Optional<StoreProduct> findById(StoreProductId id);
}
