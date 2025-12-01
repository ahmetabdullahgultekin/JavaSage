package io.javasage.doc.viewmodel;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ProjectInfo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * View model for project-level documentation.
 *
 * <p>Provides a presentation-friendly view of project data for templates.
 *
 * @since 1.0.0
 */
public class ProjectViewModel {

    private final AnalysisResult result;
    private final List<PackageViewModel> packages;

    /**
     * Creates a ProjectViewModel from analysis result.
     *
     * @param result the analysis result
     */
    public ProjectViewModel(AnalysisResult result) {
        this.result = result;
        this.packages = buildPackageViewModels();
    }

    /**
     * Gets the project name.
     *
     * @return the project name
     */
    public String getName() {
        return result.getProject().getName();
    }

    /**
     * Gets the project version.
     *
     * @return the version, or "1.0.0" if not specified
     */
    public String getVersion() {
        String version = result.getProject().getVersion();
        return version != null ? version : "1.0.0";
    }

    /**
     * Gets the project description.
     *
     * @return the description
     */
    public String getDescription() {
        return result.getProject().getDescription();
    }

    /**
     * Gets the total class count.
     *
     * @return the class count
     */
    public int getClassCount() {
        return result.getProject().getTotalClassCount();
    }

    /**
     * Gets the total package count.
     *
     * @return the package count
     */
    public int getPackageCount() {
        return result.getProject().getTotalPackageCount();
    }

    /**
     * Gets the total method count.
     *
     * @return the method count
     */
    public int getMethodCount() {
        return result.getClasses().stream()
            .mapToInt(c -> c.getMethods().size())
            .sum();
    }

    /**
     * Gets the total field count.
     *
     * @return the field count
     */
    public int getFieldCount() {
        return result.getClasses().stream()
            .mapToInt(c -> c.getFields().size())
            .sum();
    }

    /**
     * Gets the interface count.
     *
     * @return the interface count
     */
    public int getInterfaceCount() {
        return (int) result.getClasses().stream()
            .filter(c -> c.isInterface())
            .count();
    }

    /**
     * Gets the enum count.
     *
     * @return the enum count
     */
    public int getEnumCount() {
        return (int) result.getClasses().stream()
            .filter(c -> c.isEnum())
            .count();
    }

    /**
     * Gets all packages as view models.
     *
     * @return the package view models
     */
    public List<PackageViewModel> getPackages() {
        return packages;
    }

    /**
     * Gets all classes as view models.
     *
     * @return the class view models
     */
    public List<ClassViewModel> getAllClasses() {
        return packages.stream()
            .flatMap(p -> p.getClasses().stream())
            .collect(Collectors.toList());
    }

    /**
     * Gets the generation timestamp.
     *
     * @return formatted timestamp
     */
    public String getGeneratedAt() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Gets project statistics as a map.
     *
     * @return the statistics map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("packages", getPackageCount());
        stats.put("classes", getClassCount());
        stats.put("interfaces", getInterfaceCount());
        stats.put("enums", getEnumCount());
        stats.put("methods", getMethodCount());
        stats.put("fields", getFieldCount());
        return stats;
    }

    /**
     * Converts to a map for template rendering.
     *
     * @return the map representation
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", getName());
        map.put("version", getVersion());
        map.put("description", getDescription());
        map.put("classCount", getClassCount());
        map.put("packageCount", getPackageCount());
        map.put("methodCount", getMethodCount());
        map.put("fieldCount", getFieldCount());
        map.put("interfaceCount", getInterfaceCount());
        map.put("enumCount", getEnumCount());
        map.put("generatedAt", getGeneratedAt());
        map.put("statistics", getStatistics());
        map.put("packages", packages.stream()
            .map(PackageViewModel::toMap)
            .collect(Collectors.toList()));
        return map;
    }

    private List<PackageViewModel> buildPackageViewModels() {
        Map<String, List<ClassViewModel>> byPackage = result.getClasses().stream()
            .map(ClassViewModel::new)
            .collect(Collectors.groupingBy(ClassViewModel::getPackageName));

        return byPackage.entrySet().stream()
            .map(e -> new PackageViewModel(e.getKey(), e.getValue()))
            .sorted(Comparator.comparing(PackageViewModel::getName))
            .collect(Collectors.toList());
    }
}
