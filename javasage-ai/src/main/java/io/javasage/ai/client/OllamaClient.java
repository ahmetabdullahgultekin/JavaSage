package io.javasage.ai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javasage.api.exception.AIServiceException;
import io.javasage.ai.security.EndpointValidator;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * HTTP client for interacting with the Ollama API.
 *
 * <p>This client provides methods for generating text and
 * checking model availability.
 *
 * @since 1.0.0
 */
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);
    private static final MediaType JSON = MediaType.get("application/json");

    private final String baseUrl;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final EndpointValidator ENDPOINT_VALIDATOR = new EndpointValidator();

    /**
     * Creates a new OllamaClient with default settings.
     *
     * @param baseUrl the Ollama API base URL (e.g., "http://localhost:11434")
     */
    public OllamaClient(String baseUrl) {
        this(baseUrl, Duration.ofSeconds(30), Duration.ofSeconds(300));
    }

    /**
     * Creates a new OllamaClient with custom timeouts.
     *
     * @param baseUrl           the Ollama API base URL
     * @param connectionTimeout connection timeout
     * @param readTimeout       read timeout for generation requests
     */
    public OllamaClient(String baseUrl, Duration connectionTimeout, Duration readTimeout) {
        Objects.requireNonNull(baseUrl, "baseUrl must not be null");

        // Security: Validate endpoint before accepting to prevent SSRF attacks
        EndpointValidator.ValidationResult validation = ENDPOINT_VALIDATOR.validate(baseUrl);
        if (!validation.isValid()) {
            throw new AIServiceException("Invalid or disallowed endpoint URL: " + validation.getMessage());
        }

        this.baseUrl = baseUrl.replaceAll("/$", "");
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(connectionTimeout)
                .readTimeout(readTimeout)
                .writeTimeout(Duration.ofSeconds(60))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Generates text using the specified model.
     *
     * @param model  the model name (e.g., "qwen2.5-coder:7b")
     * @param prompt the prompt text
     * @return the generated text
     * @throws AIServiceException if generation fails
     */
    public String generate(String model, String prompt) {
        return generate(model, prompt, null);
    }

    /**
     * Generates text with additional options.
     *
     * @param model   the model name
     * @param prompt  the prompt text
     * @param options additional generation options
     * @return the generated text
     * @throws AIServiceException if generation fails
     */
    public String generate(String model, String prompt, GenerationOptions options) {
        log.debug("Generating with model: {}, prompt length: {}", model, prompt.length());

        GenerateRequest request = new GenerateRequest();
        request.model = model;
        request.prompt = prompt;
        request.stream = false;

        if (options != null) {
            request.options = options.toMap();
        }

        try {
            String requestBody = objectMapper.writeValueAsString(request);

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/api/generate")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new AIServiceException("Ollama API error: " + response.code() + " " + response.message());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AIServiceException("Empty response from Ollama");
                }

                GenerateResponse generateResponse = objectMapper.readValue(body.string(), GenerateResponse.class);
                log.debug("Generation complete, response length: {}", generateResponse.response.length());

                return generateResponse.response;
            }
        } catch (IOException e) {
            throw new AIServiceException("Failed to communicate with Ollama: " + e.getMessage(), e);
        }
    }

    /**
     * Lists available models.
     *
     * @return list of available model names
     * @throws AIServiceException if the request fails
     */
    public List<String> listModels() {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/tags")
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new AIServiceException("Failed to list models: " + response.code());
            }

            ResponseBody body = response.body();
            if (body == null) {
                throw new AIServiceException("Empty response from Ollama");
            }

            ModelsResponse modelsResponse = objectMapper.readValue(body.string(), ModelsResponse.class);
            return modelsResponse.models.stream()
                    .map(m -> m.name)
                    .toList();
        } catch (IOException e) {
            throw new AIServiceException("Failed to list models: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a specific model is available.
     *
     * @param model the model name to check
     * @return true if the model is available
     */
    public boolean isModelAvailable(String model) {
        try {
            List<String> models = listModels();
            return models.stream().anyMatch(m -> m.equals(model) || m.startsWith(model + ":"));
        } catch (AIServiceException e) {
            log.warn("Failed to check model availability: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the Ollama server is reachable.
     *
     * @return true if the server is reachable
     */
    public boolean isAvailable() {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/tags")
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            return response.isSuccessful();
        } catch (IOException e) {
            log.debug("Ollama not available: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets information about a model.
     *
     * @param model the model name
     * @return model information, or null if not found
     */
    public ModelInfo getModelInfo(String model) {
        try {
            List<String> models = listModels();
            for (String m : models) {
                if (m.equals(model) || m.startsWith(model + ":")) {
                    return new ModelInfo(m, true);
                }
            }
            return null;
        } catch (AIServiceException e) {
            return null;
        }
    }

    /**
     * Generates text with options as a map.
     *
     * @param model   the model name
     * @param prompt  the prompt text
     * @param options generation options as map
     * @return the generated text
     * @throws AIServiceException if generation fails
     */
    public String generate(String model, String prompt, Map<String, Object> options) {
        log.debug("Generating with model: {}, prompt length: {}", model, prompt.length());

        GenerateRequest request = new GenerateRequest();
        request.model = model;
        request.prompt = prompt;
        request.stream = false;
        request.options = options;

        try {
            String requestBody = objectMapper.writeValueAsString(request);

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/api/generate")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new AIServiceException("Ollama API error: " + response.code() + " " + response.message());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AIServiceException("Empty response from Ollama");
                }

                GenerateResponse generateResponse = objectMapper.readValue(body.string(), GenerateResponse.class);
                log.debug("Generation complete, response length: {}", generateResponse.response.length());

                return generateResponse.response;
            }
        } catch (IOException e) {
            throw new AIServiceException("Failed to communicate with Ollama: " + e.getMessage(), e);
        }
    }

    /**
     * Generates text with streaming response.
     *
     * @param model    the model name
     * @param prompt   the prompt text
     * @param options  generation options
     * @param callback callback for each token
     * @throws AIServiceException if generation fails
     */
    public void generateStreaming(String model, String prompt, Map<String, Object> options,
                                  StreamCallback callback) {
        log.debug("Streaming generation with model: {}", model);

        GenerateRequest request = new GenerateRequest();
        request.model = model;
        request.prompt = prompt;
        request.stream = true;
        request.options = options;

        try {
            String requestBody = objectMapper.writeValueAsString(request);

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/api/generate")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new AIServiceException("Ollama API error: " + response.code());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AIServiceException("Empty response from Ollama");
                }

                // Read streaming response line by line
                java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(body.byteStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isEmpty()) {
                        GenerateResponse chunk = objectMapper.readValue(line, GenerateResponse.class);
                        callback.onToken(chunk.response, chunk.done);
                    }
                }
            }
        } catch (IOException e) {
            throw new AIServiceException("Failed to stream from Ollama: " + e.getMessage(), e);
        }
    }

    /**
     * Callback interface for streaming responses.
     */
    @FunctionalInterface
    public interface StreamCallback {
        void onToken(String token, boolean done);
    }

    // Request/Response DTOs

    private static class GenerateRequest {
        public String model;
        public String prompt;
        public boolean stream;
        public Map<String, Object> options;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class GenerateResponse {
        public String model;
        public String response;
        public boolean done;
        @JsonProperty("total_duration")
        public long totalDuration;
        @JsonProperty("eval_count")
        public int evalCount;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ModelsResponse {
        public List<ModelEntry> models = List.of();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ModelEntry {
        public String name;
        public String model;
        @JsonProperty("modified_at")
        public String modifiedAt;
        public long size;
    }

    /**
     * Model information.
     */
    public record ModelInfo(String name, boolean available) {
    }

    /**
     * Generation options for controlling output.
     */
    public static class GenerationOptions {
        private Double temperature;
        private Double topP;
        private Integer topK;
        private Integer numPredict;
        private Integer numCtx;

        public GenerationOptions temperature(double temperature) {
            this.temperature = temperature;
            return this;
        }

        public GenerationOptions topP(double topP) {
            this.topP = topP;
            return this;
        }

        public GenerationOptions topK(int topK) {
            this.topK = topK;
            return this;
        }

        public GenerationOptions numPredict(int numPredict) {
            this.numPredict = numPredict;
            return this;
        }

        public GenerationOptions numCtx(int numCtx) {
            this.numCtx = numCtx;
            return this;
        }

        Map<String, Object> toMap() {
            java.util.HashMap<String, Object> map = new java.util.HashMap<>();
            if (temperature != null) map.put("temperature", temperature);
            if (topP != null) map.put("top_p", topP);
            if (topK != null) map.put("top_k", topK);
            if (numPredict != null) map.put("num_predict", numPredict);
            if (numCtx != null) map.put("num_ctx", numCtx);
            return map;
        }
    }
}
