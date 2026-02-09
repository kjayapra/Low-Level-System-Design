import java.time.LocalDateTime;

public interface RateLimiter {
    boolean  allowRequest(LocalDateTime timestamp);
}
