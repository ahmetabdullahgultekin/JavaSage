package io.javasage.api.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Information about a Java project.
 *
 * <p>This is the root model object representing an analyzed Java project,
 * containing all packages and classes. Use {@link #builder()} to create
 * new instances or {@link #toBuilder()} to create modified copies.
 *
 * <p>Equality is based on name and base path.
 *
 * @since 1.0.0
 */
public final class ProjectInfo {

    private final String name;
    private final Path basePath;
    private final List<PackageInfo> packages;
    private final String description;

    // Cached values for frequently accessed computed properties
    private final List<ClassInfo> allClasses;
    private final int totalPackageCount;

    private ProjectInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.basePath = Objects.requireNonNull(builder.basePath, "basePath must not be null");
        this.packages = builder.packages != null ? List.copyOf(builder.packages) : List.of();
        this.description = builder.description;

        // Pre-compute and cache frequently accessed values
        List<ClassInfo> classes = new ArrayList<>();
        collectClasses(this.packages, classes);
        this.allClasses = List.copyOf(classes);
        this.totalPackageCount = countPackages(this.packages);
    }

    /**
     * Creates a new builder for ProjectInfo.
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
                .basePath(this.basePath)
                .packages(this.packages.isEmpty() ? null : new ArrayList<>(this.packages))
                .description(this.description);
    }

    /**
     * Returns the project name.
     *
     * @return the project name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the base path of the project.
     *
     * @return the base path, never null
     */
    public Path getBasePath() {
        return basePath;
    }

    /**
     * Returns the top-level packages in the project.
     *
     * @return immutable list of packages, never null
     */
    public List<PackageInfo> getPackages() {
        return packages;
    }

    /**
     * Returns the project description.
     *
     * @return the description, or null if not set
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns all classes from all packages (flattened).
     * This list is pre-computed and cached for efficiency.
     *
     * @return immutable list of all classes in the project
     */
    public List<ClassInfo> getAllClasses() {
        return allClasses;
    }

    private void collectClasses(List<PackageInfo> pkgs, List<ClassInfo> result) {
        for (PackageInfo pkg : pkgs) {
            result.addAll(pkg.getClasses());
            collectClasses(pkg.getSubPackages(), result);
        }
    }

    /**
     * Returns the total number of classes in the project.
     *
     * @return total class count
     */
    public int getTotalClassCount() {
        return allClasses.size();
    }

    /**
     * Returns the total number of packages (including sub-packages).
     * This value is pre-computed and cached for efficiency.
     *
     * @return total package count
     */
    public int getTotalPackageCount() {
        return totalPackageCount;
    }

    private int countPackages(List<PackageInfo> pkgs) {
        int count = pkgs.size();
        for (PackageInfo pkg : pkgs) {
            count += countPackages(pkg.getSubPackages());
        }
        return count;
    }

    /**
     * Equality based on name and base path.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectInfo that = (ProjectInfo) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(basePath, that.basePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, basePath);
    }

    @Override
    public String toString() {
        return String.format("Project[%s, %d packages, %d classes]",
                name, totalPackageCount, allClasses.size());
    }

    /**
     * Builder for creating ProjectInfo instances.
     *
     * <p>Required fields: {@code name} and {@code basePath}.
     */
    public static final class Builder {
        private String name;
        private Path basePath;
        private List<PackageInfo> packages;
        private String description;

        private Builder() {
        }

        /**
         * Sets the project name (required).
         *
         * @param name the project name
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
         * Sets the base path (required).
         *
         * @param basePath the base path
         * @return this builder
         * @throws IllegalArgumentException if basePath is null
         */
        public Builder basePath(Path basePath) {
            if (basePath == null) {
                throw new IllegalArgumentException("basePath must not be null");
            }
            this.basePath = basePath;
            return this;
        }

        /**
         * Sets the packages.
         *
         * @param packages the packages, may be null for empty list
         * @return this builder
         */
        public Builder packages(List<PackageInfo> packages) {
            this.packages = packages;
            return this;
        }

        /**
         * Sets the project description.
         *
         * @param description the description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Builds the ProjectInfo instance.
         *
         * @return the built ProjectInfo
         * @throws NullPointerException if required fields are not set
         */
        public ProjectInfo build() {
            return new ProjectInfo(this);
        }
    }
}
