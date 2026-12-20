package portfolio.fr01.security;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
/** Bounded, per-instance, fixed-window throttling for educational use. */
public final class RateLimiter {
    private final Clock clock;
    private final int perKey, total, maxKeys;
    private final long windowMs;
    private long start;
    private int count;
    private final Map<String,Integer> attempts = new HashMap<>();
    public RateLimiter(Clock clock, int perKey, int total, int maxKeys, long windowMs) {
        this.clock = clock; this.perKey = perKey; this.total = total; this.maxKeys = maxKeys;
        this.windowMs = windowMs; start = clock.millis();
    }
    public synchronized boolean allow(String key) {
        long now = clock.millis();
        if (now - start >= windowMs || now < start) { start = now; count = 0; attempts.clear(); }
        if (count >= total || (!attempts.containsKey(key) && attempts.size() >= maxKeys)) return false;
        int n = attempts.getOrDefault(key, 0);
        if (n >= perKey) return false;
        attempts.put(key, n+1); count++; return true;
    }
}
