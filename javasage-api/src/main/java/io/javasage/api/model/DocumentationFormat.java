package io.javasage.api.model;

import java.util.Optional;

/**
 * Supported documentation output formats.
 *
 * @since 1.0.0
 */
public enum DocumentationFormat {

    /**
     * Markdown format (.md files).
     */
    MARKDOWN("markdown", ".md", "text/markdown"),

    /**
     * HTML format (.html files).
     */
    HTML("html", ".html", "text/html"),

    /**
     * Plain text format (.txt files).
     */
    TEXT("text", ".txt", "text/plain"),

    /**
     * AsciiDoc format (.adoc files).
     */
    ASCIIDOC("asciidoc", ".adoc", "text/asciidoc"),

    /**
     * reStructuredText format (.rst files).
     */
    RST("rst", ".rst", "text/x-rst");

    private final String name;
    private final String extension;
    private final String mimeType;

    DocumentationFormat(String name, String extension, String mimeType) {
        this.name = name;
        this.extension = extension;
        this.mimeType = mimeType;
    }

    /**
     * Finds a format by name (case-insensitive).
     *
     * @param name the format name
     * @return the matching format
     * @throws IllegalArgumentException if no matching format found
     */
    public static DocumentationFormat fromName(String name) {
        return findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Unknown documentation format: " + name));
    }

    /**
     * Finds a format by name, returning an Optional.
     *
     * @param name the format name
     * @return an Optional containing the format, or empty if not found
     */
    public static Optional<DocumentationFormat> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        for (DocumentationFormat format : values()) {
            if (format.name.equalsIgnoreCase(name)) {
                return Optional.of(format);
            }
        }
        return Optional.empty();
    }

    /**
     * Finds a format by file extension.
     *
     * @param extension the file extension (with or without dot)
     * @return an Optional containing the format, or empty if not found
     */
    public static Optional<DocumentationFormat> findByExtension(String extension) {
        if (extension == null) {
            return Optional.empty();
        }
        String ext = extension.startsWith(".") ? extension : "." + extension;
        for (DocumentationFormat format : values()) {
            if (format.extension.equalsIgnoreCase(ext)) {
                return Optional.of(format);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the format name.
     *
     * @return the name (e.g., "markdown")
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the file extension including the dot.
     *
     * @return the extension (e.g., ".md")
     */
    public String getExtension() {
        return extension;
    }

    /**
     * Returns the MIME type.
     *
     * @return the MIME type (e.g., "text/markdown")
     */
    public String getMimeType() {
        return mimeType;
    }

    @Override
    public String toString() {
        return name;
    }
}
