/*
 * @ (#) ProductResponseDTO.java    1.0     30/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    30/07/2026
 */

import lombok.*;

import java.util.List;

@Builder
public record ProductResponseDTO (
    String productCode,
    String productName,
    String description,
    String brand,
    double basePrice,
    String imageUrl,
    boolean isSeasonal,
    boolean isRecommended,
    double rating,
    int salesCount,
    List<String> certifications,
    List<String> diets
) {}
