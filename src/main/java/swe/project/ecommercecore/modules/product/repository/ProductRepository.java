/*
 * @ (#) ProductRepository.java    1.0     18/07/2026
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
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import swe.project.ecommercecore.modules.product.entity.Product;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    Optional<Product> findByProductCode(String productCode);

    @Query(value = "SELECT * FROM products WHERE deleted_at IS NOT NULL", nativeQuery = true)
    List<Product> findTrashedProducts();

    List<Product> findByIsActiveTrueAndIsSeasonalTrue();

    List<Product> findByIsActiveTrueAndIsRecommendedTrue();

    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.rating DESC")
    List<Product> findTopRatedProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.salesCount DESC")
    List<Product> findTrendingProducts(Pageable pageable);
}
