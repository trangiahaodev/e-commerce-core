/*
 * @ (#) CategoryCodeGeneratorService.java    1.0     15/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.utils;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    15/07/2026
 */

import org.springframework.stereotype.Service;

@Service
public class ProductCodeGeneratorService {
    private final RedisSequenceGenerator redisSequenceGenerator;

    public ProductCodeGeneratorService(RedisSequenceGenerator redisSequenceGenerator) {
        this.redisSequenceGenerator = redisSequenceGenerator;
    }

    public String generateProductCode() {
        // 1. Call Redis Sequence Generator
        long currentSeq = redisSequenceGenerator.generateSequence("product_sequence");

        // 2. Ten digits padding
        String sequencePart = String.format("%010d", currentSeq);

        return "PRD-" + sequencePart;
    }
}
