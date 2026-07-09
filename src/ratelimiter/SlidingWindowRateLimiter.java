package ratelimiter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class SlidingWindowRateLimiter implements RateLimiter {
    private final int maxRequestsPerWindow;
    private final long windowDurationMillis;
    private final Map<String, UserSlidingWindow> userRequestLogs = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequestsPerWindow, long windowDurationSeconds) {
        if (maxRequestsPerWindow <= 0 || windowDurationSeconds <= 0) {
            throw new IllegalArgumentException("maxRequestsPerWindow and windowDurationSeconds must be > 0");
        }
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowDurationMillis = TimeUnit.SECONDS.toMillis(windowDurationSeconds);
    }

    @Override
    public boolean allowRequest(String userId) {
        UserSlidingWindow userSlidingWindow = userRequestLogs.computeIfAbsent(userId, k -> new UserSlidingWindow());
        long currentTime = System.currentTimeMillis();
        synchronized (userSlidingWindow) {
            return userSlidingWindow.allowRequest(currentTime); // Encapsulation, do not expose logs data
        }
    }

    private class UserSlidingWindow {
        private final Deque<Long> requestTimestamps = new ArrayDeque<>();

        public boolean allowRequest(long currentTime) {
            while (!requestTimestamps.isEmpty() &&  currentTime - requestTimestamps.peek() >= windowDurationMillis) {
                requestTimestamps.poll();
            }
            if (requestTimestamps.size() < maxRequestsPerWindow) {
                requestTimestamps.add(currentTime);
                return true;
            }
            return false;
        }
    }
}
