package io.javasage.api.model;

import java.util.Objects;

/**
 * Code quality metrics for a project or class.
 *
 * <p>This is an immutable value object containing computed metrics.
 * Use {@link #builder()} to create new instances or {@link #toBuilder()}
 * to create modified copies.
 *
 * <p>Equality is based on all metric values.
 *
 * @since 1.0.0
 */
public final class CodeMetrics {

    private final int totalClasses;
    private final int totalInterfaces;
    private final int totalEnums;
    private final int totalRecords;
    private final int totalMethods;
    private final int totalFields;
    private final int totalLinesOfCode;
    private final int totalCommentLines;
    private final double averageMethodsPerClass;
    private final double averageFieldsPerClass;
    private final double commentRatio;

    private CodeMetrics(Builder builder) {
        this.totalClasses = builder.totalClasses;
        this.totalInterfaces = builder.totalInterfaces;
        this.totalEnums = builder.totalEnums;
        this.totalRecords = builder.totalRecords;
        this.totalMethods = builder.totalMethods;
        this.totalFields = builder.totalFields;
        this.totalLinesOfCode = builder.totalLinesOfCode;
        this.totalCommentLines = builder.totalCommentLines;
        this.averageMethodsPerClass = builder.averageMethodsPerClass;
        this.averageFieldsPerClass = builder.averageFieldsPerClass;
        this.commentRatio = builder.commentRatio;
    }

