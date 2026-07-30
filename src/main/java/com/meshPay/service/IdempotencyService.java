
package com.meshPay.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class IdempotencyService {

    // how long we "remember" a payment id before allowing it to be reprocessed --
    // gives the mesh enough time to fully deliver even on a slow/delayed path
    private static final Duration IDEMPOTENCY_WINDOW = Duration.ofHours(24);

    private static final String KEY_PREFIX = "payment:processed:";

    private final RedisTemplate<String, String> redisTemplate;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Attempts to atomically "claim" a payment id as being processed.
    // Returns true if this is the FIRST time we've seen this id (safe to proceed).
    // Returns false if it's already been claimed (this is a duplicate delivery).
    public boolean claimPayment(UUID paymentId) {
        String key = KEY_PREFIX + paymentId;

        // setIfAbsent maps directly to Redis's SET key value NX EX seconds --
        // this whole check-and-set happens as one atomic operation on Redis's side,
        // so two near-simultaneous requests can never both "win" the claim.
        Boolean wasSet = redisTemplate.opsForValue()
                .setIfAbsent(key, "true", IDEMPOTENCY_WINDOW);

        return Boolean.TRUE.equals(wasSet);
    }

    public boolean isDuplicate(UUID paymentId) {
        return !claimPayment(paymentId);
    }
}