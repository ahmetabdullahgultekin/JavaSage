package io.javasage.core.analyzer;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.ProjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Detects design patterns and anti-patterns in Java code.
 *
 * <p>This detector identifies common design patterns (Singleton, Factory, etc.)
 * and potential code smells or anti-patterns.
 *
 * @since 1.0.0
 */
public class PatternDetector {

    private static final Logger log = LoggerFactory.getLogger(PatternDetector.class);

    /**
     * Detects patterns in a project.
     *
     * @param project the project to analyze
     * @return detected patterns
     */
    public PatternAnalysis analyze(ProjectInfo project) {
        log.info("Detecting patterns in project: {}", project.getName());

        List<ClassInfo> allClasses = project.getAllClasses();

        List<PatternMatch> patterns = new ArrayList<>();
        List<CodeSmell> codeSmells = new ArrayList<>();

        for (ClassInfo cls : allClasses) {
            // Detect design patterns
            detectSingleton(cls).ifPresent(patterns::add);
            detectFactory(cls).ifPresent(patterns::add);
            detectBuilder(cls).ifPresent(patterns::add);
            detectStrategy(cls, allClasses).ifPresent(patterns::add);
            detectObserver(cls).ifPresent(patterns::add);

            // Detect code smells
            detectGodClass(cls).ifPresent(codeSmells::add);
            detectDataClass(cls).ifPresent(codeSmells::add);
            detectLongMethod(cls).ifPresent(codeSmells::addAll);
            detectFeatureEnvy(cls).ifPresent(codeSmells::add);
        }

        return new PatternAnalysis(patterns, codeSmells);
    }

    private Optional<PatternMatch> detectSingleton(ClassInfo cls) {
        // Singleton indicators:
        // 1. Private constructor
        // 2. Static instance field
        // 3. Static getInstance() method

        boolean hasPrivateConstructor = cls.getConstructors().stream()
                .anyMatch(c -> c.isPrivate());

        boolean hasStaticInstanceField = cls.getFields().stream()
                .anyMatch(f -> f.isStatic() && f.isPrivate() &&
                        (f.getName().toLowerCase().contains("instance") ||
                                f.getType().equals(cls.getName())));

        boolean hasGetInstance = cls.getMethods().stream()
                .anyMatch(m -> m.isStatic() && m.isPublic() &&
                        m.getName().toLowerCase().contains("instance") &&
                        (m.getReturnType() != null && m.getReturnType().contains(cls.getName())));

        if (hasPrivateConstructor && hasStaticInstanceField && hasGetInstance) {
            return Optional.of(new PatternMatch(
                    PatternType.SINGLETON,
                    cls.getQualifiedName(),
                    "Singleton pattern detected",
                    0.9
            ));
        }

        return Optional.empty();
    }

    private Optional<PatternMatch> detectFactory(ClassInfo cls) {
        // Factory indicators:
        // 1. Class name contains "Factory"
        // 2. Has create/make/build methods that return different types

        if (cls.getName().contains("Factory")) {
            long createMethods = cls.getMethods().stream()
                    .filter(m -> m.getName().startsWith("create") ||
                            m.getName().startsWith("make") ||
                            m.getName().startsWith("new"))
                    .count();

            if (createMethods > 0) {
                return Optional.of(new PatternMatch(
                        PatternType.FACTORY,
                        cls.getQualifiedName(),
                        "Factory pattern detected with " + createMethods + " factory methods",
                        0.85
                ));
            }
        }

        return Optional.empty();
    }

