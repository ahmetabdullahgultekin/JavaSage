package io.javasage.ai.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Cache for AI-generated responses to avoid redundant API calls.
 *
 * <p>This cache stores generated responses keyed by a hash of the prompt
 * and model, allowing reuse of previous generations for identical requests.
 * This is particularly useful for documentation generation where the same
 * code structures may be processed multiple times.
 *
 * <p>The cache supports TTL (time-to-live) to automatically expire old entries.
 *
 * @since 1.0.0
 */
public class AIResponseCache {

    private static final Logger log = LoggerFactory.getLogger(AIResponseCache.class);

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);
    private final Duration ttl;
    private final int maxSize;

    /**
     * Creates a cache with default settings (1 hour TTL, 1000 entries max).
     */
    public AIResponseCache() {
        this(Duration.ofHours(1), 1000);
    }

    /**
     * Creates a cache with specified TTL and max size.
     *
     * @param ttl     time-to-live for cache entries
     * @param maxSize maximum number of entries
     */
    public AIResponseCache(Duration ttl, int maxSize) {
        this.ttl = ttl;
        this.maxSize = maxSize;
    }

    /**
     * Gets a cached response for the given prompt and model.
     *
     * @param prompt the prompt text
     * @param model  the model name
     * @return the cached response, or null if not found or expired
     */
    public String get(String prompt, String model) {
        String key = computeKey(prompt, model);
        CacheEntry entry = cache.get(key);

        if (entry == null) {
            misses.incrementAndGet();
            log.trace("Cache miss (not found) for key: {}", key.substring(0, 8));
            return null;
        }

        if (isExpired(entry)) {
            cache.remove(key);
            misses.incrementAndGet();
            log.trace("Cache miss (expired) for key: {}", key.substring(0, 8));
            return null;
        }

        hits.incrementAndGet();
        log.trace("Cache hit for key: {}", key.substring(0, 8));
        return entry.response;
    }

    /**
     * Stores a response in the cache.
     *
     * @param prompt   the prompt text
     * @param model    the model name
     * @param response the generated response
     */
    public void put(String prompt, String model, String response) {
        Objects.requireNonNull(prompt, "prompt must not be null");
        Objects.requireNonNull(model, "model must not be null");
        Objects.requireNonNull(response, "response must not be null");

        // Evict old entries if cache is full
        if (cache.size() >= maxSize) {
            evictOldest();
        }

        String key = computeKey(prompt, model);
        CacheEntry entry = new CacheEntry(response, Instant.now());
        cache.put(key, entry);

        log.trace("Cached response for key: {}", key.substring(0, 8));
    }

    /**
     * Gets a cached response or generates and caches a new one.
     *
     * @param prompt    the prompt text
     * @param model     the model name
     * @param generator function to generate response if not cached
     * @return the cached or generated response
     */
    public String getOrGenerate(String prompt, String model,
                                java.util.function.Supplier<String> generator) {
        String cached = get(prompt, model);
        if (cached != null) {
            return cached;
        }

        String response = generator.get();
        put(prompt, model, response);
        return response;
    }

    /**
     * Checks if a response is cached for the given prompt and model.
     *
     * @param prompt the prompt text
     * @param model  the model name
     * @return true if a valid cache entry exists
     */
    public boolean isCached(String prompt, String model) {
        String key = computeKey(prompt, model);
        CacheEntry entry = cache.get(key);
        return entry != null && !isExpired(entry);
    }

    /**
     * Invalidates a specific cache entry.
     *
     * @param prompt the prompt text
     * @param model  the model name
     */
    public void invalidate(String prompt, String model) {
        String key = computeKey(prompt, model);
        cache.remove(key);
    }

    /**
     * Clears all entries from the cache.
     */
    public void clear() {
        cache.clear();
        hits.set(0);
        misses.set(0);
        log.debug("Cache cleared");
    }

    /**
     * Gets the number of cache hits.
     *
     * @return the hit count
     */
    public long getHitCount() {
        return hits.get();
    }

    /**
     * Gets the number of cache misses.
     *
     * @return the miss count
     */
    public long getMissCount() {
        return misses.get();
    }

    /**
     * Gets the cache hit rate as a percentage.
     *
     * @return the hit rate (0-100)
     */
    public double getHitRate() {
        long total = hits.get() + misses.get();
        return total > 0 ? (double) hits.get() / total * 100 : 0;
    }

    /**
     * Gets the current number of cache entries.
     *
     * @return the cache size
     */
    public int size() {
        return cache.size();
    }

    /**
     * Gets cache statistics as a formatted string.
     *
     * @return the statistics string
     */
    public String getStatistics() {
        return String.format("AIResponseCache[entries=%d, hits=%d, misses=%d, hitRate=%.1f%%]",
                size(), hits.get(), misses.get(), getHitRate());
    }

    /**
     * Removes all expired entries from the cache.
     *
     * @return number of entries removed
     */
    public int removeExpired() {
        int removed = 0;
        var iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            if (isExpired(iterator.next().getValue())) {
                iterator.remove();
                removed++;
            }
        }
        if (removed > 0) {
            log.debug("Removed {} expired cache entries", removed);
        }
        return removed;
    }

    private String computeKey(String prompt, String model) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String input = model + ":" + prompt;
            byte[] hash = digest.digest(input.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private boolean isExpired(CacheEntry entry) {
        return Duration.between(entry.timestamp, Instant.now()).compareTo(ttl) > 0;
    }

    private void evictOldest() {
        // Find and remove the oldest entry
        String oldestKey = null;
        Instant oldestTime = Instant.now();

        for (Map.Entry<String, CacheEntry> entry : cache.entrySet()) {
            if (entry.getValue().timestamp.isBefore(oldestTime)) {
                oldestTime = entry.getValue().timestamp;
                oldestKey = entry.getKey();
            }
        }

        if (oldestKey != null) {
            cache.remove(oldestKey);
            log.trace("Evicted oldest cache entry");
        }
    }

    /**
     * Internal cache entry holding response and timestamp.
     */
    private record CacheEntry(String response, Instant timestamp) {}
}
