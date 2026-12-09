/*
 * @ (#) SeedCategoryDto.java    1.0     21/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto.seed;


import lombok.*;

import java.util.List;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    21/07/2026
 */

public record SeedCategoryDto(
    String categoryName,
    List<SeedProductDto> products
) {}
