package io.javasage.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Information about a Java package.
 *
 * <p>This is an immutable value object representing a package
 * and its contained classes. Use {@link #builder()} to create
 * new instances or {@link #toBuilder()} to create modified copies.
 *
 * <p>Equality is based on the package name only.
 *
 * @since 1.0.0
 */
public final class PackageInfo {

    private final String name;
    private final List<ClassInfo> classes;
    private final List<PackageInfo> subPackages;
    private final String javadoc;
    private final String generatedSummary;

    private PackageInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.classes = builder.classes != null ? List.copyOf(builder.classes) : List.of();
        this.subPackages = builder.subPackages != null ? List.copyOf(builder.subPackages) : List.of();
        this.javadoc = builder.javadoc;
        this.generatedSummary = builder.generatedSummary;
    }

    /**
     * Creates a new builder for PackageInfo.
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
                .name(this.name)
                .classes(this.classes.isEmpty() ? null : new ArrayList<>(this.classes))
                .subPackages(this.subPackages.isEmpty() ? null : new ArrayList<>(this.subPackages))
                .javadoc(this.javadoc)
                .generatedSummary(this.generatedSummary);
    }

    /**
     * Returns the fully qualified package name.
     *
     * @return the package name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the classes directly contained in this package.
     *
     * @return immutable list of classes, never null
     */
    public List<ClassInfo> getClasses() {
        return classes;
    }

    /**
     * Returns the sub-packages of this package.
     *
     * @return immutable list of sub-packages, never null
     */
    public List<PackageInfo> getSubPackages() {
        return subPackages;
    }

    /**
     * Returns the package-info.java JavaDoc.
     *
     * @return the JavaDoc, or null if not present
     */
    public String getJavadoc() {
        return javadoc;
    }

    /**
     * Returns the AI-generated package summary.
     *
     * @return the generated summary, or null if not generated
     */
    public String getGeneratedSummary() {
        return generatedSummary;
    }

    /**
     * Returns the simple name of this package (last segment).
     *
     * @return the simple name
     */
    public String getSimpleName() {
        int lastDot = name.lastIndexOf('.');
        return lastDot >= 0 ? name.substring(lastDot + 1) : name;
    }

    /**
     * Returns the parent package name.
     *
     * @return the parent package name, or empty string if this is a top-level package
     */
    public String getParentPackageName() {
        int lastDot = name.lastIndexOf('.');
        return lastDot >= 0 ? name.substring(0, lastDot) : "";
    }

    /**
     * Returns the total number of classes in this package and all sub-packages.
     *
     * @return total class count
     */
    public int getTotalClassCount() {
        int count = classes.size();
        for (PackageInfo subPackage : subPackages) {
            count += subPackage.getTotalClassCount();
        }
        return count;
    }

    /**
     * Equality based on package name only.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PackageInfo that = (PackageInfo) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }

    /**
     * Builder for creating PackageInfo instances.
     *
     * <p>Required field: {@code name}.
     */
    public static final class Builder {
        private String name;
        private List<ClassInfo> classes;
        private List<PackageInfo> subPackages;
        private String javadoc;
        private String generatedSummary;

        private Builder() {
        }

        /**
         * Sets the package name (required).
         *
         * @param name the package name
         * @return this builder
         * @throws IllegalArgumentException if name is null or blank
         */
        public Builder name(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("name must not be null or blank");
            }
            this.name = name;
            return this;
        }

        /**
         * Sets the classes in this package.
         *
         * @param classes the classes, may be null for empty list
         * @return this builder
         */
        public Builder classes(List<ClassInfo> classes) {
            this.classes = classes;
            return this;
        }

        /**
         * Sets the sub-packages.
         *
         * @param subPackages the sub-packages, may be null for empty list
         * @return this builder
         */
        public Builder subPackages(List<PackageInfo> subPackages) {
            this.subPackages = subPackages;
            return this;
        }

        /**
         * Sets the JavaDoc from package-info.java.
         *
         * @param javadoc the JavaDoc
         * @return this builder
         */
        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        /**
         * Sets the AI-generated summary.
         *
         * @param generatedSummary the generated summary
         * @return this builder
         */
        public Builder generatedSummary(String generatedSummary) {
            this.generatedSummary = generatedSummary;
            return this;
        }

        /**
         * Builds the PackageInfo instance.
         *
         * @return the built PackageInfo
         * @throws NullPointerException if required fields are not set
         */
        public PackageInfo build() {
            return new PackageInfo(this);
        }
    }
}
