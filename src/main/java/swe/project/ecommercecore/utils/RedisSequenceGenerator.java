/*
 * @ (#) StringRedisTemplate.java    1.0     13/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.utils;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    13/07/2026
 */

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisSequenceGenerator {
    private final StringRedisTemplate redisTemplate;

    public RedisSequenceGenerator(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Generates a sequential unique ID for a given sequence name
    public long generateSequence(String sequenceName) {
        // opsForValue().increment() maps directly to Redis INCR. It is 100% atomic.
        // If the key doesn't exist, Redis automatically creates it at 0, then increments to 1.
        return redisTemplate.opsForValue().increment(sequenceName);
    }

    // Generates a sequence with an initial starting value if the key does not exist
    public long generateSequenceWithInitialValue(String sequenceName, long initialValue) {
        // setIfAbsent maps to Redis SETNX. It will only set the value if the key is completely missing.
        // If two threads hit this at the exact same millisecond, only the first one succeeds.
        redisTemplate.opsForValue().setIfAbsent(sequenceName, String.valueOf(initialValue));
        return redisTemplate.opsForValue().increment(sequenceName);
    }
}
