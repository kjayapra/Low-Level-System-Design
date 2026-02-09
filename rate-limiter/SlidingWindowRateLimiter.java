import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowRateLimiter implements RateLimiter {

    private Deque<LocalDateTime> timestamps;
    private int windowSize;
    private int maxRequests;

    public SlidingWindowRateLimiter(int windowSize, int maxRequests) {
        this.timestamps = new ArrayDeque<>();
        this.windowSize = windowSize;
        this.maxRequests = maxRequests;
    }

    @Override
    public synchronized boolean allowRequest(LocalDateTime timestamp) {
        removeOldTimestamps(timestamp);

        if (timestamps.size() >= maxRequests) {
            return false;
        }

        timestamps.add(timestamp);
        return true;
    }

    private void removeOldTimestamps(LocalDateTime now) {
        while (!timestamps.isEmpty() && timestamps.peek().isBefore(now.minusSeconds(windowSize))) {
            timestamps.poll();
        }
    }
}
