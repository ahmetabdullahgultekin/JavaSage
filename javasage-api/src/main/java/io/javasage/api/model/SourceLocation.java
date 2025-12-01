package io.javasage.api.model;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Represents a location in source code.
 *
 * <p>This immutable value object tracks where a code element originates,
 * including file path, line number, and column number.
 *
 * @since 1.0.0
 */
public final class SourceLocation {

    private final Path filePath;
    private final int startLine;
    private final int startColumn;
    private final int endLine;
    private final int endColumn;

    private SourceLocation(Builder builder) {
        this.filePath = builder.filePath;
        this.startLine = builder.startLine;
        this.startColumn = builder.startColumn;
        this.endLine = builder.endLine;
        this.endColumn = builder.endColumn;
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a source location for a single line.
     *
     * @param filePath the file path
     * @param line     the line number (1-based)
     * @return the source location
     */
    public static SourceLocation of(Path filePath, int line) {
        return builder()
                .filePath(filePath)
                .startLine(line)
                .endLine(line)
                .build();
    }

    /**
     * Creates a source location with line and column.
     *
     * @param filePath the file path
     * @param line     the line number (1-based)
     * @param column   the column number (1-based)
     * @return the source location
     */
    public static SourceLocation of(Path filePath, int line, int column) {
        return builder()
                .filePath(filePath)
                .startLine(line)
                .startColumn(column)
                .endLine(line)
                .endColumn(column)
                .build();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     *
     * @return a new builder
     */
    public Builder toBuilder() {
        return new Builder()
                .filePath(this.filePath)
                .startLine(this.startLine)
                .startColumn(this.startColumn)
                .endLine(this.endLine)
                .endColumn(this.endColumn);
    }

    /**
     * Returns the file path.
     *
     * @return the file path, may be null if unknown
     */
    public Path getFilePath() {
        return filePath;
    }

    /**
     * Returns the starting line number (1-based).
     *
     * @return the start line, or -1 if unknown
     */
    public int getStartLine() {
        return startLine;
    }

    /**
     * Returns the starting column number (1-based).
     *
     * @return the start column, or -1 if unknown
     */
    public int getStartColumn() {
        return startColumn;
    }

    /**
     * Returns the ending line number (1-based).
     *
     * @return the end line, or -1 if unknown
     */
    public int getEndLine() {
        return endLine;
    }

    /**
     * Returns the ending column number (1-based).
     *
     * @return the end column, or -1 if unknown
     */
    public int getEndColumn() {
        return endColumn;
    }

    /**
     * Checks if this location spans multiple lines.
     *
     * @return true if the location spans multiple lines
     */
    public boolean isMultiLine() {
        return startLine >= 0 && endLine >= 0 && startLine != endLine;
    }

    /**
     * Checks if this location has valid line information.
     *
     * @return true if line information is available
     */
    public boolean hasLineInfo() {
        return startLine >= 0;
    }

    /**
     * Checks if this location has valid column information.
     *
     * @return true if column information is available
     */
    public boolean hasColumnInfo() {
        return startColumn >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SourceLocation that = (SourceLocation) o;
        return startLine == that.startLine &&
                startColumn == that.startColumn &&
                endLine == that.endLine &&
                endColumn == that.endColumn &&
                Objects.equals(filePath, that.filePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filePath, startLine, startColumn, endLine, endColumn);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (filePath != null) {
            sb.append(filePath);
        }
        if (startLine >= 0) {
            sb.append(":").append(startLine);
            if (startColumn >= 0) {
                sb.append(":").append(startColumn);
            }
            if (endLine >= 0 && endLine != startLine) {
                sb.append("-").append(endLine);
                if (endColumn >= 0) {
                    sb.append(":").append(endColumn);
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "<unknown>";
    }

    /**
     * Builder for creating SourceLocation instances.
     *
     * <p>All fields are optional with defaults of null for filePath
     * and -1 for line/column numbers (indicating unknown).
     */
    public static final class Builder {
        private Path filePath;
        private int startLine = -1;
        private int startColumn = -1;
        private int endLine = -1;
        private int endColumn = -1;

        private Builder() {
        }

        /**
         * Sets the file path.
         *
         * @param filePath the source file path, may be null
         * @return this builder
         */
        public Builder filePath(Path filePath) {
            this.filePath = filePath;
            return this;
        }

        /**
         * Sets the starting line number.
         *
         * @param startLine the line number (1-based), or -1 if unknown
         * @return this builder
         * @throws IllegalArgumentException if startLine is less than -1
         */
        public Builder startLine(int startLine) {
            if (startLine < -1) {
                throw new IllegalArgumentException("startLine must be >= -1");
            }
            this.startLine = startLine;
            return this;
        }

        /**
         * Sets the starting column number.
         *
         * @param startColumn the column number (1-based), or -1 if unknown
         * @return this builder
         * @throws IllegalArgumentException if startColumn is less than -1
         */
        public Builder startColumn(int startColumn) {
            if (startColumn < -1) {
                throw new IllegalArgumentException("startColumn must be >= -1");
            }
            this.startColumn = startColumn;
            return this;
        }

        /**
         * Sets the ending line number.
         *
         * @param endLine the line number (1-based), or -1 if unknown
         * @return this builder
         * @throws IllegalArgumentException if endLine is less than -1
         */
        public Builder endLine(int endLine) {
            if (endLine < -1) {
                throw new IllegalArgumentException("endLine must be >= -1");
            }
            this.endLine = endLine;
            return this;
        }

        /**
         * Sets the ending column number.
         *
         * @param endColumn the column number (1-based), or -1 if unknown
         * @return this builder
         * @throws IllegalArgumentException if endColumn is less than -1
         */
        public Builder endColumn(int endColumn) {
            if (endColumn < -1) {
                throw new IllegalArgumentException("endColumn must be >= -1");
            }
            this.endColumn = endColumn;
            return this;
        }

        /**
         * Builds the SourceLocation instance.
         *
         * @return the built SourceLocation
         */
        public SourceLocation build() {
            return new SourceLocation(this);
        }
    }
}
