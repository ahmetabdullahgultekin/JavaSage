package io.javasage.api.model;

import java.util.List;
import java.util.Objects;

/**
 * Information about a method or constructor parameter.
 *
 * <p>This is an immutable value object representing a parameter
 * in a method or constructor signature.
 *
 * @since 1.0.0
 */
public final class ParameterInfo {

    private final String name;
    private final String type;
    private final List<String> annotations;
    private final boolean varArgs;

    /**
     * Creates a new parameter info.
     *
     * @param name        the parameter name
     * @param type        the parameter type
     * @param annotations annotations on this parameter
     * @param varArgs     true if this is a varargs parameter
     */
    public ParameterInfo(String name, String type, List<String> annotations, boolean varArgs) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.annotations = annotations != null ? List.copyOf(annotations) : List.of();
        this.varArgs = varArgs;
    }

    /**
     * Creates a simple parameter without annotations.
     *
     * @param name the parameter name
     * @param type the parameter type
     */
    public ParameterInfo(String name, String type) {
        this(name, type, List.of(), false);
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public List<String> getAnnotations() {
        return annotations;
    }

    public boolean isVarArgs() {
        return varArgs;
    }

    /**
     * Returns the parameter as it would appear in source code.
     *
     * @return formatted parameter string
     */
    public String toSourceString() {
        StringBuilder sb = new StringBuilder();
        for (String annotation : annotations) {
            sb.append(annotation).append(" ");
        }
        sb.append(type);
        if (varArgs) {
            sb.append("...");
        }
        sb.append(" ").append(name);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParameterInfo that = (ParameterInfo) o;
        return varArgs == that.varArgs &&
                Objects.equals(name, that.name) &&
                Objects.equals(type, that.type) &&
                Objects.equals(annotations, that.annotations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, annotations, varArgs);
    }

    @Override
    public String toString() {
        return toSourceString();
    }
}
