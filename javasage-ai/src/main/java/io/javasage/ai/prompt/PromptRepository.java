package io.javasage.ai.prompt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for managing prompt templates.
 *
 * <p>Loads templates from resources and external files, with caching.
 *
 * @since 1.0.0
 */
public class PromptRepository {

    private static final Logger log = LoggerFactory.getLogger(PromptRepository.class);

    private static final String RESOURCE_PREFIX = "/prompts/";
    private static final PromptRepository INSTANCE = new PromptRepository();

    private final Map<String, PromptTemplate> templates;
    private Path externalPromptDir;

    private PromptRepository() {
        this.templates = new ConcurrentHashMap<>();
        loadBuiltInTemplates();
    }

    /**
     * Gets the singleton instance.
     *
     * @return the repository instance
     */
    public static PromptRepository getInstance() {
        return INSTANCE;
    }

    /**
     * Gets a template by name.
     *
     * @param name the template name
     * @return the template, or empty if not found
     */
    public Optional<PromptTemplate> get(String name) {
        // Check cache first
        if (templates.containsKey(name)) {
            return Optional.of(templates.get(name));
        }

        // Try to load from external directory
        if (externalPromptDir != null) {
            PromptTemplate loaded = loadFromFile(externalPromptDir.resolve(name + ".txt"));
            if (loaded != null) {
                templates.put(name, loaded);
                return Optional.of(loaded);
            }
        }

        // Try to load from resources
        PromptTemplate loaded = loadFromResource(name);
        if (loaded != null) {
            templates.put(name, loaded);
            return Optional.of(loaded);
        }

        return Optional.empty();
    }

    /**
     * Gets a template, throwing if not found.
     *
     * @param name the template name
     * @return the template
     * @throws IllegalArgumentException if template not found
     */
    public PromptTemplate getRequired(String name) {
        return get(name).orElseThrow(() ->
            new IllegalArgumentException("Template not found: " + name));
    }

    /**
     * Registers a template.
     *
     * @param template the template to register
     */
    public void register(PromptTemplate template) {
        templates.put(template.getName(), template);
        log.debug("Registered template: {}", template.getName());
    }

    /**
     * Sets the external prompt directory.
     *
     * @param dir the directory path
     */
    public void setExternalPromptDirectory(Path dir) {
        this.externalPromptDir = dir;
        log.info("External prompt directory set to: {}", dir);
    }

    /**
     * Reloads all templates from sources.
     */
    public void reload() {
        templates.clear();
        loadBuiltInTemplates();
        log.info("Templates reloaded");
    }

    /**
     * Lists all registered template names.
     *
     * @return set of template names
     */
    public java.util.Set<String> listTemplates() {
        return java.util.Collections.unmodifiableSet(templates.keySet());
    }

    private void loadBuiltInTemplates() {
        // Class documentation
        register(new PromptTemplate(
            "class-doc",
            """
            You are a Java documentation expert. Generate a Javadoc comment for the following {{classType}}.

            Requirements:
            - Be concise but informative
            - Explain the purpose and responsibility
            - Include @since 1.0.0 tag
            - Do not include implementation details

            Code:
            ```java
            {{code}}
            ```

            Generate only the Javadoc comment, no explanation.
            """,
            "Template for class-level documentation"
        ));

        // Method documentation
        register(new PromptTemplate(
            "method-doc",
            """
            You are a Java documentation expert. Generate a Javadoc comment for the following method.

            Requirements:
            - Explain what the method does
            - Document all @param parameters
            - Document @return if non-void
            - Document @throws for declared exceptions
            - Be concise

            Code:
            ```java
            {{code}}
            ```

            Generate only the Javadoc comment, no explanation.
            """,
            "Template for method documentation"
        ));

        // Code explanation
        register(new PromptTemplate(
            "explain",
            """
            Explain the following Java code in simple terms.
            Focus on what it does, not how it's implemented.

            Code:
            ```java
            {{code}}
            ```

            Provide a clear, concise explanation.
            """,
            "Template for code explanation"
        ));

        // Improvement suggestions
        register(new PromptTemplate(
            "improve",
            """
            Review the following Java code and suggest improvements.
            Consider: readability, performance, best practices, and potential bugs.

            Code:
            ```java
            {{code}}
            ```

            Provide specific, actionable suggestions.
            """,
            "Template for code improvement suggestions"
        ));

        log.debug("Loaded {} built-in templates", templates.size());
    }

    private PromptTemplate loadFromResource(String name) {
        String resourcePath = RESOURCE_PREFIX + name + ".txt";
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                return null;
            }
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return new PromptTemplate(name, content);
        } catch (IOException e) {
            log.warn("Failed to load template from resource: {}", resourcePath, e);
            return null;
        }
    }

    private PromptTemplate loadFromFile(Path path) {
        if (!Files.exists(path)) {
            return null;
        }
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            String name = path.getFileName().toString().replace(".txt", "");
            return new PromptTemplate(name, content);
        } catch (IOException e) {
            log.warn("Failed to load template from file: {}", path, e);
            return null;
        }
    }
}
