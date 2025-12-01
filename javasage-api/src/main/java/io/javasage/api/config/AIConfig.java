package io.javasage.api.config;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for AI service integration.
 *
 * <p>This is an immutable configuration object containing settings
 * for connecting to and using the AI service (Ollama).
 * Use {@link #builder()} to create instances.
 *
 * @since 1.0.0
 */
public final class AIConfig {

    private static final AIConfig DEFAULTS = builder()
            .enabled(true)
            .baseUrl("http://localhost:11434")
            .model("llama3.2")
            .timeout(Duration.ofSeconds(120))
            .maxRetries(3)
            .build();

    private final boolean enabled;
    private final String baseUrl;
    private final String model;
    private final Duration timeout;
    private final int maxRetries;
    private final Double temperature;
    private final Integer maxTokens;

    private AIConfig(Builder builder) {
        this.enabled = builder.enabled;
        this.baseUrl = Objects.requireNonNull(builder.baseUrl, "baseUrl must not be null");
        this.model = Objects.requireNonNull(builder.model, "model must not be null");
        this.timeout = Objects.requireNonNull(builder.timeout, "timeout must not be null");
        this.maxRetries = builder.maxRetries;
        this.temperature = builder.temperature;
        this.maxTokens = builder.maxTokens;
    }

    /**
     * Returns the default AI configuration.
     *
     * @return the default config
     */
    public static AIConfig defaults() {
        return DEFAULTS;
    }

    /**
     * Creates a new builder for AIConfig.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     *
     * @return a new builder with current values
     */
    public Builder toBuilder() {
        return new Builder()
                .enabled(this.enabled)
                .baseUrl(this.baseUrl)
                .model(this.model)
                .timeout(this.timeout)
                .maxRetries(this.maxRetries)
                .temperature(this.temperature)
                .maxTokens(this.maxTokens);
    }

    /**
     * Returns whether AI features are enabled.
     *
     * @return true if AI is enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Returns the base URL for the AI service.
     *
     * @return the base URL, never null
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Returns the AI model to use.
     *
     * @return the model name, never null
     */
    public String getModel() {
        return model;
    }

    /**
     * Returns the request timeout.
     *
     * @return the timeout duration, never null
     */
    public Duration getTimeout() {
        return timeout;
    }

    /**
     * Returns the maximum number of retries for failed requests.
     *
     * @return the max retries count
     */
    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Returns the temperature setting for generation.
     *
     * @return the temperature (0.0-1.0), or null if not set
     */
    public Double getTemperature() {
        return temperature;
    }

    /**
     * Returns the maximum tokens for generated responses.
     *
     * @return the max tokens, or null if not set
     */
    public Integer getMaxTokens() {
        return maxTokens;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AIConfig aiConfig = (AIConfig) o;
        return enabled == aiConfig.enabled &&
                maxRetries == aiConfig.maxRetries &&
                Objects.equals(baseUrl, aiConfig.baseUrl) &&
                Objects.equals(model, aiConfig.model) &&
                Objects.equals(timeout, aiConfig.timeout) &&
                Objects.equals(temperature, aiConfig.temperature) &&
                Objects.equals(maxTokens, aiConfig.maxTokens);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, baseUrl, model, timeout, maxRetries, temperature, maxTokens);
    }

    @Override
    public String toString() {
        return String.format("AIConfig[enabled=%s, model=%s, baseUrl=%s]", enabled, model, baseUrl);
    }

    /**
     * Builder for creating AIConfig instances.
     */
    public static final class Builder {
        private boolean enabled = true;
        private String baseUrl = "http://localhost:11434";
        private String model = "llama3.2";
        private Duration timeout = Duration.ofSeconds(120);
        private int maxRetries = 3;
        private Double temperature;
        private Integer maxTokens;

        private Builder() {
        }

        /**
         * Sets whether AI is enabled.
         *
         * @param enabled true to enable AI
         * @return this builder
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Sets the base URL.
         *
         * @param baseUrl the URL, must not be null or blank
         * @return this builder
         * @throws IllegalArgumentException if baseUrl is null or blank
         */
        public Builder baseUrl(String baseUrl) {
            if (baseUrl == null || baseUrl.isBlank()) {
                throw new IllegalArgumentException("baseUrl must not be null or blank");
            }
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the AI model.
         *
         * @param model the model name, must not be null or blank
         * @return this builder
         * @throws IllegalArgumentException if model is null or blank
         */
        public Builder model(String model) {
            if (model == null || model.isBlank()) {
                throw new IllegalArgumentException("model must not be null or blank");
            }
            this.model = model;
            return this;
        }

        /**
         * Sets the request timeout.
         *
         * @param timeout the timeout duration, must not be null or negative
         * @return this builder
         * @throws IllegalArgumentException if timeout is null or negative
         */
        public Builder timeout(Duration timeout) {
            if (timeout == null || timeout.isNegative()) {
                throw new IllegalArgumentException("timeout must not be null or negative");
            }
            this.timeout = timeout;
            return this;
        }

        /**
         * Sets the max retries.
         *
         * @param maxRetries the max retries, must not be negative
         * @return this builder
         * @throws IllegalArgumentException if maxRetries is negative
         */
        public Builder maxRetries(int maxRetries) {
            if (maxRetries < 0) {
                throw new IllegalArgumentException("maxRetries must not be negative");
            }
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Sets the temperature.
         *
         * @param temperature the temperature (0.0-1.0), may be null
         * @return this builder
         * @throws IllegalArgumentException if temperature is out of range
         */
        public Builder temperature(Double temperature) {
            if (temperature != null && (temperature < 0.0 || temperature > 1.0)) {
                throw new IllegalArgumentException("temperature must be between 0.0 and 1.0");
            }
            this.temperature = temperature;
            return this;
        }

        /**
         * Sets the max tokens.
         *
         * @param maxTokens the max tokens, may be null
         * @return this builder
         * @throws IllegalArgumentException if maxTokens is not positive
         */
        public Builder maxTokens(Integer maxTokens) {
            if (maxTokens != null && maxTokens <= 0) {
                throw new IllegalArgumentException("maxTokens must be positive");
            }
            this.maxTokens = maxTokens;
            return this;
        }

        /**
         * Builds the AIConfig instance.
         *
         * @return the built config
         */
        public AIConfig build() {
            return new AIConfig(this);
        }
    }
}
