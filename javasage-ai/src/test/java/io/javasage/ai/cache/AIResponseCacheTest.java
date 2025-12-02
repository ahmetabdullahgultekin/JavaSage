package io.javasage.ai.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link AIResponseCache}.
 */
class AIResponseCacheTest {

    private AIResponseCache cache;

    @BeforeEach
    void setUp() {
        cache = new AIResponseCache();
    }

    @Test
    @DisplayName("Should return null for uncached prompt")
    void shouldReturnNullForUncachedPrompt() {
        String result = cache.get("What is Java?", "gpt-3.5-turbo");

        assertThat(result).isNull();
        assertThat(cache.getMissCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return cached response")
    void shouldReturnCachedResponse() {
        cache.put("What is Java?", "gpt-3.5-turbo", "Java is a programming language.");

        String result = cache.get("What is Java?", "gpt-3.5-turbo");

        assertThat(result).isEqualTo("Java is a programming language.");
        assertThat(cache.getHitCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should distinguish between different prompts")
    void shouldDistinguishBetweenPrompts() {
        cache.put("What is Java?", "gpt-3.5-turbo", "Java is a programming language.");
        cache.put("What is Python?", "gpt-3.5-turbo", "Python is a programming language.");

        assertThat(cache.get("What is Java?", "gpt-3.5-turbo"))
                .isEqualTo("Java is a programming language.");
        assertThat(cache.get("What is Python?", "gpt-3.5-turbo"))
                .isEqualTo("Python is a programming language.");
    }

    @Test
    @DisplayName("Should distinguish between different models")
    void shouldDistinguishBetweenModels() {
        cache.put("What is Java?", "gpt-3.5-turbo", "Response from GPT-3.5");
        cache.put("What is Java?", "gpt-4", "Response from GPT-4");

        assertThat(cache.get("What is Java?", "gpt-3.5-turbo"))
                .isEqualTo("Response from GPT-3.5");
        assertThat(cache.get("What is Java?", "gpt-4"))
                .isEqualTo("Response from GPT-4");
    }

    @Test
    @DisplayName("Should track cache statistics")
    void shouldTrackCacheStatistics() {
        cache.put("prompt1", "model", "response1");

        cache.get("prompt1", "model"); // hit
        cache.get("prompt1", "model"); // hit
        cache.get("prompt2", "model"); // miss

        assertThat(cache.getHitCount()).isEqualTo(2);
        assertThat(cache.getMissCount()).isEqualTo(1);
        assertThat(cache.getHitRate()).isCloseTo(66.67, org.assertj.core.data.Offset.offset(0.1));
    }

    @Test
    @DisplayName("Should check if response is cached")
    void shouldCheckIfResponseIsCached() {
        cache.put("cached prompt", "model", "response");

        assertThat(cache.isCached("cached prompt", "model")).isTrue();
        assertThat(cache.isCached("uncached prompt", "model")).isFalse();
    }

    @Test
    @DisplayName("Should invalidate specific entry")
    void shouldInvalidateSpecificEntry() {
        cache.put("prompt1", "model", "response1");
        cache.put("prompt2", "model", "response2");

        cache.invalidate("prompt1", "model");

        assertThat(cache.get("prompt1", "model")).isNull();
        assertThat(cache.get("prompt2", "model")).isNotNull();
    }

    @Test
    @DisplayName("Should clear all entries")
    void shouldClearAllEntries() {
        cache.put("prompt1", "model", "response1");
        cache.put("prompt2", "model", "response2");

        cache.clear();

        assertThat(cache.size()).isZero();
        assertThat(cache.getHitCount()).isZero();
        assertThat(cache.getMissCount()).isZero();
    }

    @Test
    @DisplayName("Should use getOrGenerate for cache-aside pattern")
    void shouldUseGetOrGenerateForCacheAsidePattern() {
        AtomicInteger generatorCalls = new AtomicInteger(0);

        String result1 = cache.getOrGenerate("prompt", "model", () -> {
            generatorCalls.incrementAndGet();
            return "generated response";
        });

        String result2 = cache.getOrGenerate("prompt", "model", () -> {
            generatorCalls.incrementAndGet();
            return "should not be called";
        });

        assertThat(result1).isEqualTo("generated response");
        assertThat(result2).isEqualTo("generated response");
        assertThat(generatorCalls.get()).isEqualTo(1); // Generator called only once
    }

    @Test
    @DisplayName("Should expire entries after TTL")
    void shouldExpireEntriesAfterTTL() throws InterruptedException {
        AIResponseCache shortTTLCache = new AIResponseCache(Duration.ofMillis(100), 100);

        shortTTLCache.put("prompt", "model", "response");
        assertThat(shortTTLCache.get("prompt", "model")).isNotNull();

        Thread.sleep(150);

        assertThat(shortTTLCache.get("prompt", "model")).isNull();
    }

    @Test
    @DisplayName("Should evict oldest entries when full")
    void shouldEvictOldestEntriesWhenFull() throws InterruptedException {
        AIResponseCache smallCache = new AIResponseCache(Duration.ofHours(1), 2);

        smallCache.put("prompt1", "model", "response1");
        Thread.sleep(10); // Ensure different timestamps
        smallCache.put("prompt2", "model", "response2");
        Thread.sleep(10);
        smallCache.put("prompt3", "model", "response3");

        // prompt1 should have been evicted
        assertThat(smallCache.get("prompt1", "model")).isNull();
        assertThat(smallCache.get("prompt2", "model")).isNotNull();
        assertThat(smallCache.get("prompt3", "model")).isNotNull();
    }

    @Test
    @DisplayName("Should remove expired entries")
    void shouldRemoveExpiredEntries() throws InterruptedException {
        AIResponseCache shortTTLCache = new AIResponseCache(Duration.ofMillis(50), 100);

        shortTTLCache.put("prompt1", "model", "response1");
        shortTTLCache.put("prompt2", "model", "response2");

        Thread.sleep(100);

        int removed = shortTTLCache.removeExpired();

        assertThat(removed).isEqualTo(2);
        assertThat(shortTTLCache.size()).isZero();
    }

    @Test
    @DisplayName("Should provide statistics string")
    void shouldProvideStatisticsString() {
        cache.put("prompt", "model", "response");
        cache.get("prompt", "model");

        String stats = cache.getStatistics();

        assertThat(stats).contains("entries=1");
        assertThat(stats).contains("hits=1");
        assertThat(stats).contains("hitRate=");
    }

    @Test
    @DisplayName("Should return correct size")
    void shouldReturnCorrectSize() {
        assertThat(cache.size()).isZero();

        cache.put("prompt1", "model", "response1");
        assertThat(cache.size()).isEqualTo(1);

        cache.put("prompt2", "model", "response2");
        assertThat(cache.size()).isEqualTo(2);
    }
}
