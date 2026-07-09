import ratelimiter.RateLimiter;
import ratelimiter.RateLimiterConfig;
import ratelimiter.RateLimiterFactory;
import ratelimiter.RateLimiterType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public static void loadThreadTest(RateLimiter rateLimiter) throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(10);

        Runnable r1 = () -> {
            for (int i = 1; i <= 100; i++) {
                try {
                    boolean result = rateLimiter.allowRequest("user-1");
                    System.out.println("Allow user-1: " + result);
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        Runnable r2 = () -> {
            for (int i = 1; i <= 100; i++) {
                try {
                    boolean result = rateLimiter.allowRequest("user-1");
                    System.out.println("Allow user-2: " + result);
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        Runnable r3 = () -> {
            for (int i = 1; i <= 100; i++) {
                try {
                    boolean result = rateLimiter.allowRequest("user-1");
                    System.out.println("Allow user-1: " + result);
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        executorService.submit(r1);
        executorService.submit(r2);
        executorService.submit(r3);

        executorService.shutdown();
    }

    public static void main(String[] args) throws InterruptedException {
        RateLimiterConfig config = new RateLimiterConfig();

        config.setFixedWindowParams(5, 3);
        config.setSlidingWindowParams(3, 5);
        config.setTokenBucketParams(1, 5);
        config.setLeakyBucketParams(2, 5);

        RateLimiter fixedWindow = RateLimiterFactory.createRateLimiter(RateLimiterType.FIXED_WINDOW, config);
        RateLimiter slidingWindow = RateLimiterFactory.createRateLimiter(RateLimiterType.SLIDING_WINDOW, config);
        RateLimiter tokenBucket = RateLimiterFactory.createRateLimiter(RateLimiterType.TOKEN_BUCKET, config);
        RateLimiter leakyBucket = RateLimiterFactory.createRateLimiter(RateLimiterType.LEAKY_BUCKET, config);

        loadThreadTest(fixedWindow);
    }
}