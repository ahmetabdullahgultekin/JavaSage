package io.javasage.ai.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * Mock LLM provider for testing and offline mode.
 *
 * <p>This provider generates placeholder responses without requiring
 * an actual LLM backend. Useful for testing, demos, and offline usage.
 *
 * @since 1.0.0
 */
public class MockProvider implements LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(MockProvider.class);

    private static final String PROVIDER_NAME = "mock";

    private String currentModel = "mock-model";
    private Function<String, String> responseGenerator;

    /**
     * Creates a MockProvider with default responses.
     */
    public MockProvider() {
        this.responseGenerator = this::defaultResponse;
    }

    /**
     * Creates a MockProvider with custom response generator.
     *
     * @param responseGenerator function to generate responses
     */
    public MockProvider(Function<String, String> responseGenerator) {
        this.responseGenerator = responseGenerator;
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String generate(String prompt) {
        log.debug("Mock generating response for prompt of length: {}", prompt.length());
        return responseGenerator.apply(prompt);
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
        return CompletableFuture.completedFuture(generate(prompt, options));
    }

    @Override
    public String generateStreaming(String prompt, StreamCallback callback) {
        String response = generate(prompt);
        String[] tokens = response.split(" ");
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i] + (i < tokens.length - 1 ? " " : "");
            callback.onToken(token, i == tokens.length - 1);
        }
        return response;
    }

    @Override
    public List<String> listModels() {
        return List.of("mock-model", "mock-model-large");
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
        return new HashMap<>();
    }

    @Override
    public void close() {
        // Nothing to close
    }

    /**
     * Sets a custom response generator.
     *
     * @param generator the response generator function
     */
    public void setResponseGenerator(Function<String, String> generator) {
        this.responseGenerator = generator;
    }

    /**
     * Sets a fixed response for all prompts.
     *
     * @param response the fixed response
     */
    public void setFixedResponse(String response) {
        this.responseGenerator = prompt -> response;
    }

    private String defaultResponse(String prompt) {
        if (prompt.toLowerCase().contains("comment") || prompt.toLowerCase().contains("document")) {
            return generateDocComment(prompt);
        } else if (prompt.toLowerCase().contains("explain")) {
            return "This code implements the specified functionality using standard patterns.";
        } else if (prompt.toLowerCase().contains("improve") || prompt.toLowerCase().contains("refactor")) {
            return "Consider extracting methods for better readability and maintainability.";
        }
        return "Generated response for the provided input.";
    }

    private String generateDocComment(String prompt) {
        if (prompt.contains("class")) {
            return "/**\n" +
                   " * This class provides implementation for the specified functionality.\n" +
                   " * \n" +
                   " * @since 1.0.0\n" +
                   " */";
        } else if (prompt.contains("method")) {
            return "/**\n" +
                   " * Performs the specified operation.\n" +
                   " * \n" +
                   " * @return the result of the operation\n" +
                   " */";
        }
        return "/** Documentation placeholder. */";
    }
}
