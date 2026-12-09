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
public class CategoryCodeGeneratorService {
    private final RedisSequenceGenerator redisSequenceGenerator;

    public CategoryCodeGeneratorService(RedisSequenceGenerator redisSequenceGenerator) {
        this.redisSequenceGenerator = redisSequenceGenerator;
    }

    public String generateCategoryCode() {
        // 1. Call Redis Sequence Generator
        long currentSeq = redisSequenceGenerator.generateSequence("category_sequence");

        // 2. Six digits padding
        String sequencePart = String.format("%06d", currentSeq);

        return "CAT-" + sequencePart;
    }
}
