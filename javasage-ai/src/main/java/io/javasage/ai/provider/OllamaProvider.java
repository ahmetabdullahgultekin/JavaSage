package io.javasage.ai.provider;

import io.javasage.ai.client.OllamaClient;
import io.javasage.api.exception.AIServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LLM provider implementation for Ollama.
 *
 * <p>This provider connects to a local Ollama instance for AI operations.
 * All processing is done locally, ensuring data privacy.
 *
 * @since 1.0.0
 */
public class OllamaProvider implements LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(OllamaProvider.class);

    private static final String PROVIDER_NAME = "ollama";
    private static final double DEFAULT_TEMPERATURE = 0.3;
    private static final int DEFAULT_MAX_TOKENS = 2048;

    private final OllamaClient client;
    private final ExecutorService executor;
    private String currentModel;
    private final Map<String, Object> defaultOptions;

    /**
     * Creates an OllamaProvider with default endpoint.
     */
    public OllamaProvider() {
        this("http://localhost:11434");
    }

    /**
     * Creates an OllamaProvider with the specified endpoint.
     *
     * @param endpoint the Ollama API endpoint
     */
    public OllamaProvider(String endpoint) {
        this(endpoint, "qwen2.5-coder:7b");
    }

    /**
     * Creates an OllamaProvider with endpoint and model.
     *
     * @param endpoint the Ollama API endpoint
     * @param model    the model to use
     */
    public OllamaProvider(String endpoint, String model) {
        this.client = new OllamaClient(endpoint);
        this.currentModel = model;
        this.executor = Executors.newCachedThreadPool();
        this.defaultOptions = new HashMap<>();
        this.defaultOptions.put("temperature", DEFAULT_TEMPERATURE);
        this.defaultOptions.put("num_predict", DEFAULT_MAX_TOKENS);
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean isAvailable() {
        return client.isAvailable();
    }

    @Override
    public String generate(String prompt) {
        return generate(prompt, defaultOptions);
    }

    @Override
    public String generate(String prompt, Map<String, Object> options) {
        try {
            Map<String, Object> mergedOptions = new HashMap<>(defaultOptions);
            if (options != null) {
                mergedOptions.putAll(options);
            }

            return client.generate(currentModel, prompt, mergedOptions);
        } catch (Exception e) {
            log.error("Generation failed: {}", e.getMessage(), e);
            throw new AIServiceException("Failed to generate completion", e);
        }
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt) {
        return generateAsync(prompt, defaultOptions);
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt, Map<String, Object> options) {
        return CompletableFuture.supplyAsync(() -> generate(prompt, options), executor);
    }

    @Override
    public String generateStreaming(String prompt, StreamCallback callback) {
        try {
            StringBuilder result = new StringBuilder();

            client.generateStreaming(currentModel, prompt, defaultOptions, (token, done) -> {
                result.append(token);
                callback.onToken(token, done);
            });

            return result.toString();
        } catch (Exception e) {
            log.error("Streaming generation failed: {}", e.getMessage(), e);
            throw new AIServiceException("Failed to generate streaming completion", e);
        }
    }

    @Override
    public List<String> listModels() {
        return client.listModels();
    }

    @Override
    public String getCurrentModel() {
        return currentModel;
    }

    @Override
    public void setModel(String model) {
        this.currentModel = model;
        log.info("Model set to: {}", model);
    }

    @Override
    public Map<String, Object> getDefaultOptions() {
        return new HashMap<>(defaultOptions);
    }

    /**
     * Sets the temperature for generation.
     *
     * @param temperature the temperature value (0.0-1.0)
     */
    public void setTemperature(double temperature) {
        defaultOptions.put("temperature", temperature);
    }

    /**
     * Sets the maximum tokens for generation.
     *
     * @param maxTokens the maximum token count
     */
    public void setMaxTokens(int maxTokens) {
        defaultOptions.put("num_predict", maxTokens);
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
