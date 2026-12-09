/*
 * @ (#) Category.java    1.0     14/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.List;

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
@ToString(exclude = {"parentCategory", "subCategories"})
@Builder

@Entity
@Table(name = "categories")
@SQLRestriction("deleted_at IS NULL")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Category {
    // 1. Surrogate key (for communicating with database/machine)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String categoryId;

    // 2. Business Key (for communicating with users)
    @Column(unique = true, nullable = false, updatable = false)
    private String categoryCode;
    private String categoryName;
    private String slug;
    private boolean isActive;

    // Self-referencing Foreign Key
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private Category parentCategory;

    // Traverse downwards from a parent to its children
    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL)
    private List<Category> subCategories;

    private LocalDateTime deletedAt;
}
