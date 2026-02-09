import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class TokenBucketRatelimiter implements RateLimiter {

    private int maxCapacity;
    private int currentCapacity;
    private int refillRate;
    private LocalDateTime lastRefillTime;

    public TokenBucketRatelimiter(int capacity, int refillRate) {
        this.maxCapacity = capacity;
        this.currentCapacity = capacity;
        this.refillRate = refillRate;
        this.lastRefillTime = LocalDateTime.now();
    }

    @Override
    public synchronized boolean allowRequest(LocalDateTime timestamp) {
        refill(timestamp);
        if (currentCapacity > 0 ) {
            currentCapacity --;
            return true;
        }
        return false;
    }

    private  void refill(LocalDateTime now) {
        long refill = (now.toEpochSecond(ZoneOffset.UTC) - lastRefillTime.toEpochSecond(ZoneOffset.UTC)) * refillRate;
        currentCapacity = Math.min(currentCapacity + (int)refill, maxCapacity);

        lastRefillTime = now;
    }
}
