package io.javasage.ai.provider;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Interface for LLM (Large Language Model) providers.
 *
 * <p>This interface abstracts the interaction with different LLM backends,
 * allowing JavaSage to work with various AI providers like Ollama, OpenAI, etc.
 *
 * @since 1.0.0
 */
public interface LLMProvider {

    /**
     * Gets the provider name.
     *
     * @return the provider name (e.g., "ollama", "openai")
     */
    String getName();

    /**
     * Checks if the provider is available and ready.
     *
     * @return true if the provider is available
     */
    boolean isAvailable();

    /**
     * Generates a completion for the given prompt.
     *
     * @param prompt the input prompt
     * @return the generated text
     */
    String generate(String prompt);

    /**
     * Generates a completion with specific options.
     *
     * @param prompt  the input prompt
     * @param options generation options (temperature, max_tokens, etc.)
     * @return the generated text
     */
    String generate(String prompt, Map<String, Object> options);

    /**
     * Generates a completion asynchronously.
     *
     * @param prompt the input prompt
     * @return a future with the generated text
     */
    CompletableFuture<String> generateAsync(String prompt);

    /**
     * Generates a completion asynchronously with options.
     *
     * @param prompt  the input prompt
     * @param options generation options
     * @return a future with the generated text
     */
    CompletableFuture<String> generateAsync(String prompt, Map<String, Object> options);

    /**
     * Generates a streaming completion.
     *
     * @param prompt   the input prompt
     * @param callback callback for each generated token
     * @return the complete generated text
     */
    String generateStreaming(String prompt, StreamCallback callback);

    /**
     * Lists available models.
     *
     * @return list of model names
     */
    List<String> listModels();

    /**
     * Gets the currently configured model.
     *
     * @return the model name
     */
    String getCurrentModel();

    /**
     * Sets the model to use for generation.
     *
     * @param model the model name
     */
    void setModel(String model);

    /**
     * Gets the default options for this provider.
     *
     * @return map of default options
     */
    Map<String, Object> getDefaultOptions();

    /**
     * Closes any resources held by this provider.
     */
    void close();

    /**
     * Callback interface for streaming responses.
     */
    @FunctionalInterface
    interface StreamCallback {
        /**
         * Called for each token in the stream.
         *
         * @param token the generated token
         * @param done  true if this is the last token
         */
        void onToken(String token, boolean done);
    }
}
