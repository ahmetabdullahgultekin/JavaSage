package io.javasage.api.model;

import java.util.List;
import java.util.Objects;

/**
 * Information about a Java package.
 *
 * <p>This is an immutable value object representing a package
 * and its contained classes.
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

    public String getName() {
        return name;
    }

    public List<ClassInfo> getClasses() {
        return classes;
    }

    public List<PackageInfo> getSubPackages() {
        return subPackages;
    }

    public String getJavadoc() {
        return javadoc;
    }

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
     */
    public static final class Builder {
        private String name;
        private List<ClassInfo> classes;
        private List<PackageInfo> subPackages;
        private String javadoc;
        private String generatedSummary;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder classes(List<ClassInfo> classes) {
            this.classes = classes;
            return this;
        }

        public Builder subPackages(List<PackageInfo> subPackages) {
            this.subPackages = subPackages;
            return this;
        }

        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        public Builder generatedSummary(String generatedSummary) {
            this.generatedSummary = generatedSummary;
            return this;
        }

        public PackageInfo build() {
            return new PackageInfo(this);
        }
    }
}
