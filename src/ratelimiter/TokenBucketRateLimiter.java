package ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketRateLimiter implements RateLimiter{
    private final int refillRatePerSecond;
    private final int capacity;
    private final Map<String, UserTokenBucket> tokenBuckets = new ConcurrentHashMap<>();

    public TokenBucketRateLimiter(int refillRatePerSecond, int capacity) {
        if (refillRatePerSecond <= 0 || capacity <= 0) {
            throw new IllegalArgumentException("refillRatePerSecond and capacity must be > 0");
        }
        this.refillRatePerSecond = refillRatePerSecond;
        this.capacity = capacity;
    }

    @Override
    public boolean allowRequest(String userId) {
        UserTokenBucket tokenBucket = tokenBuckets.computeIfAbsent(userId, k -> new UserTokenBucket(capacity));
        long currentTime = System.currentTimeMillis();
        synchronized (tokenBucket) {
            return tokenBucket.allowRequest(currentTime, refillRatePerSecond);
        }
    }

    private static class UserTokenBucket {
        private long lastRefillTimeStamp;
        private int availableTokens;
        private final int capacity;

        UserTokenBucket(int capacity) {
            this.lastRefillTimeStamp = System.currentTimeMillis();
            this.capacity = this.availableTokens = capacity;
        }

        public boolean allowRequest(long currentTimeMillis, int refillRatePerSecond) {
            refill(currentTimeMillis, refillRatePerSecond);
            return availableTokens --> 0;
        }

        private void refill(long currentTimeMillis, int refillRatePerSecond) {
            long duration = (currentTimeMillis - lastRefillTimeStamp) / 1000;
            if (duration > 0) {
                int tokensToAdd = (int) duration * refillRatePerSecond;
                availableTokens =  Math.min(availableTokens + tokensToAdd, capacity);
                lastRefillTimeStamp += duration * 1000;
            }
        }
    }
}
