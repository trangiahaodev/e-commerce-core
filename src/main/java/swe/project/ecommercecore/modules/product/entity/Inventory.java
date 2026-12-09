/*
 * @ (#) Inventory.java    1.0     14/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.entity;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    14/07/2026
 */

import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {"productVariant"})
@Builder

@Entity
@Table(name = "inventories")
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String inventoryId;

    private int availableQuantity;
    private int reservedQuantity;

    // Optimistic Locking for high-concurrency checkouts
    @Version
    private Long version;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;
}
