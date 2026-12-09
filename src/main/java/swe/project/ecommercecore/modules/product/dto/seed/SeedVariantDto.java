/*
 * @ (#) SeedVariantDto.java    1.0     21/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.dto.seed;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    21/07/2026
 */

import java.math.BigDecimal;
import java.util.Map;

public record SeedVariantDto(
    BigDecimal price,
    Integer stockQuantity,
    Map<String, Object> attributes
) {}
