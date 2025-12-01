package io.javasage.ai.prompt;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Template for generating prompts with variable substitution.
 *
 * <p>Supports simple variable replacement using {{variable}} syntax.
 *
 * @since 1.0.0
 */
public class PromptTemplate {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*(\\w+)\\s*}}");

    private final String name;
    private final String template;
    private final String description;
    private final Map<String, String> defaultValues;

    /**
     * Creates a new prompt template.
     *
     * @param name     the template name
     * @param template the template string
     */
    public PromptTemplate(String name, String template) {
        this(name, template, "", new HashMap<>());
    }

    /**
     * Creates a new prompt template with description.
     *
     * @param name        the template name
     * @param template    the template string
     * @param description the template description
     */
    public PromptTemplate(String name, String template, String description) {
        this(name, template, description, new HashMap<>());
    }

    /**
     * Creates a new prompt template with defaults.
     *
     * @param name          the template name
     * @param template      the template string
     * @param description   the template description
     * @param defaultValues default values for variables
     */
    public PromptTemplate(String name, String template, String description,
                          Map<String, String> defaultValues) {
        this.name = name;
        this.template = template;
        this.description = description;
        this.defaultValues = new HashMap<>(defaultValues);
    }

    /**
     * Gets the template name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the raw template string.
     *
     * @return the template
     */
    public String getTemplate() {
        return template;
    }

    /**
     * Gets the template description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Renders the template with the given variables.
     *
     * @param variables the variable values
     * @return the rendered prompt
     */
    public String render(Map<String, String> variables) {
        Map<String, String> merged = new HashMap<>(defaultValues);
        merged.putAll(variables);

        StringBuilder result = new StringBuilder();
        Matcher matcher = VARIABLE_PATTERN.matcher(template);

        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = merged.getOrDefault(varName, "");
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * Renders the template with a single variable.
     *
     * @param varName the variable name
     * @param value   the variable value
     * @return the rendered prompt
     */
    public String render(String varName, String value) {
        return render(Map.of(varName, value));
    }

    /**
     * Gets all variable names in the template.
     *
     * @return set of variable names
     */
    public java.util.Set<String> getVariables() {
        java.util.Set<String> variables = new java.util.HashSet<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        while (matcher.find()) {
            variables.add(matcher.group(1));
        }
        return variables;
    }

    /**
     * Sets a default value for a variable.
     *
     * @param varName the variable name
     * @param value   the default value
     * @return this template for chaining
     */
    public PromptTemplate withDefault(String varName, String value) {
        defaultValues.put(varName, value);
        return this;
    }

    @Override
    public String toString() {
        return "PromptTemplate{name='" + name + "', variables=" + getVariables() + "}";
    }
}