    private Optional<PatternMatch> detectBuilder(ClassInfo cls) {
        // Builder indicators:
        // 1. Inner class named "Builder"
        // 2. Methods returning 'this' (fluent interface)
        // 3. build() method

        boolean hasBuilderInnerClass = cls.getInnerClasses().stream()
                .anyMatch(inner -> inner.getName().equals("Builder"));

        if (hasBuilderInnerClass) {
            return Optional.of(new PatternMatch(
                    PatternType.BUILDER,
                    cls.getQualifiedName(),
                    "Builder pattern detected (inner Builder class)",
                    0.95
            ));
        }

        // Check if this class IS a builder
        boolean hasBuildMethod = cls.getMethods().stream()
                .anyMatch(m -> m.getName().equals("build"));

        long fluentMethods = cls.getMethods().stream()
                .filter(m -> m.getReturnType() != null &&
                        (m.getReturnType().equals(cls.getName()) ||
                                m.getReturnType().equals("Builder")))
                .count();

        if (hasBuildMethod && fluentMethods >= 3) {
            return Optional.of(new PatternMatch(
                    PatternType.BUILDER,
                    cls.getQualifiedName(),
                    "Builder pattern detected (fluent builder class)",
                    0.85
            ));
        }

        return Optional.empty();
    }

    private Optional<PatternMatch> detectStrategy(ClassInfo cls, List<ClassInfo> allClasses) {
        // Strategy indicators:
        // 1. Interface with single method
        // 2. Multiple implementations

        if (cls.isInterface() && cls.getMethods().size() == 1) {
            long implementations = allClasses.stream()
                    .filter(c -> c.getInterfaces().contains(cls.getName()) ||
                            c.getInterfaces().stream().anyMatch(i -> i.endsWith(cls.getName())))
                    .count();

            if (implementations >= 2) {
                return Optional.of(new PatternMatch(
                        PatternType.STRATEGY,
                        cls.getQualifiedName(),
                        "Strategy pattern detected with " + implementations + " implementations",
                        0.8
                ));
            }
        }

        return Optional.empty();
    }

    private Optional<PatternMatch> detectObserver(ClassInfo cls) {
        // Observer indicators:
        // 1. Has add/remove listener methods
        // 2. Has notify/fire methods

        boolean hasAddListener = cls.getMethods().stream()
                .anyMatch(m -> m.getName().startsWith("add") &&
                        (m.getName().contains("Listener") || m.getName().contains("Observer")));

        boolean hasRemoveListener = cls.getMethods().stream()
                .anyMatch(m -> m.getName().startsWith("remove") &&
                        (m.getName().contains("Listener") || m.getName().contains("Observer")));

        boolean hasNotify = cls.getMethods().stream()
                .anyMatch(m -> m.getName().startsWith("notify") ||
                        m.getName().startsWith("fire"));

        if (hasAddListener && hasRemoveListener) {
            return Optional.of(new PatternMatch(
                    PatternType.OBSERVER,
                    cls.getQualifiedName(),
                    "Observer pattern detected",
                    hasNotify ? 0.9 : 0.7
            ));
        }

        return Optional.empty();
    }

    private Optional<CodeSmell> detectGodClass(ClassInfo cls) {
        int methodCount = cls.getMethods().size();
        int fieldCount = cls.getFields().size();

        if (methodCount > 20 || fieldCount > 15) {
            return Optional.of(new CodeSmell(
                    SmellType.GOD_CLASS,
                    cls.getQualifiedName(),
                    String.format("Class has %d methods and %d fields - consider splitting",
                            methodCount, fieldCount),
                    SmellSeverity.HIGH
            ));
        }

        return Optional.empty();
    }

    private Optional<CodeSmell> detectDataClass(ClassInfo cls) {
        // Data class: mostly getters/setters with no business logic
        if (cls.getMethods().isEmpty()) {
            return Optional.empty();
        }

        long getterSetterCount = cls.getMethods().stream()
                .filter(m -> m.getName().startsWith("get") ||
                        m.getName().startsWith("set") ||
                        m.getName().startsWith("is"))
                .count();

        double ratio = (double) getterSetterCount / cls.getMethods().size();

        if (ratio > 0.8 && cls.getMethods().size() > 4) {
            return Optional.of(new CodeSmell(
                    SmellType.DATA_CLASS,
                    cls.getQualifiedName(),
                    "Class is mostly getters/setters - consider adding behavior or using a record",
                    SmellSeverity.LOW
            ));
        }

        return Optional.empty();
    }

