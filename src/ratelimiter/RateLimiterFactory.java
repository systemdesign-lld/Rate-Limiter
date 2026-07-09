package ratelimiter;

public class RateLimiterFactory {
    public static RateLimiter createRateLimiter(RateLimiterType rateLimiterType, RateLimiterConfig rateLimiterConfig) {
        return rateLimiterType.create(rateLimiterConfig);
    }
}
