/*
 * @ (#) ProductVariantRepository.java    1.0     18/07/2026
 *
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.repository;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import swe.project.ecommercecore.modules.product.entity.ProductVariant;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    Optional<ProductVariant> findBySku(String sku);

    // Fetches all active variants for a parent product
    List<ProductVariant> findByProduct_ProductCode(String productCode);

    @Query(value = "SELECT * FROM product_variants WHERE deleted_at IS NOT NULL", nativeQuery = true)
    List<ProductVariant> findTrashedVariants();
}
