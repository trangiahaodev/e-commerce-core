/*
 * @ (#) InventoryRepository.java    1.0     18/07/2026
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
import swe.project.ecommercecore.modules.product.entity.Inventory;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, String> {
    Optional<Inventory> findByProductVariant_Sku(String sku);
}
