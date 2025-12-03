package io.javasage.ai.provider;

import io.javasage.ai.cache.AIResponseCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Decorator that adds caching to any LLM provider.
 *
 * <p>This wrapper caches responses from the underlying provider,
 * returning cached results for identical prompts to reduce API calls
 * and improve performance.
 *
 * @since 1.0.0
 */
public class CachedLLMProvider implements LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(CachedLLMProvider.class);

    private final LLMProvider delegate;
    private final AIResponseCache cache;

    /**
     * Creates a cached provider with a new cache instance.
     *
     * @param delegate the underlying provider
     */
    public CachedLLMProvider(LLMProvider delegate) {
        this(delegate, new AIResponseCache());
    }

    /**
     * Creates a cached provider with a shared cache instance.
     *
     * @param delegate the underlying provider
     * @param cache    the cache to use
     */
    public CachedLLMProvider(LLMProvider delegate, AIResponseCache cache) {
        this.delegate = delegate;
        this.cache = cache;
    }

    @Override
    public String getName() {
        return delegate.getName() + "-cached";
    }

    @Override
    public boolean isAvailable() {
        return delegate.isAvailable();
    }

    @Override
    public String generate(String prompt) {
        String model = delegate.getCurrentModel();
        return cache.getOrGenerate(prompt, model, () -> delegate.generate(prompt));
    }

    @Override
    public String generate(String prompt, Map<String, Object> options) {
        // Include options in cache key by appending to model
        String model = delegate.getCurrentModel();
        String cacheKey = model + ":" + options.hashCode();
        return cache.getOrGenerate(prompt, cacheKey, () -> delegate.generate(prompt, options));
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt) {
        String model = delegate.getCurrentModel();
        String cached = cache.get(prompt, model);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }

        return delegate.generateAsync(prompt).thenApply(response -> {
            cache.put(prompt, model, response);
            return response;
        });
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt, Map<String, Object> options) {
        String model = delegate.getCurrentModel();
        String cacheKey = model + ":" + options.hashCode();
        String cached = cache.get(prompt, cacheKey);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }

        return delegate.generateAsync(prompt, options).thenApply(response -> {
            cache.put(prompt, cacheKey, response);
            return response;
        });
    }

    @Override
    public String generateStreaming(String prompt, StreamCallback callback) {
        String model = delegate.getCurrentModel();
        String cached = cache.get(prompt, model);
        if (cached != null) {
            callback.onToken(cached, true);
            return cached;
        }

        String response = delegate.generateStreaming(prompt, callback);
        cache.put(prompt, model, response);
        return response;
    }

    @Override
    public List<String> listModels() {
        return delegate.listModels();
    }

    @Override
    public String getCurrentModel() {
        return delegate.getCurrentModel();
    }

    @Override
    public void setModel(String model) {
        delegate.setModel(model);
    }

    @Override
    public Map<String, Object> getDefaultOptions() {
        return delegate.getDefaultOptions();
    }

    @Override
    public void close() {
        delegate.close();
    }

    /**
     * Gets the underlying provider.
     *
     * @return the delegate provider
     */
    public LLMProvider getDelegate() {
        return delegate;
    }

    /**
     * Gets the cache.
     *
     * @return the response cache
     */
    public AIResponseCache getCache() {
        return cache;
    }

    /**
     * Gets cache statistics.
     *
     * @return the cache statistics string
     */
    public String getCacheStatistics() {
        return cache.getStatistics();
    }

    /**
     * Clears the cache.
     */
    public void clearCache() {
        cache.clear();
        log.info("Cache cleared for provider: {}", delegate.getName());
    }
}
