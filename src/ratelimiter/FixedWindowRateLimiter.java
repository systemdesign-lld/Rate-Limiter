package ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class FixedWindowRateLimiter implements RateLimiter {
    private final int maxRequestsPerWindow;
    private final long windowDurationMillis;
    private final Map<String, UserWindow> userWindows = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(long windowDurationMillis, int maxRequestsPerWindow) {
        if (maxRequestsPerWindow <= 0 || windowDurationMillis <= 0) {
            throw new IllegalArgumentException("maxRequestsPerWindow and windowDurationMillis must be > 0");
        }
        this.windowDurationMillis = TimeUnit.SECONDS.toMillis(windowDurationMillis); // window size in seconds
        this.maxRequestsPerWindow = maxRequestsPerWindow;
    }

    @Override
    public boolean allowRequest(String userId) {
        UserWindow userWindow = userWindows.computeIfAbsent(userId, k -> new UserWindow());  // putIfAbsent then get

        long currentTime = System.currentTimeMillis();

        synchronized (userWindow) {
            return userWindow.allowRequest(currentTime, windowDurationMillis, maxRequestsPerWindow);   // Object has its own state
        }
    }

    private static class UserWindow {
        private long windowStartTime;
        private int requestCount;

        public UserWindow() {
            this.windowStartTime = System.currentTimeMillis();
            this.requestCount = 0;
        }

        public void reset(long currentTime) {
            this.requestCount = 0;
            this.windowStartTime = currentTime;
        }

        public boolean allowRequest(long currentTime, long windowSize, int maxRequestsPerWindow) {
            if (currentTime - windowStartTime >= windowSize) {
                reset(currentTime);
            }

            return ++this.requestCount <= maxRequestsPerWindow;
        }
    }
}