    /**
     * Creates a new builder for CodeMetrics.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     * Useful for creating modified copies of immutable instances.
     *
     * @return a new builder with current values
     */
    public Builder toBuilder() {
        return new Builder()
                .totalClasses(this.totalClasses)
                .totalInterfaces(this.totalInterfaces)
                .totalEnums(this.totalEnums)
                .totalRecords(this.totalRecords)
                .totalMethods(this.totalMethods)
                .totalFields(this.totalFields)
                .totalLinesOfCode(this.totalLinesOfCode)
                .totalCommentLines(this.totalCommentLines)
                .averageMethodsPerClass(this.averageMethodsPerClass)
                .averageFieldsPerClass(this.averageFieldsPerClass)
                .commentRatio(this.commentRatio);
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getTotalInterfaces() {
        return totalInterfaces;
    }

    public int getTotalEnums() {
        return totalEnums;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public int getTotalMethods() {
        return totalMethods;
    }

    public int getTotalFields() {
        return totalFields;
    }

    public int getTotalLinesOfCode() {
        return totalLinesOfCode;
    }

    public int getTotalCommentLines() {
        return totalCommentLines;
    }

    public double getAverageMethodsPerClass() {
        return averageMethodsPerClass;
    }

    public double getAverageFieldsPerClass() {
        return averageFieldsPerClass;
    }

    public double getCommentRatio() {
        return commentRatio;
    }

    /**
     * Returns the total number of type declarations (classes + interfaces + enums + records).
     *
     * @return total type count
     */
    public int getTotalTypes() {
        return totalClasses + totalInterfaces + totalEnums + totalRecords;
    }

    /**
     * Equality based on all metric values.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CodeMetrics that = (CodeMetrics) o;
        return totalClasses == that.totalClasses &&
                totalInterfaces == that.totalInterfaces &&
                totalEnums == that.totalEnums &&
                totalRecords == that.totalRecords &&
                totalMethods == that.totalMethods &&
                totalFields == that.totalFields &&
                totalLinesOfCode == that.totalLinesOfCode &&
                totalCommentLines == that.totalCommentLines &&
                Double.compare(that.averageMethodsPerClass, averageMethodsPerClass) == 0 &&
                Double.compare(that.averageFieldsPerClass, averageFieldsPerClass) == 0 &&
                Double.compare(that.commentRatio, commentRatio) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalClasses, totalInterfaces, totalEnums, totalRecords,
                totalMethods, totalFields, totalLinesOfCode, totalCommentLines,
                averageMethodsPerClass, averageFieldsPerClass, commentRatio);
    }

    @Override
    public String toString() {
        return String.format("CodeMetrics[%d types, %d methods, %d LOC, %.1f%% comments]",
                getTotalTypes(), totalMethods, totalLinesOfCode, commentRatio * 100);
    }

    /**
     * Builder for creating CodeMetrics instances.
     *
     * <p>All fields are optional and default to 0.
     */
    public static final class Builder {
        private int totalClasses;
        private int totalInterfaces;
        private int totalEnums;
        private int totalRecords;
        private int totalMethods;
        private int totalFields;
        private int totalLinesOfCode;
        private int totalCommentLines;
        private double averageMethodsPerClass;
        private double averageFieldsPerClass;
        private double commentRatio;

        private Builder() {
        }

        /**
         * Sets the total number of classes.
         *
         * @param totalClasses the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalClasses(int totalClasses) {
            if (totalClasses < 0) {
                throw new IllegalArgumentException("totalClasses must not be negative");
            }
            this.totalClasses = totalClasses;
            return this;
        }

        /**
         * Sets the total number of interfaces.
         *
         * @param totalInterfaces the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalInterfaces(int totalInterfaces) {
            if (totalInterfaces < 0) {
                throw new IllegalArgumentException("totalInterfaces must not be negative");
            }
            this.totalInterfaces = totalInterfaces;
            return this;
        }

        /**
         * Sets the total number of enums.
         *
         * @param totalEnums the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalEnums(int totalEnums) {
            if (totalEnums < 0) {
                throw new IllegalArgumentException("totalEnums must not be negative");
            }
            this.totalEnums = totalEnums;
            return this;
        }

        /**
         * Sets the total number of records.
         *
         * @param totalRecords the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalRecords(int totalRecords) {
            if (totalRecords < 0) {
                throw new IllegalArgumentException("totalRecords must not be negative");
            }
            this.totalRecords = totalRecords;
            return this;
        }

        /**
         * Sets the total number of methods.
         *
         * @param totalMethods the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalMethods(int totalMethods) {
            if (totalMethods < 0) {
                throw new IllegalArgumentException("totalMethods must not be negative");
            }
            this.totalMethods = totalMethods;
            return this;
        }

        /**
         * Sets the total number of fields.
         *
         * @param totalFields the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalFields(int totalFields) {
            if (totalFields < 0) {
                throw new IllegalArgumentException("totalFields must not be negative");
            }
            this.totalFields = totalFields;
            return this;
        }

        /**
         * Sets the total lines of code.
         *
         * @param totalLinesOfCode the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalLinesOfCode(int totalLinesOfCode) {
            if (totalLinesOfCode < 0) {
                throw new IllegalArgumentException("totalLinesOfCode must not be negative");
            }
            this.totalLinesOfCode = totalLinesOfCode;
            return this;
        }

        /**
         * Sets the total comment lines.
         *
         * @param totalCommentLines the count
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder totalCommentLines(int totalCommentLines) {
            if (totalCommentLines < 0) {
                throw new IllegalArgumentException("totalCommentLines must not be negative");
            }
            this.totalCommentLines = totalCommentLines;
            return this;
        }

        /**
         * Sets the average methods per class.
         *
         * @param averageMethodsPerClass the average
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder averageMethodsPerClass(double averageMethodsPerClass) {
            if (averageMethodsPerClass < 0) {
                throw new IllegalArgumentException("averageMethodsPerClass must not be negative");
            }
            this.averageMethodsPerClass = averageMethodsPerClass;
            return this;
        }

        /**
         * Sets the average fields per class.
         *
         * @param averageFieldsPerClass the average
         * @return this builder
         * @throws IllegalArgumentException if negative
         */
        public Builder averageFieldsPerClass(double averageFieldsPerClass) {
            if (averageFieldsPerClass < 0) {
                throw new IllegalArgumentException("averageFieldsPerClass must not be negative");
            }
            this.averageFieldsPerClass = averageFieldsPerClass;
            return this;
        }

        /**
         * Sets the comment ratio (comments / total lines).
         *
         * @param commentRatio the ratio (0.0 to 1.0)
         * @return this builder
         * @throws IllegalArgumentException if not between 0 and 1
         */
        public Builder commentRatio(double commentRatio) {
            if (commentRatio < 0 || commentRatio > 1) {
                throw new IllegalArgumentException("commentRatio must be between 0 and 1");
            }
            this.commentRatio = commentRatio;
            return this;
        }

        /**
         * Builds the CodeMetrics instance.
         *
         * @return the built CodeMetrics
         */
        public CodeMetrics build() {
            return new CodeMetrics(this);
        }
    }
}
