package io.javasage.api.service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Service Provider Interface for Large Language Model integration.
 *
 * <p>Implementations of this interface connect to LLM services (Ollama, etc.)
 * and provide text generation capabilities for code documentation.
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations must handle connection failures gracefully</li>
 *   <li>Implementations should support request cancellation</li>
 * </ul>
 *
 * <h2>Error Handling Contract</h2>
 * <ul>
 *   <li>{@link IllegalArgumentException} for null or invalid parameters</li>
 *   <li>{@link io.javasage.api.exception.AIServiceException} for service failures</li>
 * </ul>
 *
 * @since 1.0.0
 */
public interface LLMProvider {

    /**
     * Generates text based on the given prompt.
     *
     * @param prompt the prompt to send to the LLM, must not be null or blank
     * @return the generated text response, never null
     * @throws IllegalArgumentException                     if prompt is null or blank
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generate(String prompt);

    /**
     * Generates text with specific options.
     *
     * @param prompt  the prompt to send to the LLM, must not be null or blank
     * @param options generation options, must not be null
     * @return the generated text response, never null
     * @throws IllegalArgumentException                     if prompt or options is null
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generate(String prompt, GenerationOptions options);

    /**
     * Generates text asynchronously.
     *
     * @param prompt the prompt to send to the LLM, must not be null or blank
     * @return a CompletableFuture that completes with the generated text
     * @throws IllegalArgumentException if prompt is null or blank
     */
    CompletableFuture<String> generateAsync(String prompt);

    /**
     * Generates text asynchronously with options.
     *
     * @param prompt  the prompt to send to the LLM, must not be null or blank
     * @param options generation options, must not be null
     * @return a CompletableFuture that completes with the generated text
     * @throws IllegalArgumentException if prompt or options is null
     */
    CompletableFuture<String> generateAsync(String prompt, GenerationOptions options);

    /**
     * Checks if the LLM service is available and ready.
     *
     * @return true if the service is available
     */
    boolean isAvailable();

    /**
     * Returns the name of the model being used.
     *
     * @return the model name, never null
     */
    String getModelName();

    /**
     * Returns the list of available models.
     *
     * @return list of model names, never null
     * @throws io.javasage.api.exception.AIServiceException if listing fails
     */
    List<String> listModels();

    /**
     * Returns the provider name (e.g., "Ollama", "OpenAI").
     *
     * @return the provider name, never null
     */
    String getProviderName();

    /**
     * Shuts down the provider and releases resources.
     */
    default void shutdown() {
        // Default implementation does nothing
    }

    /**
     * Options for text generation.
     */
    final class GenerationOptions {

        private final Double temperature;
        private final Integer maxTokens;
        private final Double topP;
        private final String systemPrompt;

        private GenerationOptions(Builder builder) {
            this.temperature = builder.temperature;
            this.maxTokens = builder.maxTokens;
            this.topP = builder.topP;
            this.systemPrompt = builder.systemPrompt;
        }

        /**
         * Returns default generation options.
         *
         * @return default options
         */
        public static GenerationOptions defaults() {
            return builder().build();
        }

        /**
         * Creates a new builder.
         *
         * @return a new builder
         */
        public static Builder builder() {
            return new Builder();
        }

        public Double getTemperature() {
            return temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public Double getTopP() {
            return topP;
        }

        public String getSystemPrompt() {
            return systemPrompt;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            GenerationOptions that = (GenerationOptions) o;
            return Objects.equals(temperature, that.temperature) &&
                    Objects.equals(maxTokens, that.maxTokens) &&
                    Objects.equals(topP, that.topP) &&
                    Objects.equals(systemPrompt, that.systemPrompt);
        }

        @Override
        public int hashCode() {
            return Objects.hash(temperature, maxTokens, topP, systemPrompt);
        }

        /**
         * Builder for GenerationOptions.
         */
        public static final class Builder {
            private Double temperature;
            private Integer maxTokens;
            private Double topP;
            private String systemPrompt;

            private Builder() {
            }

            public Builder temperature(Double temperature) {
                if (temperature != null && (temperature < 0.0 || temperature > 2.0)) {
                    throw new IllegalArgumentException("temperature must be between 0.0 and 2.0");
                }
                this.temperature = temperature;
                return this;
            }

            public Builder maxTokens(Integer maxTokens) {
                if (maxTokens != null && maxTokens <= 0) {
                    throw new IllegalArgumentException("maxTokens must be positive");
                }
                this.maxTokens = maxTokens;
                return this;
            }

            public Builder topP(Double topP) {
                if (topP != null && (topP < 0.0 || topP > 1.0)) {
                    throw new IllegalArgumentException("topP must be between 0.0 and 1.0");
                }
                this.topP = topP;
                return this;
            }

            public Builder systemPrompt(String systemPrompt) {
                this.systemPrompt = systemPrompt;
                return this;
            }

            public GenerationOptions build() {
                return new GenerationOptions(this);
            }
        }
    }
}
