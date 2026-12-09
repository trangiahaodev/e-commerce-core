/*
 * @ (#) ProductRequestDTO.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString
@Builder
public class ProductRequestDTO {
    @NotBlank(message = "Product name is required")
    private String productName;
    private String description;
    private String brand;
    @Min(0)
    private double basePrice;
    @NotBlank
    private String categoryCode;
}
