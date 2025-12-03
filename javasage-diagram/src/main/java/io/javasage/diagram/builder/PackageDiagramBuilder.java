package io.javasage.diagram.builder;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.diagram.common.DiagramBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Builds package diagrams showing package dependencies.
 *
 * <p>Generates PlantUML diagrams showing packages and their
 * inter-dependencies based on class relationships.
 *
 * @since 1.0.0
 */
public class PackageDiagramBuilder implements DiagramBuilder {

    private int minClassCount = 0;
    private boolean showClassCount = true;
    private boolean groupByRoot = true;
    private Set<String> excludePackages = new HashSet<>();

    /**
     * Creates a new PackageDiagramBuilder.
     */
    public PackageDiagramBuilder() {
    }

    /**
     * Sets minimum class count for package inclusion.
     *
     * @param min the minimum class count
     * @return this builder
     */
    public PackageDiagramBuilder minClasses(int min) {
        this.minClassCount = min;
        return this;
    }

    /**
     * Sets whether to show class counts.
     *
     * @param show true to show counts
     * @return this builder
     */
    public PackageDiagramBuilder showClassCount(boolean show) {
        this.showClassCount = show;
        return this;
    }

    /**
     * Sets whether to group by root package.
     *
     * @param group true to group by root
     * @return this builder
     */
    public PackageDiagramBuilder groupByRoot(boolean group) {
        this.groupByRoot = group;
        return this;
    }

    /**
     * Excludes specific packages.
     *
     * @param packages the packages to exclude
     * @return this builder
     */
    public PackageDiagramBuilder exclude(String... packages) {
        this.excludePackages.addAll(Arrays.asList(packages));
        return this;
    }

    @Override
    public String build(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("!theme plain\n");
        sb.append("skinparam packageStyle rectangle\n");
        sb.append("skinparam packageBorderThickness 2\n\n");

        // Get packages with their classes
        Map<String, List<ClassInfo>> packageClasses = result.getClasses().stream()
            .filter(cls -> !isExcluded(cls.getPackageName()))
            .collect(Collectors.groupingBy(ClassInfo::getPackageName));

        // Filter by minimum class count
        packageClasses = packageClasses.entrySet().stream()
            .filter(e -> e.getValue().size() >= minClassCount)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        Set<String> packageNames = packageClasses.keySet();

        // Calculate dependencies between packages
        Map<String, Set<String>> dependencies = calculateDependencies(result.getClasses(), packageNames);

        // Generate package structure
        if (groupByRoot) {
            generateGroupedPackages(sb, packageClasses);
        } else {
            generateFlatPackages(sb, packageClasses);
        }

        // Generate dependency arrows
        sb.append("\n' Dependencies\n");
        for (Map.Entry<String, Set<String>> entry : dependencies.entrySet()) {
            String from = entry.getKey();
            for (String to : entry.getValue()) {
                if (!from.equals(to) && packageNames.contains(to)) {
                    sb.append("\"").append(from).append("\" --> \"").append(to).append("\"\n");
                }
            }
        }

        sb.append("@enduml\n");
        return sb.toString();
    }

    private void generateFlatPackages(StringBuilder sb, Map<String, List<ClassInfo>> packageClasses) {
        for (Map.Entry<String, List<ClassInfo>> entry : packageClasses.entrySet()) {
            String pkg = entry.getKey();
            int classCount = entry.getValue().size();

            sb.append("package \"").append(pkg).append("\"");
            if (showClassCount) {
                sb.append(" <<").append(classCount).append(" classes>>");
            }
            sb.append(" {\n}\n\n");
        }
    }

    private void generateGroupedPackages(StringBuilder sb, Map<String, List<ClassInfo>> packageClasses) {
        // Group packages by their root
        Map<String, List<String>> grouped = new TreeMap<>();
        for (String pkg : packageClasses.keySet()) {
            String root = getRoot(pkg);
            grouped.computeIfAbsent(root, k -> new ArrayList<>()).add(pkg);
        }

        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            String root = entry.getKey();
            List<String> subPackages = entry.getValue();

            if (subPackages.size() == 1 && subPackages.get(0).equals(root)) {
                // Single package, no grouping needed
                int count = packageClasses.get(root).size();
                sb.append("package \"").append(root).append("\"");
                if (showClassCount) {
                    sb.append(" <<").append(count).append(" classes>>");
                }
                sb.append(" {\n}\n\n");
            } else {
                // Group multiple sub-packages
                sb.append("package \"").append(root).append("\" {\n");
                for (String subPkg : subPackages) {
                    if (!subPkg.equals(root)) {
                        String relative = subPkg.substring(root.length() + 1);
                        int count = packageClasses.get(subPkg).size();
                        sb.append("  package \"").append(relative).append("\"");
                        if (showClassCount) {
                            sb.append(" <<").append(count).append(">>");
                        }
                        sb.append(" {\n  }\n");
                    }
                }
                sb.append("}\n\n");
            }
        }
    }

    private Map<String, Set<String>> calculateDependencies(List<ClassInfo> classes, Set<String> packageNames) {
        Map<String, Set<String>> dependencies = new HashMap<>();

        for (ClassInfo cls : classes) {
            String pkg = cls.getPackageName();
            if (!packageNames.contains(pkg)) continue;

            Set<String> deps = dependencies.computeIfAbsent(pkg, k -> new HashSet<>());

            // Check superclass
            if (cls.getSuperClass() != null) {
                String superPkg = extractPackage(cls.getSuperClass());
                if (superPkg != null && packageNames.contains(superPkg)) {
                    deps.add(superPkg);
                }
            }

            // Check interfaces
            for (String iface : cls.getInterfaces()) {
                String ifacePkg = extractPackage(iface);
                if (ifacePkg != null && packageNames.contains(ifacePkg)) {
                    deps.add(ifacePkg);
                }
            }

            // Check field types
            cls.getFields().forEach(field -> {
                String fieldPkg = extractPackage(field.getType());
                if (fieldPkg != null && packageNames.contains(fieldPkg)) {
                    deps.add(fieldPkg);
                }
            });

            // Check method parameters and return types
            cls.getMethods().forEach(method -> {
                String returnPkg = extractPackage(method.getReturnType());
                if (returnPkg != null && packageNames.contains(returnPkg)) {
                    deps.add(returnPkg);
                }
                method.getParameters().forEach(param -> {
                    String paramPkg = extractPackage(param.getType());
                    if (paramPkg != null && packageNames.contains(paramPkg)) {
                        deps.add(paramPkg);
                    }
                });
            });
        }

        return dependencies;
    }

    private String extractPackage(String type) {
        if (type == null) return null;
        // Remove generics
        int generic = type.indexOf('<');
        if (generic > 0) {
            type = type.substring(0, generic);
        }
        // Remove array suffix
        type = type.replace("[]", "");
        // Get package
        int lastDot = type.lastIndexOf('.');
        return lastDot > 0 ? type.substring(0, lastDot) : null;
    }

    private String getRoot(String pkg) {
        String[] parts = pkg.split("\\.");
        if (parts.length <= 2) {
            return pkg;
        }
        return parts[0] + "." + parts[1];
    }

    private boolean isExcluded(String pkg) {
        return excludePackages.stream().anyMatch(pkg::startsWith);
    }

    @Override
    public String getType() {
        return "package";
    }

    @Override
    public String getFileExtension() {
        return "puml";
    }
}
