package io.javasage.ai.provider;

import io.javasage.ai.cache.AIResponseCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CachedLLMProvider}.
 */
class CachedLLMProviderTest {

    private CachedLLMProvider cachedProvider;
    private MockLLMProvider mockProvider;
    private AIResponseCache cache;

    @BeforeEach
    void setUp() {
        mockProvider = new MockLLMProvider();
        cache = new AIResponseCache();
        cachedProvider = new CachedLLMProvider(mockProvider, cache);
    }

    @Test
    @DisplayName("Should include -cached suffix in name")
    void shouldIncludeCachedSuffixInName() {
        assertThat(cachedProvider.getName()).isEqualTo("mock-cached");
    }

    @Test
    @DisplayName("Should delegate isAvailable to underlying provider")
    void shouldDelegateIsAvailable() {
        mockProvider.setAvailable(true);
        assertThat(cachedProvider.isAvailable()).isTrue();

        mockProvider.setAvailable(false);
        assertThat(cachedProvider.isAvailable()).isFalse();
    }

    @Test
    @DisplayName("Should cache generate responses")
    void shouldCacheGenerateResponses() {
        String response1 = cachedProvider.generate("What is Java?");
        String response2 = cachedProvider.generate("What is Java?");

        assertThat(response1).isEqualTo(response2);
        assertThat(mockProvider.getGenerateCallCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should not cache different prompts together")
    void shouldNotCacheDifferentPrompts() {
        cachedProvider.generate("What is Java?");
        cachedProvider.generate("What is Python?");

        assertThat(mockProvider.getGenerateCallCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should cache generate with options")
    void shouldCacheGenerateWithOptions() {
        Map<String, Object> options = Map.of("temperature", 0.5);

        String response1 = cachedProvider.generate("prompt", options);
        String response2 = cachedProvider.generate("prompt", options);

        assertThat(response1).isEqualTo(response2);
        assertThat(mockProvider.getGenerateCallCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should cache async generate")
    void shouldCacheAsyncGenerate() throws Exception {
        CompletableFuture<String> future1 = cachedProvider.generateAsync("prompt");
        String response1 = future1.get();

        CompletableFuture<String> future2 = cachedProvider.generateAsync("prompt");
        String response2 = future2.get();

        assertThat(response1).isEqualTo(response2);
        assertThat(mockProvider.getGenerateCallCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should cache streaming generate")
    void shouldCacheStreamingGenerate() {
        StringBuilder sb1 = new StringBuilder();
        cachedProvider.generateStreaming("prompt", (token, done) -> sb1.append(token));

        StringBuilder sb2 = new StringBuilder();
        cachedProvider.generateStreaming("prompt", (token, done) -> sb2.append(token));

        assertThat(sb1.toString()).isEqualTo(sb2.toString());
        assertThat(mockProvider.getGenerateCallCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should delegate model operations")
    void shouldDelegateModelOperations() {
        cachedProvider.setModel("new-model");
        assertThat(cachedProvider.getCurrentModel()).isEqualTo("new-model");

        List<String> models = cachedProvider.listModels();
        assertThat(models).contains("test-model");
    }

    @Test
    @DisplayName("Should delegate getDefaultOptions")
    void shouldDelegateGetDefaultOptions() {
        Map<String, Object> options = cachedProvider.getDefaultOptions();
        assertThat(options).isNotNull();
    }

    @Test
    @DisplayName("Should provide cache statistics")
    void shouldProvideCacheStatistics() {
        cachedProvider.generate("prompt");
        cachedProvider.generate("prompt");

        String stats = cachedProvider.getCacheStatistics();

        assertThat(stats).contains("hits=1");
        assertThat(stats).contains("entries=1");
    }

    @Test
    @DisplayName("Should clear cache")
    void shouldClearCache() {
        cachedProvider.generate("prompt");
        assertThat(cache.size()).isEqualTo(1);

        cachedProvider.clearCache();
        assertThat(cache.size()).isZero();
    }

    @Test
    @DisplayName("Should expose delegate and cache")
    void shouldExposeDelegateAndCache() {
        assertThat(cachedProvider.getDelegate()).isSameAs(mockProvider);
        assertThat(cachedProvider.getCache()).isSameAs(cache);
    }

    /**
     * Simple mock provider for testing.
     */
    private static class MockLLMProvider implements LLMProvider {
        private boolean available = true;
        private String currentModel = "test-model";
        private final AtomicInteger generateCallCount = new AtomicInteger(0);

        @Override
        public String getName() {
            return "mock";
        }

        @Override
        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public int getGenerateCallCount() {
            return generateCallCount.get();
        }

        @Override
        public String generate(String prompt) {
            generateCallCount.incrementAndGet();
            return "Mock response for: " + prompt.substring(0, Math.min(20, prompt.length()));
        }

        @Override
        public String generate(String prompt, Map<String, Object> options) {
            return generate(prompt);
        }

        @Override
        public CompletableFuture<String> generateAsync(String prompt) {
            return CompletableFuture.completedFuture(generate(prompt));
        }

        @Override
        public CompletableFuture<String> generateAsync(String prompt, Map<String, Object> options) {
            return generateAsync(prompt);
        }

        @Override
        public String generateStreaming(String prompt, StreamCallback callback) {
            String response = generate(prompt);
            callback.onToken(response, true);
            return response;
        }

        @Override
        public List<String> listModels() {
            return List.of("test-model", "another-model");
        }

        @Override
        public String getCurrentModel() {
            return currentModel;
        }

        @Override
        public void setModel(String model) {
            this.currentModel = model;
        }

        @Override
        public Map<String, Object> getDefaultOptions() {
            return Map.of("temperature", 0.3);
        }

        @Override
        public void close() {
            // No resources to close
        }
    }
}
