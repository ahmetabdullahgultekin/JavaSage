package io.javasage.core.analyzer;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.model.ProjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Analyzes dependencies between classes and packages.
 *
 * <p>This analyzer extracts dependency information including
 * class dependencies, package dependencies, and circular dependency detection.
 *
 * @since 1.0.0
 */
public class DependencyAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(DependencyAnalyzer.class);

    /**
     * Analyzes dependencies in a project.
     *
     * @param project the project to analyze
     * @return dependency analysis results
     */
    public DependencyAnalysis analyze(ProjectInfo project) {
        log.info("Analyzing dependencies of project: {}", project.getName());

        List<ClassInfo> allClasses = project.getAllClasses();
        Set<String> projectClassNames = allClasses.stream()
                .map(ClassInfo::getQualifiedName)
                .collect(Collectors.toSet());

        Map<String, Set<String>> classDeps = buildClassDependencies(allClasses, projectClassNames);
        Map<String, Set<String>> packageDeps = buildPackageDependencies(project.getPackages());
        List<List<String>> cycles = detectCycles(classDeps);

        return new DependencyAnalysis(classDeps, packageDeps, cycles);
    }

    /**
     * Builds class-level dependency map.
     *
     * @param classes           all classes to analyze
     * @param projectClassNames set of all project class names
     * @return map of class name to its dependencies
     */
    public Map<String, Set<String>> buildClassDependencies(List<ClassInfo> classes,
                                                           Set<String> projectClassNames) {
        Map<String, Set<String>> dependencies = new LinkedHashMap<>();

        for (ClassInfo cls : classes) {
            Set<String> deps = new HashSet<>();

            // Superclass dependency
            if (cls.getSuperClass() != null) {
                addIfProjectClass(deps, cls.getSuperClass(), projectClassNames);
            }

            // Interface dependencies
            for (String iface : cls.getInterfaces()) {
                addIfProjectClass(deps, iface, projectClassNames);
            }

            // Field type dependencies
            for (FieldInfo field : cls.getFields()) {
                extractTypeReferences(field.getType(), projectClassNames, deps);
            }

            // Method dependencies
            for (MethodInfo method : cls.getMethods()) {
                if (method.getReturnType() != null) {
                    extractTypeReferences(method.getReturnType(), projectClassNames, deps);
                }
                for (ParameterInfo param : method.getParameters()) {
                    extractTypeReferences(param.getType(), projectClassNames, deps);
                }
                for (String exception : method.getThrownExceptions()) {
                    addIfProjectClass(deps, exception, projectClassNames);
                }
            }

            // Constructor dependencies
            for (MethodInfo constructor : cls.getConstructors()) {
                for (ParameterInfo param : constructor.getParameters()) {
                    extractTypeReferences(param.getType(), projectClassNames, deps);
                }
            }

            // Remove self-dependency
            deps.remove(cls.getQualifiedName());
            deps.remove(cls.getName());

            dependencies.put(cls.getQualifiedName(), deps);
        }

        return dependencies;
    }

    /**
     * Builds package-level dependency map.
     *
     * @param packages all packages to analyze
     * @return map of package name to its dependencies
     */
    public Map<String, Set<String>> buildPackageDependencies(List<PackageInfo> packages) {
        Map<String, Set<String>> dependencies = new LinkedHashMap<>();

        Map<String, String> classToPackage = new HashMap<>();
        for (PackageInfo pkg : packages) {
            for (ClassInfo cls : pkg.getClasses()) {
                classToPackage.put(cls.getName(), pkg.getName());
                classToPackage.put(cls.getQualifiedName(), pkg.getName());
            }
        }

        for (PackageInfo pkg : packages) {
            Set<String> deps = new HashSet<>();

            for (ClassInfo cls : pkg.getClasses()) {
                // Check superclass
                if (cls.getSuperClass() != null) {
                    String depPkg = classToPackage.get(getSimpleName(cls.getSuperClass()));
                    if (depPkg != null && !depPkg.equals(pkg.getName())) {
                        deps.add(depPkg);
                    }
                }

                // Check interfaces
                for (String iface : cls.getInterfaces()) {
                    String depPkg = classToPackage.get(getSimpleName(iface));
                    if (depPkg != null && !depPkg.equals(pkg.getName())) {
                        deps.add(depPkg);
                    }
                }
            }

            dependencies.put(pkg.getName(), deps);
        }

        return dependencies;
    }

    /**
     * Detects circular dependencies in the class dependency graph.
     *
     * @param dependencies class dependency map
     * @return list of cycles (each cycle is a list of class names)
     */
    public List<List<String>> detectCycles(Map<String, Set<String>> dependencies) {
        List<List<String>> cycles = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> recursionStack = new HashSet<>();

        for (String className : dependencies.keySet()) {
            List<String> path = new ArrayList<>();
            if (detectCyclesDFS(className, dependencies, visited, recursionStack, path, cycles)) {
                // Cycle found and added
            }
        }

        return cycles;
    }

    private boolean detectCyclesDFS(String current, Map<String, Set<String>> dependencies,
                                    Set<String> visited, Set<String> recursionStack,
                                    List<String> path, List<List<String>> cycles) {
        if (recursionStack.contains(current)) {
            // Found a cycle
            int cycleStart = path.indexOf(current);
            if (cycleStart >= 0) {
                List<String> cycle = new ArrayList<>(path.subList(cycleStart, path.size()));
                cycle.add(current);
                cycles.add(cycle);
            }
            return true;
        }

        if (visited.contains(current)) {
            return false;
        }

        visited.add(current);
        recursionStack.add(current);
        path.add(current);

        Set<String> deps = dependencies.getOrDefault(current, Set.of());
        for (String dep : deps) {
            if (dependencies.containsKey(dep)) { // Only consider project classes
                detectCyclesDFS(dep, dependencies, visited, recursionStack, path, cycles);
            }
        }

        recursionStack.remove(current);
        path.remove(path.size() - 1);
        return false;
    }

    private void extractTypeReferences(String type, Set<String> projectClassNames, Set<String> deps) {
        // Extract simple type
        String baseType = type.replaceAll("<.*>", "").replaceAll("\\[\\]", "").trim();
        addIfProjectClass(deps, baseType, projectClassNames);

        // Extract generic type arguments
        int genericStart = type.indexOf('<');
        if (genericStart >= 0) {
            String generic = type.substring(genericStart + 1, type.lastIndexOf('>'));
            for (String part : generic.split(",")) {
                String trimmed = part.trim().replaceAll("<.*>", "");
                addIfProjectClass(deps, trimmed, projectClassNames);
            }
        }
    }

    private void addIfProjectClass(Set<String> deps, String typeName, Set<String> projectClassNames) {
        String simpleName = getSimpleName(typeName);
        if (projectClassNames.contains(typeName)) {
            deps.add(typeName);
        } else if (projectClassNames.stream().anyMatch(n -> n.endsWith("." + simpleName))) {
            projectClassNames.stream()
                    .filter(n -> n.endsWith("." + simpleName))
                    .findFirst()
                    .ifPresent(deps::add);
        }
    }

    private String getSimpleName(String typeName) {
        int lastDot = typeName.lastIndexOf('.');
        int genericStart = typeName.indexOf('<');
        if (genericStart >= 0) {
            typeName = typeName.substring(0, genericStart);
        }
        return lastDot >= 0 ? typeName.substring(lastDot + 1) : typeName;
    }

    /**
     * Results of dependency analysis.
     */
    public record DependencyAnalysis(
            Map<String, Set<String>> classDependencies,
            Map<String, Set<String>> packageDependencies,
            List<List<String>> cycles
    ) {
        /**
         * Checks if there are any circular dependencies.
         *
         * @return true if cycles exist
         */
        public boolean hasCycles() {
            return !cycles.isEmpty();
        }

        /**
         * Gets the number of dependencies for a class.
         *
         * @param className the class name
         * @return dependency count
         */
        public int getDependencyCount(String className) {
            return classDependencies.getOrDefault(className, Set.of()).size();
        }

        /**
         * Gets classes with the most dependencies.
         *
         * @param limit maximum number of classes to return
         * @return list of class names sorted by dependency count
         */
        public List<String> getMostDependentClasses(int limit) {
            return classDependencies.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                    .limit(limit)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }
    }
}
