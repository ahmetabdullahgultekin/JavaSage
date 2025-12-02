package io.javasage.ai.provider;

import io.javasage.ai.cache.AIResponseCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Factory for creating and managing LLM provider instances.
 *
 * <p>This factory provides a central point for obtaining LLM providers
 * and supports registration of custom providers.
 *
 * @since 1.0.0
 */
public class LLMProviderFactory {

    private static final Logger log = LoggerFactory.getLogger(LLMProviderFactory.class);

    private static final LLMProviderFactory INSTANCE = new LLMProviderFactory();

    private final Map<String, Supplier<LLMProvider>> providers;
    private String defaultProviderName = "ollama";

    private LLMProviderFactory() {
        this.providers = new ConcurrentHashMap<>();
        registerBuiltInProviders();
    }

    /**
     * Gets the singleton factory instance.
     *
     * @return the factory instance
     */
    public static LLMProviderFactory getInstance() {
        return INSTANCE;
    }

    /**
     * Creates a provider by name.
     *
     * @param name the provider name
     * @return the provider instance
     * @throws IllegalArgumentException if provider not found
     */
    public LLMProvider create(String name) {
        Supplier<LLMProvider> supplier = providers.get(name.toLowerCase());
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown provider: " + name);
        }
        return supplier.get();
    }

    /**
     * Creates a provider by name, returning empty if not found.
     *
     * @param name the provider name
     * @return optional containing the provider, or empty if not found
     */
    public Optional<LLMProvider> createOptional(String name) {
        Supplier<LLMProvider> supplier = providers.get(name.toLowerCase());
        return supplier != null ? Optional.of(supplier.get()) : Optional.empty();
    }

    /**
     * Creates the default provider.
     *
     * @return the default provider
     */
    public LLMProvider createDefault() {
        return create(defaultProviderName);
    }

    /**
     * Creates an Ollama provider with custom configuration.
     *
     * @param endpoint the Ollama endpoint
     * @param model    the model to use
     * @return the configured provider
     */
    public LLMProvider createOllama(String endpoint, String model) {
        return new OllamaProvider(endpoint, model);
    }

    /**
     * Creates an OpenAI-compatible provider with custom configuration.
     *
     * @param endpoint the API endpoint
     * @param apiKey   the API key (can be null for local deployments)
     * @param model    the model to use
     * @return the configured provider
     */
    public LLMProvider createOpenAI(String endpoint, String apiKey, String model) {
        return new OpenAICompatibleProvider(endpoint, apiKey, model);
    }

    /**
     * Wraps a provider with caching support.
     *
     * @param provider the underlying provider
     * @param cache    the response cache
     * @return the cached provider
     */
    public LLMProvider withCache(LLMProvider provider, AIResponseCache cache) {
        return new CachedLLMProvider(provider, cache);
    }

    /**
     * Registers a custom provider.
     *
     * @param name     the provider name
     * @param supplier the provider supplier
     */
    public void registerProvider(String name, Supplier<LLMProvider> supplier) {
        providers.put(name.toLowerCase(), supplier);
        log.info("Registered provider: {}", name);
    }

    /**
     * Sets the default provider name.
     *
     * @param name the default provider name
     */
    public void setDefaultProvider(String name) {
        if (!providers.containsKey(name.toLowerCase())) {
            throw new IllegalArgumentException("Unknown provider: " + name);
        }
        this.defaultProviderName = name.toLowerCase();
    }

    /**
     * Checks if a provider is registered.
     *
     * @param name the provider name
     * @return true if registered
     */
    public boolean hasProvider(String name) {
        return providers.containsKey(name.toLowerCase());
    }

    /**
     * Gets all registered provider names.
     *
     * @return set of provider names
     */
    public java.util.Set<String> getProviderNames() {
        return java.util.Collections.unmodifiableSet(providers.keySet());
    }

    private void registerBuiltInProviders() {
        providers.put("ollama", OllamaProvider::new);
        providers.put("openai", OpenAICompatibleProvider::new);
        providers.put("mock", MockProvider::new);
        log.debug("Registered built-in providers: ollama, openai, mock");
    }
}
