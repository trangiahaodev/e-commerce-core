/*
 * @ (#) UserCodeGeneratorService.java    1.0     22/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.utils;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    22/06/2026
 */

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class UserCodeGeneratorService {
    private final RedisSequenceGenerator redisSequenceGenerator;

    public UserCodeGeneratorService(RedisSequenceGenerator redisSequenceGenerator) {
        this.redisSequenceGenerator = redisSequenceGenerator;
    }

    public String generateUserCode() {
        // 1. Call Redis Sequence Generator
        long currentSeq = redisSequenceGenerator.generateSequence("user_sequence");

        // 2. Format date
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));

        // 3. Format into 10-digit sequence, if it's missing, automatically adds a zero as a prefix
        String sequencePart = String.format("%010d", currentSeq);

        // 4. Combining
        return "U" + datePart + sequencePart;
    }
}
