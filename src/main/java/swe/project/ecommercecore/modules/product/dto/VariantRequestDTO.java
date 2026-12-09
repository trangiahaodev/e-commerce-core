/*
 * @ (#) VariantRequestDTO.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString
@Builder
public class VariantRequestDTO {
    @Min(0)
    private double price;
    private boolean isActive = true;
    @NotNull
    private Map<String, Object> attributes;
    @Min(0)
    private int initialStockQuantity;
}
