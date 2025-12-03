package io.javasage.api.plugin;

import java.util.List;
import java.util.Objects;

/**
 * Metadata describing a JavaSage plugin.
 *
 * <p>This record contains identification and version information
 * about a plugin, used for display and dependency resolution.
 *
 * @since 1.0.0
 */
public final class PluginMetadata {

    private final String id;
    private final String name;
    private final String version;
    private final String description;
    private final String author;
    private final String url;
    private final List<String> dependencies;
    private final PluginType type;

    private PluginMetadata(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id must not be null");
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.version = builder.version != null ? builder.version : "1.0.0";
        this.description = builder.description;
        this.author = builder.author;
        this.url = builder.url;
        this.dependencies = builder.dependencies != null ? List.copyOf(builder.dependencies) : List.of();
        this.type = builder.type != null ? builder.type : PluginType.GENERAL;
    }

    /**
     * Creates a new builder for PluginMetadata.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a simple plugin metadata with just id and name.
     *
     * @param id   the plugin id
     * @param name the plugin name
     * @return a new PluginMetadata
     */
    public static PluginMetadata of(String id, String name) {
        return builder().id(id).name(name).build();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getDescription() {
        return description;
    }

    public String getAuthor() {
        return author;
    }

    public String getUrl() {
        return url;
    }

    public List<String> getDependencies() {
        return dependencies;
    }

    public PluginType getType() {
        return type;
    }

    /**
     * Returns the full identifier including version.
     *
     * @return formatted identifier (e.g., "my-plugin:1.0.0")
     */
    public String getFullId() {
        return id + ":" + version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PluginMetadata that = (PluginMetadata) o;
        return Objects.equals(id, that.id) && Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, version);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) v%s", name, id, version);
    }

    /**
     * Types of plugins supported by JavaSage.
     */
    public enum PluginType {
        /** General purpose plugin */
        GENERAL,
        /** Provides code analysis functionality */
        ANALYZER,
        /** Provides diagram generation */
        DIAGRAM_GENERATOR,
        /** Provides documentation generation */
        DOC_GENERATOR,
        /** Provides AI/LLM integration */
        AI_PROVIDER,
        /** Provides output formatting */
        FORMATTER
    }

    /**
     * Builder for creating PluginMetadata instances.
     */
    public static final class Builder {
        private String id;
        private String name;
        private String version;
        private String description;
        private String author;
        private String url;
        private List<String> dependencies;
        private PluginType type;

        private Builder() {
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder version(String version) {
            this.version = version;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder dependencies(List<String> dependencies) {
            this.dependencies = dependencies;
            return this;
        }

        public Builder type(PluginType type) {
            this.type = type;
            return this;
        }

        public PluginMetadata build() {
            return new PluginMetadata(this);
        }
    }
}
