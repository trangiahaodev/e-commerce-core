/*
 * @ (#) CategoryDTO.java    1.0     15/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    15/07/2026
 */

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString
@Builder
public class CategoryRequestDTO {
    @NotBlank(message = "Category name is required")
    private String categoryName;

    private String slug;
    private boolean isActive = true;

    private String parentCategoryCode;
}
