package ratelimiter;

// use builder pattern here
public class RateLimiterConfig {
    // fixed sized window
    private long fixedWindowDurationMillis;
    private int fixedWindowMaxRequestsPerWindow;

    public void setFixedWindowParams(long windowDurationMillis, int maxRequestsPerWindow){
        this.fixedWindowDurationMillis = windowDurationMillis;
        this.fixedWindowMaxRequestsPerWindow = maxRequestsPerWindow;
    }

    public long getFixedWindowDurationMillis() {
        return fixedWindowDurationMillis;
    }

    public int getFixedWindowMaxRequestsPerWindow() {
        return fixedWindowMaxRequestsPerWindow;
    }


    // sliding window
    private int slidingWindowMaxRequestsPerWindow;
    private long slidingWindowDurationSeconds;

    public void setSlidingWindowParams(int maxRequestsPerWindow, long windowDurationSeconds){
        this.slidingWindowMaxRequestsPerWindow = maxRequestsPerWindow;
        this.slidingWindowDurationSeconds = windowDurationSeconds;
    }

    public long getSlidingWindowDurationSeconds() {
        return slidingWindowDurationSeconds;
    }

    public int getSlidingWindowMaxRequestsPerWindow() {
        return slidingWindowMaxRequestsPerWindow;
    }


    // token bucket
    private int tokenBucketRefillRatePerSecond;
    private int tokenBucketCapacity;

    public void setTokenBucketParams(int refillRatePerSecond, int capacity) {
        this.tokenBucketRefillRatePerSecond = refillRatePerSecond;
        this.tokenBucketCapacity = capacity;
    }

    public int getTokenBucketRefillRatePerSecond() {
        return tokenBucketRefillRatePerSecond;
    }

    public int getTokenBucketCapacity() {
        return tokenBucketCapacity;
    }


    // leaky bucket
    private int leakyBucketLeakRatePerSecond;
    private int leakyBucketCapacity;

    public void setLeakyBucketParams(int leakRatePerSecond, int capacity) {
        this.leakyBucketLeakRatePerSecond = leakRatePerSecond;
        this.leakyBucketCapacity = capacity;
    }

    public int getLeakyBucketLeakRatePerSecond() {
        return leakyBucketLeakRatePerSecond;
    }

    public int getLeakyBucketCapacity() {
        return leakyBucketCapacity;
    }
}
