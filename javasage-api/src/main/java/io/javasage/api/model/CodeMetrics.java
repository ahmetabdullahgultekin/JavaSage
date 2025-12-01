package io.javasage.api.model;

/**
 * Code quality metrics for a project or class.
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

    @Override
    public String toString() {
        return String.format("CodeMetrics[%d types, %d methods, %d LOC]",
                getTotalTypes(), totalMethods, totalLinesOfCode);
    }

    /**
     * Builder for creating CodeMetrics instances.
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

        public Builder totalClasses(int totalClasses) {
            this.totalClasses = totalClasses;
            return this;
        }

        public Builder totalInterfaces(int totalInterfaces) {
            this.totalInterfaces = totalInterfaces;
            return this;
        }

        public Builder totalEnums(int totalEnums) {
            this.totalEnums = totalEnums;
            return this;
        }

        public Builder totalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
            return this;
        }

        public Builder totalMethods(int totalMethods) {
            this.totalMethods = totalMethods;
            return this;
        }

        public Builder totalFields(int totalFields) {
            this.totalFields = totalFields;
            return this;
        }

        public Builder totalLinesOfCode(int totalLinesOfCode) {
            this.totalLinesOfCode = totalLinesOfCode;
            return this;
        }

        public Builder totalCommentLines(int totalCommentLines) {
            this.totalCommentLines = totalCommentLines;
            return this;
        }

        public Builder averageMethodsPerClass(double averageMethodsPerClass) {
            this.averageMethodsPerClass = averageMethodsPerClass;
            return this;
        }

        public Builder averageFieldsPerClass(double averageFieldsPerClass) {
            this.averageFieldsPerClass = averageFieldsPerClass;
            return this;
        }

        public Builder commentRatio(double commentRatio) {
            this.commentRatio = commentRatio;
            return this;
        }

        public CodeMetrics build() {
            return new CodeMetrics(this);
        }
    }
}
