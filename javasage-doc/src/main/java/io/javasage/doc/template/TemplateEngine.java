package io.javasage.doc.template;

import java.util.Map;

/**
 * Interface for template rendering engines.
 *
 * <p>Abstracts the template rendering mechanism to allow different
 * implementations (Mustache, FreeMarker, Thymeleaf, etc.).
 *
 * @since 1.0.0
 */
public interface TemplateEngine {

    /**
     * Gets the engine name.
     *
     * @return the engine name
     */
    String getName();

    /**
     * Renders a template with the given context.
     *
     * @param templateName the template name (without extension)
     * @param context      the data context for rendering
     * @return the rendered output
     */
    String render(String templateName, Map<String, Object> context);

    /**
     * Renders a template string with the given context.
     *
     * @param templateContent the template content as string
     * @param context         the data context for rendering
     * @return the rendered output
     */
    String renderString(String templateContent, Map<String, Object> context);

    /**
     * Checks if a template exists.
     *
     * @param templateName the template name
     * @return true if the template exists
     */
    boolean hasTemplate(String templateName);

    /**
     * Registers a template from string content.
     *
     * @param name    the template name
     * @param content the template content
     */
    void registerTemplate(String name, String content);

    /**
     * Gets the file extension for templates of this engine.
     *
     * @return the file extension (e.g., "mustache", "ftl")
     */
    String getTemplateExtension();
}
