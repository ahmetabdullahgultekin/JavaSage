package io.javasage.doc.template;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple template engine with Mustache-like syntax.
 *
 * <p>Supports basic variable substitution, conditionals, and loops.
 *
 * <p>Syntax:
 * <ul>
 *   <li>{{variable}} - Simple variable substitution</li>
 *   <li>{{#condition}}...{{/condition}} - Conditional block</li>
 *   <li>{{#items}}...{{/items}} - Loop over collection</li>
 *   <li>{{^condition}}...{{/condition}} - Inverted conditional</li>
 * </ul>
 *
 * @since 1.0.0
 */
public class SimpleTemplateEngine implements TemplateEngine {

    private static final Logger log = LoggerFactory.getLogger(SimpleTemplateEngine.class);

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*(\\w+(?:\\.\\w+)*)\\s*}}");
    private static final Pattern SECTION_PATTERN = Pattern.compile("\\{\\{#(\\w+)}}(.*?)\\{\\{/(\\1)}}",
            Pattern.DOTALL);
    private static final Pattern INVERTED_PATTERN = Pattern.compile("\\{\\{\\^(\\w+)}}(.*?)\\{\\{/(\\1)}}",
            Pattern.DOTALL);

    private static final String TEMPLATE_PATH = "/templates/";

    /**
     * Blocked method names that should never be accessible via template reflection.
     * These methods could be exploited for security attacks.
     */
    private static final java.util.Set<String> BLOCKED_METHODS = java.util.Set.of(
            "getClass",    // Prevents access to Class object and further reflection
            "hashCode",    // Not useful for templates, potential fingerprinting
            "notify",      // Thread manipulation
            "notifyAll",   // Thread manipulation
            "wait"         // Thread manipulation
    );

    private final Map<String, String> templates;

    /**
     * Creates a new SimpleTemplateEngine.
     */
    public SimpleTemplateEngine() {
        this.templates = new HashMap<>();
        loadBuiltInTemplates();
    }

    @Override
    public String getName() {
        return "simple";
    }

    @Override
    public String render(String templateName, Map<String, Object> context) {
        String template = templates.get(templateName);
        if (template == null) {
            template = loadTemplate(templateName);
            if (template == null) {
                throw new IllegalArgumentException("Template not found: " + templateName);
            }
            templates.put(templateName, template);
        }
        return renderString(template, context);
    }

    @Override
    public String renderString(String templateContent, Map<String, Object> context) {
        String result = templateContent;

        // Process sections (loops and conditionals)
        result = processSections(result, context);

        // Process inverted sections
        result = processInvertedSections(result, context);

        // Process variables
        result = processVariables(result, context);

        return result;
    }

    @Override
    public boolean hasTemplate(String templateName) {
        return templates.containsKey(templateName) || loadTemplate(templateName) != null;
    }

    @Override
    public void registerTemplate(String name, String content) {
        templates.put(name, content);
    }

    @Override
    public String getTemplateExtension() {
        return "tpl";
    }

    private String processSections(String template, Map<String, Object> context) {
        Matcher matcher = SECTION_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String varName = matcher.group(1);
            String content = matcher.group(2);
            Object value = resolveValue(varName, context);

            String replacement = "";
            if (value != null) {
                if (value instanceof Iterable<?> iterable) {
                    StringBuilder sb = new StringBuilder();
                    for (Object item : iterable) {
                        Map<String, Object> itemContext = new HashMap<>(context);
                        if (item instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> mapItem = (Map<String, Object>) item;
                            itemContext.putAll(mapItem);
                        } else {
                            itemContext.put(".", item);
                            itemContext.put("this", item);
                        }
                        sb.append(renderString(content, itemContext));
                    }
                    replacement = sb.toString();
                } else if (value instanceof Boolean bool) {
                    if (bool) {
                        replacement = renderString(content, context);
                    }
                } else {
                    replacement = renderString(content, context);
                }
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private String processInvertedSections(String template, Map<String, Object> context) {
        Matcher matcher = INVERTED_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String varName = matcher.group(1);
            String content = matcher.group(2);
            Object value = resolveValue(varName, context);

            String replacement = "";
            boolean isEmpty = value == null ||
                    (value instanceof Boolean && !((Boolean) value)) ||
                    (value instanceof Iterable && !((Iterable<?>) value).iterator().hasNext()) ||
                    (value instanceof String && ((String) value).isEmpty());

            if (isEmpty) {
                replacement = renderString(content, context);
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private String processVariables(String template, Map<String, Object> context) {
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String varName = matcher.group(1);
            Object value = resolveValue(varName, context);
            String replacement = value != null ? escapeHtml(value.toString()) : "";
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private Object resolveValue(String path, Map<String, Object> context) {
        String[] parts = path.split("\\.");
        Object current = context;

        for (String part : parts) {
            if (current == null) {
                return null;
            }
            if (current instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) current;
                current = map.get(part);
            } else {
                // Security: Block access to dangerous methods
                String methodName = "get" + Character.toUpperCase(part.charAt(0)) + part.substring(1);
                if (BLOCKED_METHODS.contains(methodName) || BLOCKED_METHODS.contains(part)) {
                    log.warn("Blocked attempt to access restricted method/property: {}", part);
                    return null;
                }

                // Try to get property via reflection (only public getters)
                try {
                    var method = current.getClass().getMethod(methodName);
                    // Security: Only allow methods that return simple/safe types
                    Class<?> returnType = method.getReturnType();
                    if (returnType == Class.class || returnType.getName().startsWith("java.lang.reflect")) {
                        log.warn("Blocked reflection access attempt via property: {}", part);
                        return null;
                    }
                    current = method.invoke(current);
                } catch (Exception e) {
                    try {
                        var field = current.getClass().getField(part);
                        // Security: Block fields that expose Class or reflection types
                        if (field.getType() == Class.class || field.getType().getName().startsWith("java.lang.reflect")) {
                            log.warn("Blocked reflection access attempt via field: {}", part);
                            return null;
                        }
                        current = field.get(current);
                    } catch (Exception e2) {
                        return null;
                    }
                }
            }
        }

        return current;
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String loadTemplate(String name) {
        String path = TEMPLATE_PATH + name + "." + getTemplateExtension();
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                return null;
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.warn("Failed to load template: {}", path, e);
            return null;
        }
    }

    private void loadBuiltInTemplates() {
        // Register built-in templates
        registerTemplate("class-doc", """
            <div class="class-documentation">
                <h2>{{className}}</h2>
                <p class="package">Package: {{packageName}}</p>
                {{#isInterface}}<span class="badge">Interface</span>{{/isInterface}}
                {{#isAbstract}}<span class="badge">Abstract</span>{{/isAbstract}}
                {{#javadoc}}<div class="description">{{javadoc}}</div>{{/javadoc}}

                {{#fields}}
                <section class="fields">
                    <h3>Fields</h3>
                    <ul>
                    {{#items}}
                        <li><code>{{visibility}} {{type}} {{name}}</code></li>
                    {{/items}}
                    </ul>
                </section>
                {{/fields}}

                {{#methods}}
                <section class="methods">
                    <h3>Methods</h3>
                    <ul>
                    {{#items}}
                        <li><code>{{visibility}} {{returnType}} {{name}}({{params}})</code></li>
                    {{/items}}
                    </ul>
                </section>
                {{/methods}}
            </div>
            """);

        registerTemplate("package-index", """
            <div class="package-index">
                <h2>Package: {{packageName}}</h2>
                {{#description}}<p>{{description}}</p>{{/description}}

                <h3>Classes</h3>
                <ul>
                {{#classes}}
                    <li><a href="{{link}}">{{name}}</a></li>
                {{/classes}}
                </ul>
            </div>
            """);

        log.debug("Loaded {} built-in templates", templates.size());
    }
}
