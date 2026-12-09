/*
 * @ (#) CategoryRepository.java    1.0     15/07/2026
 *
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.repository;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    15/07/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import swe.project.ecommercecore.modules.product.entity.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
    Category findByCategoryCode(String categoryCode);

    @Query(value = "SELECT * FROM categories WHERE deleted_at IS NOT NULL", nativeQuery = true)
    List<Category> findTrashedCategories();
}
