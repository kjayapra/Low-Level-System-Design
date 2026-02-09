import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EndpointManager {
    private ConcurrentHashMap<String, RateLimiter> limiterMap;
    private RateLimiter defaultLimiter;
    private LimiterFactory limiterFactory;

    public EndpointManager() {
        limiterMap = new ConcurrentHashMap<>();
        defaultLimiter = new TokenBucketRatelimiter(100, 10);
        limiterFactory = new LimiterFactory();
    }

    public void addEndpoint(String endpoint, Map<String, Object> config) {

        RateLimiter limiter = defaultLimiter;
        try {
            limiter = limiterFactory.create(config);
        }
        catch (IllegalArgumentException e) {
            System.out.println("Error creating limiter for endpoint: " + endpoint + " " + e.getMessage());
        }

        RateLimiter existing = limiterMap.putIfAbsent(endpoint, limiter);
        if (existing != null) {
            throw new IllegalArgumentException("Endpoint already exists: " + endpoint);
        }
        

        
        
    }

    public boolean allowRequest(String endpoint, LocalDateTime timestamp) {

        RateLimiter limiter = limiterMap.getOrDefault(endpoint, defaultLimiter);
        return limiter.allowRequest(timestamp);

    }

}
