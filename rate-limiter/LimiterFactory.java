import java.util.Map;

public class LimiterFactory {

    public RateLimiter create(Map<String, Object> externalConfig) {
        String algorithm = (String) externalConfig.get("algorithm");
        @SuppressWarnings("unchecked")
        Map<String, Object> algoConfig = (Map<String, Object>) externalConfig.get("algoConfig");

        if (algorithm == null || algoConfig == null) {
            throw new IllegalArgumentException("Missing algorithm or algoConfig");
        }

        switch (algorithm) {
            case "TokenBucket":
                return new TokenBucketRatelimiter(
                        getInt(algoConfig, "capacity"),
                        getInt(algoConfig, "refillRatePerSecond")
                );
            case "SlidingWindowLog":
                return new SlidingWindowRateLimiter(
                        getInt(algoConfig, "window"),
                        getInt(algoConfig, "maxRequests")
                );
            default:
                throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        }
    }

    private int getInt(Map<String, Object> config, String key) {
        Object value = config.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        throw new IllegalArgumentException("Missing or invalid int for key: " + key);
    }
}
