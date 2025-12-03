package io.javasage.ai.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javasage.ai.security.EndpointValidator;
import io.javasage.api.exception.AIServiceException;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LLM provider implementation for OpenAI-compatible APIs.
 *
 * <p>This provider works with OpenAI API and any compatible endpoint
 * (such as local LLMs with OpenAI-compatible servers, Azure OpenAI, etc.)
 *
 * <p>Note: This is designed for local/private deployments. For cloud APIs,
 * ensure you understand the data privacy implications.
 *
 * @since 1.0.0
 */
public class OpenAICompatibleProvider implements LLMProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenAICompatibleProvider.class);

    private static final String PROVIDER_NAME = "openai";
    private static final MediaType JSON = MediaType.parse("application/json");
    private static final double DEFAULT_TEMPERATURE = 0.3;
    private static final int DEFAULT_MAX_TOKENS = 2048;

    private final String endpoint;
    private final String apiKey;
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor;
    private String currentModel;
    private final Map<String, Object> defaultOptions;

    /**
     * Creates an OpenAI-compatible provider with default local endpoint.
     */
    public OpenAICompatibleProvider() {
        this("http://localhost:8080/v1", null, "gpt-3.5-turbo");
    }

    /**
     * Creates an OpenAI-compatible provider.
     *
     * @param endpoint the API endpoint (e.g., "http://localhost:8080/v1" or "https://api.openai.com/v1")
     * @param apiKey   the API key (can be null for local deployments)
     * @param model    the model to use
     */
    public OpenAICompatibleProvider(String endpoint, String apiKey, String model) {
        EndpointValidator.validateEndpoint(endpoint);

        this.endpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        this.apiKey = apiKey;
        this.currentModel = model;
        this.objectMapper = new ObjectMapper();
        this.executor = Executors.newCachedThreadPool();
        this.defaultOptions = new HashMap<>();
        this.defaultOptions.put("temperature", DEFAULT_TEMPERATURE);
        this.defaultOptions.put("max_tokens", DEFAULT_MAX_TOKENS);

        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean isAvailable() {
        try {
            Request request = buildRequest(endpoint + "/models", "GET", null);
            try (Response response = client.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (Exception e) {
            log.debug("Provider availability check failed: {}", e.getMessage());
            return false;
        }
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

            // Build chat completion request
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", currentModel);
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("temperature", mergedOptions.get("temperature"));
            requestBody.put("max_tokens", mergedOptions.get("max_tokens"));

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            Request request = buildRequest(endpoint + "/chat/completions", "POST", jsonBody);

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new AIServiceException("API request failed: " + response.code() + " " + response.message());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AIServiceException("Empty response from API");
                }

                ChatCompletionResponse chatResponse = objectMapper.readValue(
                        body.string(), ChatCompletionResponse.class);

                if (chatResponse.choices == null || chatResponse.choices.isEmpty()) {
                    throw new AIServiceException("No choices in response");
                }

                return chatResponse.choices.get(0).message.content;
            }
        } catch (IOException e) {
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
        // For simplicity, use non-streaming and simulate streaming
        String result = generate(prompt);
        callback.onToken(result, true);
        return result;
    }

    @Override
    public List<String> listModels() {
        try {
            Request request = buildRequest(endpoint + "/models", "GET", null);

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.warn("Failed to list models: {}", response.code());
                    return List.of(currentModel);
                }

                ResponseBody body = response.body();
                if (body == null) {
                    return List.of(currentModel);
                }

                ModelsResponse modelsResponse = objectMapper.readValue(
                        body.string(), ModelsResponse.class);

                List<String> models = new ArrayList<>();
                if (modelsResponse.data != null) {
                    for (ModelInfo model : modelsResponse.data) {
                        models.add(model.id);
                    }
                }
                return models;
            }
        } catch (Exception e) {
            log.warn("Failed to list models: {}", e.getMessage());
            return List.of(currentModel);
        }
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
     * @param temperature the temperature value (0.0-2.0)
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
        defaultOptions.put("max_tokens", maxTokens);
    }

    @Override
    public void close() {
        executor.shutdown();
    }

    private Request buildRequest(String url, String method, String jsonBody) {
        Request.Builder builder = new Request.Builder()
                .url(url)
                .header("Content-Type", "application/json");

        if (apiKey != null && !apiKey.isBlank()) {
            builder.header("Authorization", "Bearer " + apiKey);
        }

        if ("POST".equals(method) && jsonBody != null) {
            builder.post(RequestBody.create(jsonBody, JSON));
        } else {
            builder.get();
        }

        return builder.build();
    }

    // Response DTOs

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ChatCompletionResponse {
        public String id;
        public String object;
        public long created;
        public String model;
        public List<Choice> choices;
        public Usage usage;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Choice {
        public int index;
        public Message message;
        @JsonProperty("finish_reason")
        public String finishReason;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Message {
        public String role;
        public String content;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Usage {
        @JsonProperty("prompt_tokens")
        public int promptTokens;
        @JsonProperty("completion_tokens")
        public int completionTokens;
        @JsonProperty("total_tokens")
        public int totalTokens;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ModelsResponse {
        public String object;
        public List<ModelInfo> data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ModelInfo {
        public String id;
        public String object;
        public long created;
        @JsonProperty("owned_by")
        public String ownedBy;
    }
}
