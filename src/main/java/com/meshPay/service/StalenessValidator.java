
package com.meshPay.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class StalenessValidator {

    // how far back a payment's createdAt can be before we treat it as stale/replayed
    private static final Duration MAX_AGE = Duration.ofHours(36);

    // small allowance for clock drift between the sender's device and our server --
    // without this, even a payment created "now" could look like it's from the
    // future if the sender's clock is a few minutes ahead of ours
    private static final Duration CLOCK_SKEW_ALLOWANCE = Duration.ofMinutes(5);

    public boolean isStale(Instant createdAt) {
        Instant now = Instant.now();
        Instant oldestAllowed = now.minus(MAX_AGE);
        Instant newestAllowed = now.plus(CLOCK_SKEW_ALLOWANCE);

        return createdAt.isBefore(oldestAllowed) || createdAt.isAfter(newestAllowed);
    }
}