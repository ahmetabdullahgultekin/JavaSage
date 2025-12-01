package io.javasage.ai.prompt;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.FieldInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builder for constructing prompts for code documentation.
 *
 * <p>Provides fluent API for building prompts with code context.
 *
 * @since 1.0.0
 */
public class PromptBuilder {

    private final StringBuilder systemPrompt;
    private final StringBuilder userPrompt;
    private final Map<String, String> variables;
    private String codeContext;
    private String outputFormat;

    /**
     * Creates a new prompt builder.
     */
    public PromptBuilder() {
        this.systemPrompt = new StringBuilder();
        this.userPrompt = new StringBuilder();
        this.variables = new HashMap<>();
        this.outputFormat = "javadoc";
    }

    /**
     * Sets the system prompt.
     *
     * @param prompt the system prompt
     * @return this builder
     */
    public PromptBuilder system(String prompt) {
        this.systemPrompt.append(prompt);
        return this;
    }

    /**
     * Adds to the user prompt.
     *
     * @param prompt the user prompt part
     * @return this builder
     */
    public PromptBuilder user(String prompt) {
        this.userPrompt.append(prompt);
        return this;
    }

    /**
     * Sets the code context.
     *
     * @param code the code to document
     * @return this builder
     */
    public PromptBuilder withCode(String code) {
        this.codeContext = code;
        return this;
    }

    /**
     * Sets the code context from a class.
     *
     * @param classInfo the class information
     * @return this builder
     */
    public PromptBuilder withClass(ClassInfo classInfo) {
        this.variables.put("className", classInfo.getName());
        this.variables.put("packageName", classInfo.getPackageName());
        this.variables.put("classType", classInfo.isInterface() ? "interface" :
                                         classInfo.isEnum() ? "enum" : "class");

        StringBuilder code = new StringBuilder();
        code.append("package ").append(classInfo.getPackageName()).append(";\n\n");

        if (classInfo.isInterface()) {
            code.append("public interface ").append(classInfo.getName());
        } else if (classInfo.isEnum()) {
            code.append("public enum ").append(classInfo.getName());
        } else {
            code.append("public class ").append(classInfo.getName());
        }

        if (classInfo.getSuperClass() != null && !classInfo.getSuperClass().equals("Object")) {
            code.append(" extends ").append(classInfo.getSuperClass());
        }

        if (!classInfo.getInterfaces().isEmpty()) {
            code.append(" implements ").append(String.join(", ", classInfo.getInterfaces()));
        }

        code.append(" {\n");

        // Add fields
        for (FieldInfo field : classInfo.getFields()) {
            code.append("    ").append(field.getVisibility())
                .append(" ").append(field.getType())
                .append(" ").append(field.getName()).append(";\n");
        }

        // Add method signatures
        for (MethodInfo method : classInfo.getMethods()) {
            code.append("\n    ").append(method.getVisibility())
                .append(" ").append(method.getReturnType())
                .append(" ").append(method.getName()).append("(");
            code.append(method.getParameters().stream()
                .map(p -> p.getType() + " " + p.getName())
                .collect(Collectors.joining(", ")));
            code.append(");\n");
        }

        code.append("}\n");
        this.codeContext = code.toString();

        return this;
    }

    /**
     * Sets the code context from a method.
     *
     * @param methodInfo the method information
     * @return this builder
     */
    public PromptBuilder withMethod(MethodInfo methodInfo) {
        this.variables.put("methodName", methodInfo.getName());
        this.variables.put("returnType", methodInfo.getReturnType());

        StringBuilder code = new StringBuilder();
        code.append(methodInfo.getVisibility()).append(" ")
            .append(methodInfo.getReturnType()).append(" ")
            .append(methodInfo.getName()).append("(");
        code.append(methodInfo.getParameters().stream()
            .map(p -> p.getType() + " " + p.getName())
            .collect(Collectors.joining(", ")));
        code.append(") {\n    // method body\n}");

        this.codeContext = code.toString();
        return this;
    }

    /**
     * Sets a variable for template substitution.
     *
     * @param name  the variable name
     * @param value the variable value
     * @return this builder
     */
    public PromptBuilder withVariable(String name, String value) {
        this.variables.put(name, value);
        return this;
    }

    /**
     * Sets the output format.
     *
     * @param format the output format (javadoc, markdown, etc.)
     * @return this builder
     */
    public PromptBuilder outputFormat(String format) {
        this.outputFormat = format;
        return this;
    }

    /**
     * Builds the complete prompt.
     *
     * @return the complete prompt string
     */
    public String build() {
        StringBuilder prompt = new StringBuilder();

        if (systemPrompt.length() > 0) {
            prompt.append(systemPrompt).append("\n\n");
        }

        if (userPrompt.length() > 0) {
            prompt.append(userPrompt).append("\n\n");
        }

        if (codeContext != null) {
            prompt.append("Code:\n```java\n").append(codeContext).append("\n```\n\n");
        }

        if (outputFormat != null) {
            prompt.append("Output format: ").append(outputFormat).append("\n");
        }

        return prompt.toString();
    }

    /**
     * Builds the prompt using a template.
     *
     * @param template the template to use
     * @return the rendered prompt
     */
    public String build(PromptTemplate template) {
        if (codeContext != null) {
            variables.put("code", codeContext);
        }
        if (outputFormat != null) {
            variables.put("format", outputFormat);
        }
        return template.render(variables);
    }

    /**
     * Creates a prompt for class documentation.
     *
     * @param classInfo the class to document
     * @return the prompt string
     */
    public static String forClassDoc(ClassInfo classInfo) {
        return new PromptBuilder()
            .system("You are a Java documentation expert. Generate clear, concise Javadoc comments.")
            .user("Generate a Javadoc comment for the following " +
                  (classInfo.isInterface() ? "interface" : classInfo.isEnum() ? "enum" : "class") + ".")
            .withClass(classInfo)
            .outputFormat("javadoc")
            .build();
    }

    /**
     * Creates a prompt for method documentation.
     *
     * @param methodInfo the method to document
     * @return the prompt string
     */
    public static String forMethodDoc(MethodInfo methodInfo) {
        return new PromptBuilder()
            .system("You are a Java documentation expert. Generate clear, concise Javadoc comments.")
            .user("Generate a Javadoc comment for the following method. Include @param, @return, and @throws as appropriate.")
            .withMethod(methodInfo)
            .outputFormat("javadoc")
            .build();
    }
}
