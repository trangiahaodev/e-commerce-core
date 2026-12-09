/*
 * @ (#) Product.java    1.0     14/07/2026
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
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {"category", "variants"})
@Builder

@Entity
@Table(name = "products")
@SQLRestriction("deleted_at IS NULL")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String productId;

    @Column(unique = true, nullable = false, updatable = false)
    private String productCode;
    private String productName;
    private String description;
    private String brand;
    private double basePrice;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String imageUrl;

    // Link to the Category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    // Link to ProductVariant
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductVariant> variants;

    // Soft delete
    private boolean isActive;
    private LocalDateTime deletedAt;

    // Fetching product at HomePage
    private boolean isSeasonal;
    private boolean isRecommended;
    private double rating;
    private int salesCount;

    // ProductListingPage fields
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "product_certifications",
            joinColumns = @JoinColumn(name = "product_id")
    )
    @Column(name = "certification")
    private List<String> certifications;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "product_diets",
            joinColumns = @JoinColumn(name = "product_id")
    )
    @Column(name = "diet")
    private List<String> diets;
}
