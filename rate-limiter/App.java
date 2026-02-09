public final class App {
    private App() {
    }

    public static void main(String[] args) {
        System.out.println("Hello from a basic Java app.");

        // Token bucket: capacity=2, refillRate=1 token/sec
        TokenBucketRatelimiter tokenLimiter = new TokenBucketRatelimiter(2, 1);
        System.out.println("TokenBucket request 1: " + tokenLimiter.allowRequest(java.time.LocalDateTime.now()));
        System.out.println("TokenBucket request 2: " + tokenLimiter.allowRequest(java.time.LocalDateTime.now()));
        System.out.println("TokenBucket request 3 (should be false): " + tokenLimiter.allowRequest(java.time.LocalDateTime.now()));

        // Sliding window: max 2 requests per 2 seconds
        SlidingWindowRateLimiter windowLimiter = new SlidingWindowRateLimiter(2, 2);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        System.out.println("SlidingWindow request 1: " + windowLimiter.allowRequest(now));
        System.out.println("SlidingWindow request 2: " + windowLimiter.allowRequest(now.plusSeconds(1)));
        System.out.println("SlidingWindow request 3 (should be false): " + windowLimiter.allowRequest(now.plusSeconds(1)));
        System.out.println("SlidingWindow request 4 after window (should be true): " + windowLimiter.allowRequest(now.plusSeconds(3)));
    }
}