    private Optional<List<CodeSmell>> detectLongMethod(ClassInfo cls) {
        List<CodeSmell> smells = new ArrayList<>();

        for (MethodInfo method : cls.getMethods()) {
            if (method.getBody() != null) {
                int lines = method.getBody().split("\n").length;
                if (lines > 50) {
                    smells.add(new CodeSmell(
                            SmellType.LONG_METHOD,
                            cls.getQualifiedName() + "#" + method.getName(),
                            String.format("Method has %d lines - consider refactoring", lines),
                            lines > 100 ? SmellSeverity.HIGH : SmellSeverity.MEDIUM
                    ));
                }
            }
        }

        return smells.isEmpty() ? Optional.empty() : Optional.of(smells);
    }

    private Optional<CodeSmell> detectFeatureEnvy(ClassInfo cls) {
        // Simplified detection: class with many dependencies on another single class
        // Full implementation would analyze method bodies

        if (cls.getFields().isEmpty()) {
            return Optional.empty();
        }

        Map<String, Integer> typeUsage = new HashMap<>();
        for (FieldInfo field : cls.getFields()) {
            String type = field.getType().replaceAll("<.*>", "");
            if (!isPrimitiveOrCommon(type)) {
                typeUsage.merge(type, 1, Integer::sum);
            }
        }

        Optional<Map.Entry<String, Integer>> maxUsage = typeUsage.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        if (maxUsage.isPresent() && maxUsage.get().getValue() >= 5) {
            return Optional.of(new CodeSmell(
                    SmellType.FEATURE_ENVY,
                    cls.getQualifiedName(),
                    "Class heavily uses " + maxUsage.get().getKey() +
                            " - consider moving behavior there",
                    SmellSeverity.MEDIUM
            ));
        }

        return Optional.empty();
    }

    private boolean isPrimitiveOrCommon(String type) {
        Set<String> common = Set.of("String", "Integer", "Long", "Double", "Boolean",
                "List", "Set", "Map", "Optional", "Object");
        return common.contains(type);
    }

    /**
     * Types of design patterns detected.
     */
    public enum PatternType {
        SINGLETON, FACTORY, BUILDER, STRATEGY, OBSERVER, DECORATOR, ADAPTER, FACADE, TEMPLATE_METHOD
    }

    /**
     * Types of code smells detected.
     */
    public enum SmellType {
        GOD_CLASS, LONG_METHOD, DATA_CLASS, FEATURE_ENVY, DEAD_CODE, DUPLICATE_CODE
    }

    /**
     * Severity levels for code smells.
     */
    public enum SmellSeverity {
        LOW, MEDIUM, HIGH
    }

    /**
     * A detected design pattern.
     */
    public record PatternMatch(
            PatternType pattern,
            String location,
            String description,
            double confidence
    ) {
    }

    /**
     * A detected code smell.
     */
    public record CodeSmell(
            SmellType smell,
            String location,
            String description,
            SmellSeverity severity
    ) {
    }

    /**
     * Results of pattern analysis.
     */
    public record PatternAnalysis(
            List<PatternMatch> patterns,
            List<CodeSmell> codeSmells
    ) {
        /**
         * Gets patterns of a specific type.
         */
        public List<PatternMatch> getPatternsOfType(PatternType type) {
            return patterns.stream()
                    .filter(p -> p.pattern() == type)
                    .collect(Collectors.toList());
        }

        /**
         * Gets code smells of a specific severity.
         */
        public List<CodeSmell> getSmellsBySeverity(SmellSeverity severity) {
            return codeSmells.stream()
                    .filter(s -> s.severity() == severity)
                    .collect(Collectors.toList());
        }
    }
}
