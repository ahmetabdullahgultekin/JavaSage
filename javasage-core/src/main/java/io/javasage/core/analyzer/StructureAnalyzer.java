package io.javasage.core.analyzer;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ProjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Analyzes the structural aspects of a Java project.
 *
 * <p>This analyzer extracts and organizes structural information
 * such as class hierarchies, package organization, and type relationships.
 *
 * @since 1.0.0
 */
public class StructureAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(StructureAnalyzer.class);

    /**
     * Analyzes the structure of a project.
     *
     * @param project the project to analyze
     * @return structural analysis results
     */
    public StructureAnalysis analyze(ProjectInfo project) {
        log.info("Analyzing structure of project: {}", project.getName());

        List<ClassInfo> allClasses = project.getAllClasses();

        Map<String, List<ClassInfo>> inheritance = buildInheritanceMap(allClasses);
        Map<String, List<ClassInfo>> implementations = buildImplementationMap(allClasses);
        List<String> rootClasses = findRootClasses(allClasses);
        Map<String, Integer> depthMap = calculateInheritanceDepth(allClasses);

        return new StructureAnalysis(inheritance, implementations, rootClasses, depthMap);
    }

    /**
     * Builds a map of superclass to subclasses.
     *
     * @param classes all classes to analyze
     * @return map of inheritance relationships
     */
    public Map<String, List<ClassInfo>> buildInheritanceMap(List<ClassInfo> classes) {
        Map<String, List<ClassInfo>> inheritance = new HashMap<>();

        for (ClassInfo cls : classes) {
            if (cls.getSuperClass() != null && !cls.getSuperClass().equals("Object")) {
                inheritance.computeIfAbsent(cls.getSuperClass(), k -> new ArrayList<>())
                        .add(cls);
            }
        }

        return inheritance;
    }

    /**
     * Builds a map of interface to implementing classes.
     *
     * @param classes all classes to analyze
     * @return map of implementation relationships
     */
    public Map<String, List<ClassInfo>> buildImplementationMap(List<ClassInfo> classes) {
        Map<String, List<ClassInfo>> implementations = new HashMap<>();

        for (ClassInfo cls : classes) {
            for (String iface : cls.getInterfaces()) {
                implementations.computeIfAbsent(iface, k -> new ArrayList<>())
                        .add(cls);
            }
        }

        return implementations;
    }

    /**
     * Finds classes that don't extend any project class.
     *
     * @param classes all classes to analyze
     * @return list of root class names
     */
    public List<String> findRootClasses(List<ClassInfo> classes) {
        Set<String> classNames = classes.stream()
                .map(ClassInfo::getName)
                .collect(Collectors.toSet());

        return classes.stream()
                .filter(c -> c.getSuperClass() == null ||
                        !classNames.contains(getSimpleName(c.getSuperClass())))
                .map(ClassInfo::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Calculates the inheritance depth of each class.
     *
     * @param classes all classes to analyze
     * @return map of class name to inheritance depth
     */
    public Map<String, Integer> calculateInheritanceDepth(List<ClassInfo> classes) {
        Map<String, ClassInfo> classMap = classes.stream()
                .collect(Collectors.toMap(ClassInfo::getName, c -> c, (a, b) -> a));

        Map<String, Integer> depthMap = new HashMap<>();

        for (ClassInfo cls : classes) {
            depthMap.put(cls.getName(), calculateDepth(cls, classMap, new HashSet<>()));
        }

        return depthMap;
    }

    private int calculateDepth(ClassInfo cls, Map<String, ClassInfo> classMap, Set<String> visited) {
        if (visited.contains(cls.getName())) {
            return 0; // Cycle detection
        }

        visited.add(cls.getName());

        if (cls.getSuperClass() == null) {
            return 0;
        }

        String superName = getSimpleName(cls.getSuperClass());
        ClassInfo superClass = classMap.get(superName);

        if (superClass == null) {
            return 1; // External class
        }

        return 1 + calculateDepth(superClass, classMap, visited);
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
     * Results of structural analysis.
     */
    public record StructureAnalysis(
            Map<String, List<ClassInfo>> inheritance,
            Map<String, List<ClassInfo>> implementations,
            List<String> rootClasses,
            Map<String, Integer> inheritanceDepth
    ) {
        /**
         * Gets the maximum inheritance depth in the project.
         *
         * @return maximum depth
         */
        public int getMaxInheritanceDepth() {
            return inheritanceDepth.values().stream()
                    .mapToInt(Integer::intValue)
                    .max()
                    .orElse(0);
        }

        /**
         * Gets classes at a specific inheritance depth.
         *
         * @param depth the depth level
         * @return list of class names at that depth
         */
        public List<String> getClassesAtDepth(int depth) {
            return inheritanceDepth.entrySet().stream()
                    .filter(e -> e.getValue() == depth)
                    .map(Map.Entry::getKey)
                    .sorted()
                    .collect(Collectors.toList());
        }
    }
}
