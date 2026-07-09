package ratelimiter;

import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class LeakyBucketRateLimiter implements RateLimiter{
    private final int leakRatePerSecond;
    private final int bucketCapacity;
    private final Map<String, LeakyBucket> userLeakyBuckets = new ConcurrentHashMap<>() ;

    public LeakyBucketRateLimiter(int leakRatePerSecond, int bucketCapacity) {
        if (leakRatePerSecond <= 0 || bucketCapacity <= 0) {
            throw new IllegalArgumentException("leakRatePerSecond or bucketCapacity must be > 0");
        }
        this.leakRatePerSecond = leakRatePerSecond;
        this.bucketCapacity = bucketCapacity;
    }

    @Override
    public boolean allowRequest(String userId) {
        long currentTimeMillis = System.currentTimeMillis();
        LeakyBucket bucket = userLeakyBuckets.computeIfAbsent(userId, k -> new LeakyBucket(leakRatePerSecond, currentTimeMillis, bucketCapacity));
        synchronized (bucket) {
            return bucket.allowRequest(currentTimeMillis);
        }
    }

    private static class LeakyBucket {
        private final int leakRatePerSecond;
        private long lastLeakTimeMillis;
        private int leakCount;   // current water level
        private final int bucketCapacity;

        public LeakyBucket(int leakRatePerSecond, long currentTimeMillis, int bucketCapacity) {
            this.leakRatePerSecond = leakRatePerSecond;
            this.lastLeakTimeMillis = currentTimeMillis;
            this.bucketCapacity = bucketCapacity;
        }

        public boolean allowRequest(long currentTimeMillis) {
            int requestsFulfilled = leakBucket(currentTimeMillis);

            leakCount = Math.max(0, leakCount - requestsFulfilled);

            if (leakCount < bucketCapacity) {
                leakCount++;
                return true;
            }
            return false;
        }

        private int leakBucket(long currentTimeMillis) {
            long elapsedTimeMillis = currentTimeMillis - lastLeakTimeMillis;
            long elapsedTimeSeconds = TimeUnit.MILLISECONDS.toSeconds(elapsedTimeMillis);
            int requestsFilled = (int)elapsedTimeSeconds * leakRatePerSecond;

            if (requestsFilled > 0) {
                lastLeakTimeMillis += elapsedTimeSeconds * 1000L;
            }

            return requestsFilled;
        }

    }
}
