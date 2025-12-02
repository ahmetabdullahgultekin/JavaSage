package io.javasage.core.cache;

import io.javasage.api.model.ClassInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Cache for parsed Java source files to enable incremental analysis.
 *
 * <p>This cache stores parsed {@link ClassInfo} objects keyed by file path,
 * using file modification time and content hash to detect changes.
 * On subsequent analysis runs, unchanged files can be retrieved from cache
 * rather than re-parsing, significantly improving performance for large codebases.
 *
 * <p>The cache is thread-safe and can be used in concurrent parsing scenarios.
 *
 * @since 1.0.0
 */
public class ParseCache {

    private static final Logger log = LoggerFactory.getLogger(ParseCache.class);

    private final Map<Path, CacheEntry> cache = new ConcurrentHashMap<>();
    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);
    private final boolean useContentHash;

    /**
     * Creates a new ParseCache with content hash verification enabled.
     */
    public ParseCache() {
        this(true);
    }

    /**
     * Creates a new ParseCache.
     *
     * @param useContentHash whether to use content hash for validation (more accurate but slower)
     */
    public ParseCache(boolean useContentHash) {
        this.useContentHash = useContentHash;
    }

    /**
     * Gets cached parse results for a file if available and valid.
     *
     * @param filePath the path to the source file
     * @return the cached classes, or null if not cached or stale
     */
    public List<ClassInfo> get(Path filePath) {
        Objects.requireNonNull(filePath, "filePath must not be null");

        CacheEntry entry = cache.get(filePath.toAbsolutePath());
        if (entry == null) {
            misses.incrementAndGet();
            log.trace("Cache miss (not found): {}", filePath);
            return null;
        }

        if (!isValid(filePath, entry)) {
            cache.remove(filePath.toAbsolutePath());
            misses.incrementAndGet();
            log.trace("Cache miss (stale): {}", filePath);
            return null;
        }

        hits.incrementAndGet();
        log.trace("Cache hit: {}", filePath);
        return entry.classes;
    }

    /**
     * Stores parse results in the cache.
     *
     * @param filePath the path to the source file
     * @param classes  the parsed classes from this file
     */
    public void put(Path filePath, List<ClassInfo> classes) {
        Objects.requireNonNull(filePath, "filePath must not be null");
        Objects.requireNonNull(classes, "classes must not be null");

        try {
            Path absolutePath = filePath.toAbsolutePath();
            FileTime modTime = Files.getLastModifiedTime(absolutePath);
            String contentHash = useContentHash ? computeHash(absolutePath) : null;

            CacheEntry entry = new CacheEntry(
                    List.copyOf(classes),
                    modTime.toMillis(),
                    contentHash
            );

            cache.put(absolutePath, entry);
            log.trace("Cached {} classes from: {}", classes.size(), filePath);
        } catch (IOException e) {
            log.warn("Failed to cache file {}: {}", filePath, e.getMessage());
        }
    }

    /**
     * Checks if a file has been modified since it was cached.
     *
     * @param filePath the path to check
     * @return true if the file is cached and unchanged
     */
    public boolean isCached(Path filePath) {
        CacheEntry entry = cache.get(filePath.toAbsolutePath());
        return entry != null && isValid(filePath, entry);
    }

    /**
     * Removes a specific file from the cache.
     *
     * @param filePath the file to remove
     */
    public void invalidate(Path filePath) {
        cache.remove(filePath.toAbsolutePath());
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
     * @return the hit rate (0-100), or 0 if no requests have been made
     */
    public double getHitRate() {
        long total = hits.get() + misses.get();
        return total > 0 ? (double) hits.get() / total * 100 : 0;
    }

    /**
     * Gets the number of entries in the cache.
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
        return String.format("ParseCache[entries=%d, hits=%d, misses=%d, hitRate=%.1f%%]",
                size(), hits.get(), misses.get(), getHitRate());
    }

    private boolean isValid(Path filePath, CacheEntry entry) {
        try {
            Path absolutePath = filePath.toAbsolutePath();

            if (!Files.exists(absolutePath)) {
                return false;
            }

            // Check modification time first (fast check)
            FileTime currentModTime = Files.getLastModifiedTime(absolutePath);
            if (currentModTime.toMillis() != entry.modificationTime) {
                return false;
            }

            // If using content hash, verify it matches
            if (useContentHash && entry.contentHash != null) {
                String currentHash = computeHash(absolutePath);
                return entry.contentHash.equals(currentHash);
            }

            return true;
        } catch (IOException e) {
            log.trace("Failed to validate cache entry for {}: {}", filePath, e.getMessage());
            return false;
        }
    }

    private String computeHash(Path filePath) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] content = Files.readAllBytes(filePath);
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Internal cache entry storing parsed classes and validation data.
     */
    private record CacheEntry(
            List<ClassInfo> classes,
            long modificationTime,
            String contentHash
    ) {}
}
