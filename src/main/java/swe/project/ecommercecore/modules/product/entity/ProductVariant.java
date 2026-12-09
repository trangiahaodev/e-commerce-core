/*
 * @ (#) ProductVariant.java    1.0     14/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    14/07/2026
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {"attributes", "product"})
@Builder

@Entity
@Table(name = "product_variants")
@SQLRestriction("deleted_at IS NULL")
public class ProductVariant {
    // 1. Surrogate key (for communicating with database/machine)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String productVariantId;

    // 2. Business Key (for communicating with users)
    // In this case it is SKU (Stock Keeping Unit) e.g: TSHIRT-RED-XL
    @Column(unique = true, nullable = false, updatable = false)
    private String sku;
    private double price;
    private boolean isActive;

    // The PostgreSQL JSONB implementation
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> attributes;

    // Link back to the parent Product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @JsonIgnore
    private Product product;

    private LocalDateTime deletedAt;
}
