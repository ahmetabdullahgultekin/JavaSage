package io.javasage.ai.service;

import io.javasage.ai.client.OllamaClient;
import io.javasage.api.exception.AIServiceException;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.service.CommentGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * AI-powered comment generator using Ollama.
 *
 * <p>This service generates JavaDoc-style comments for methods,
 * classes, and packages using a local LLM via Ollama.
 *
 * @since 1.0.0
 */
public class AICommentService implements CommentGenerator {

    private static final Logger log = LoggerFactory.getLogger(AICommentService.class);

    private final OllamaClient ollamaClient;
    private final String modelName;
    private final OllamaClient.GenerationOptions options;

    /**
     * Creates a new AICommentService.
     *
     * @param ollamaClient the Ollama client to use
     * @param modelName    the model name to use for generation
     */
    public AICommentService(OllamaClient ollamaClient, String modelName) {
        this.ollamaClient = Objects.requireNonNull(ollamaClient, "ollamaClient must not be null");
        this.modelName = Objects.requireNonNull(modelName, "modelName must not be null");
        this.options = new OllamaClient.GenerationOptions()
                .temperature(0.1)
                .topP(0.9)
                .numPredict(512);
    }

    /**
     * Creates a new AICommentService with custom generation options.
     *
     * @param ollamaClient the Ollama client to use
     * @param modelName    the model name
     * @param options      generation options
     */
    public AICommentService(OllamaClient ollamaClient, String modelName,
                            OllamaClient.GenerationOptions options) {
        this.ollamaClient = Objects.requireNonNull(ollamaClient, "ollamaClient must not be null");
        this.modelName = Objects.requireNonNull(modelName, "modelName must not be null");
        this.options = options != null ? options : new OllamaClient.GenerationOptions();
    }

    @Override
    public String generateMethodComment(MethodInfo method) {
        return generateMethodComment(method, null);
    }

    @Override
    public String generateMethodComment(MethodInfo method, ClassInfo containingClass) {
        Objects.requireNonNull(method, "method must not be null");

        String prompt = buildMethodPrompt(method, containingClass);
        log.debug("Generating comment for method: {}", method.getName());

        try {
            String response = ollamaClient.generate(modelName, prompt, options);
            return cleanupComment(response);
        } catch (AIServiceException e) {
            log.warn("Failed to generate method comment for {}: {}", method.getName(), e.getMessage());
            return null;
        }
    }

    @Override
    public String generateClassSummary(ClassInfo classInfo) {
        Objects.requireNonNull(classInfo, "classInfo must not be null");

        String prompt = buildClassPrompt(classInfo);
        log.debug("Generating summary for class: {}", classInfo.getName());

        try {
            String response = ollamaClient.generate(modelName, prompt, options);
            return cleanupComment(response);
        } catch (AIServiceException e) {
            log.warn("Failed to generate class summary for {}: {}", classInfo.getName(), e.getMessage());
            return null;
        }
    }

    @Override
    public String generatePackageSummary(PackageInfo packageInfo) {
        Objects.requireNonNull(packageInfo, "packageInfo must not be null");

        String prompt = buildPackagePrompt(packageInfo);
        log.debug("Generating summary for package: {}", packageInfo.getName());

        try {
            String response = ollamaClient.generate(modelName, prompt, options);
            return cleanupComment(response);
        } catch (AIServiceException e) {
            log.warn("Failed to generate package summary for {}: {}", packageInfo.getName(), e.getMessage());
            return null;
        }
    }

    @Override
    public boolean isAvailable() {
        if (!ollamaClient.isAvailable()) {
            return false;
        }
        return ollamaClient.isModelAvailable(modelName);
    }

    private String buildMethodPrompt(MethodInfo method, ClassInfo containingClass) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a concise JavaDoc comment for this Java method.\n");
        sb.append("Only output the comment text, no code fences or extra explanation.\n\n");

        if (containingClass != null) {
            sb.append("Class: ").append(containingClass.getName()).append("\n");
        }

        sb.append("Method signature: ").append(method.getSignature()).append("\n");

        if (method.getBody() != null && method.getBody().length() < 2000) {
            sb.append("\nMethod body:\n").append(method.getBody()).append("\n");
        }

        sb.append("\nWrite a brief description of what this method does, ");
        sb.append("including @param and @return tags if applicable. ");
        sb.append("Be concise and professional.");

        return sb.toString();
    }

    private String buildClassPrompt(ClassInfo classInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a concise JavaDoc summary for this Java ");
        sb.append(classInfo.getClassType().getKeyword()).append(".\n");
        sb.append("Only output the comment text, no code fences.\n\n");

        sb.append("Name: ").append(classInfo.getQualifiedName()).append("\n");

        if (classInfo.getSuperClass() != null) {
            sb.append("Extends: ").append(classInfo.getSuperClass()).append("\n");
        }

        if (!classInfo.getInterfaces().isEmpty()) {
            sb.append("Implements: ").append(String.join(", ", classInfo.getInterfaces())).append("\n");
        }

        sb.append("\nFields:\n");
        classInfo.getFields().stream()
                .limit(10)
                .forEach(f -> sb.append("  - ").append(f.getType()).append(" ").append(f.getName()).append("\n"));

        sb.append("\nMethods:\n");
        classInfo.getMethods().stream()
                .limit(10)
                .forEach(m -> sb.append("  - ").append(m.getSignature()).append("\n"));

        sb.append("\nWrite a 2-3 sentence description of what this class does and its purpose. ");
        sb.append("Be concise and professional.");

        return sb.toString();
    }

    private String buildPackagePrompt(PackageInfo packageInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a concise package-info description for this Java package.\n");
        sb.append("Only output the description text.\n\n");

        sb.append("Package: ").append(packageInfo.getName()).append("\n");
        sb.append("Classes in this package:\n");

        packageInfo.getClasses().stream()
                .limit(15)
                .forEach(c -> {
                    sb.append("  - ").append(c.getName());
                    sb.append(" (").append(c.getClassType().getKeyword()).append(")");
                    sb.append("\n");
                });

        sb.append("\nWrite a brief description of what this package contains and its purpose. ");
        sb.append("Be concise.");

        return sb.toString();
    }

    private String cleanupComment(String response) {
        if (response == null) {
            return null;
        }

        // Remove code fences if present
        String cleaned = response.trim();
        if (cleaned.startsWith("```")) {
            int endFence = cleaned.indexOf("```", 3);
            if (endFence > 0) {
                cleaned = cleaned.substring(cleaned.indexOf('\n', 3) + 1, endFence).trim();
            }
        }

        // Remove leading asterisks and "/*" patterns if the model included them
        cleaned = cleaned.replaceAll("^/\\*\\*?\\s*", "");
        cleaned = cleaned.replaceAll("\\s*\\*/\\s*$", "");

        // Clean up each line
        String[] lines = cleaned.split("\n");
        StringBuilder result = new StringBuilder();
        for (String line : lines) {
            String trimmed = line.trim();
            // Remove leading asterisks common in JavaDoc
            if (trimmed.startsWith("* ")) {
                trimmed = trimmed.substring(2);
            } else if (trimmed.equals("*")) {
                trimmed = "";
            }
            if (!result.isEmpty()) {
                result.append("\n");
            }
            result.append(trimmed);
        }

        return result.toString().trim();
    }
}
