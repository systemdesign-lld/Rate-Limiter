package ratelimiter;

public enum RateLimiterType {
    FIXED_WINDOW {
        public RateLimiter create(RateLimiterConfig config) {
            return new FixedWindowRateLimiter(
                    config.getFixedWindowDurationMillis(),
                    config.getFixedWindowMaxRequestsPerWindow());
        }
    },
    SLIDING_WINDOW {
        public RateLimiter create(RateLimiterConfig config) {
            return new SlidingWindowRateLimiter(
                    config.getSlidingWindowMaxRequestsPerWindow(),
                    config.getSlidingWindowDurationSeconds()
            );
        }
    },
    TOKEN_BUCKET {
        public RateLimiter create(RateLimiterConfig config) {
            return new TokenBucketRateLimiter(
                    config.getTokenBucketRefillRatePerSecond(),
                    config.getTokenBucketCapacity()
            );
        }
    },
    LEAKY_BUCKET {
        public RateLimiter create(RateLimiterConfig config) {
            return new LeakyBucketRateLimiter(
                    config.getLeakyBucketLeakRatePerSecond(),
                    config.getLeakyBucketCapacity()
            );
        }
    };


    public abstract RateLimiter create(RateLimiterConfig config);
}
