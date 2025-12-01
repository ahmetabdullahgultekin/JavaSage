package io.javasage.api.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Information about a Java project.
 *
 * <p>This is the root model object representing an analyzed Java project,
 * containing all packages and classes.
 *
 * @since 1.0.0
 */
public final class ProjectInfo {

    private final String name;
    private final Path basePath;
    private final List<PackageInfo> packages;
    private final String description;

    private ProjectInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.basePath = Objects.requireNonNull(builder.basePath, "basePath must not be null");
        this.packages = builder.packages != null ? List.copyOf(builder.packages) : List.of();
        this.description = builder.description;
    }

    /**
     * Creates a new builder for ProjectInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public Path getBasePath() {
        return basePath;
    }

    public List<PackageInfo> getPackages() {
        return packages;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Returns all classes from all packages (flattened).
     *
     * @return all classes in the project
     */
    public List<ClassInfo> getAllClasses() {
        List<ClassInfo> allClasses = new ArrayList<>();
        collectClasses(packages, allClasses);
        return List.copyOf(allClasses);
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
        return packages.stream()
                .mapToInt(PackageInfo::getTotalClassCount)
                .sum();
    }

    /**
     * Returns the total number of packages (including sub-packages).
     *
     * @return total package count
     */
    public int getTotalPackageCount() {
        return countPackages(packages);
    }

    private int countPackages(List<PackageInfo> pkgs) {
        int count = pkgs.size();
        for (PackageInfo pkg : pkgs) {
            count += countPackages(pkg.getSubPackages());
        }
        return count;
    }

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
                name, getTotalPackageCount(), getTotalClassCount());
    }

    /**
     * Builder for creating ProjectInfo instances.
     */
    public static final class Builder {
        private String name;
        private Path basePath;
        private List<PackageInfo> packages;
        private String description;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder basePath(Path basePath) {
            this.basePath = basePath;
            return this;
        }

        public Builder packages(List<PackageInfo> packages) {
            this.packages = packages;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public ProjectInfo build() {
            return new ProjectInfo(this);
        }
    }
}
