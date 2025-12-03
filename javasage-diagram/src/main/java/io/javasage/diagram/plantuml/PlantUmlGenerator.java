package io.javasage.diagram.plantuml;

import io.javasage.api.exception.GenerationException;
import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ProjectInfo;
import io.javasage.api.service.DiagramGenerator;
import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates UML diagrams using PlantUML.
 *
 * <p>This generator creates class diagrams and package diagrams
 * from analyzed Java code.
 *
 * @since 1.0.0
 */
public class PlantUmlGenerator implements DiagramGenerator {

    private static final Logger log = LoggerFactory.getLogger(PlantUmlGenerator.class);

    private final boolean includeFields;
    private final boolean includeMethods;
    private final boolean includePrivate;
    private final String outputFormat;

    /**
     * Creates a PlantUmlGenerator with default settings.
     */
    public PlantUmlGenerator() {
        this(true, true, false, "png");
    }

    /**
     * Creates a PlantUmlGenerator with custom settings.
     *
     * @param includeFields  whether to include fields in diagrams
     * @param includeMethods whether to include methods in diagrams
     * @param includePrivate whether to include private members
     * @param outputFormat   output format (png, svg)
     */
    public PlantUmlGenerator(boolean includeFields, boolean includeMethods,
                             boolean includePrivate, String outputFormat) {
        this.includeFields = includeFields;
        this.includeMethods = includeMethods;
        this.includePrivate = includePrivate;
        this.outputFormat = outputFormat != null ? outputFormat.toLowerCase() : "png";
    }

    @Override
    public void generate(AnalysisResult result, Path outputPath) {
        for (DiagramType type : supportedTypes()) {
            generate(result, type, outputPath);
        }
    }

    @Override
    public void generate(AnalysisResult result, DiagramType diagramType, Path outputPath) {
        Objects.requireNonNull(result, "result must not be null");
        Objects.requireNonNull(diagramType, "diagramType must not be null");
        Objects.requireNonNull(outputPath, "outputPath must not be null");

        try {
            Files.createDirectories(outputPath);
        } catch (IOException e) {
            throw new GenerationException("Failed to create output directory: " + outputPath, e);
        }

        switch (diagramType) {
            case CLASS -> generateClassDiagrams(result, outputPath);
            case PACKAGE -> generatePackageDiagram(result, outputPath);
            case DEPENDENCY -> generateDependencyDiagram(result, outputPath);
            default -> log.warn("Diagram type not supported: {}", diagramType);
        }
    }

    @Override
    public Set<DiagramType> supportedTypes() {
        return Set.of(DiagramType.CLASS, DiagramType.PACKAGE, DiagramType.DEPENDENCY);
    }

    @Override
    public String getOutputFormat() {
        return outputFormat;
    }

    private void generateClassDiagrams(AnalysisResult result, Path outputPath) {
        ProjectInfo project = result.getProject();
        List<ClassInfo> allClasses = project.getAllClasses();

        if (allClasses.isEmpty()) {
            log.info("No classes to generate diagrams for");
            return;
        }

        // Generate overview diagram with all classes
        String overviewUml = buildClassDiagram(allClasses, "Class Overview");
        Path overviewPath = outputPath.resolve("class-overview." + outputFormat);
        renderDiagram(overviewUml, overviewPath);

        // Generate per-package diagrams
        for (PackageInfo pkg : project.getPackages()) {
            if (!pkg.getClasses().isEmpty()) {
                String packageUml = buildClassDiagram(pkg.getClasses(), pkg.getName());
                String fileName = "class-" + sanitizeFileName(pkg.getName()) + "." + outputFormat;
                Path packagePath = outputPath.resolve(fileName);
                renderDiagram(packageUml, packagePath);
            }
        }

        log.info("Generated class diagrams at: {}", outputPath);
    }

    private void generatePackageDiagram(AnalysisResult result, Path outputPath) {
        ProjectInfo project = result.getProject();
        String uml = buildPackageDiagram(project.getPackages());
        Path diagramPath = outputPath.resolve("package-overview." + outputFormat);
        renderDiagram(uml, diagramPath);
        log.info("Generated package diagram at: {}", diagramPath);
    }

    private void generateDependencyDiagram(AnalysisResult result, Path outputPath) {
        ProjectInfo project = result.getProject();
        String uml = buildDependencyDiagram(project);
        Path diagramPath = outputPath.resolve("dependency-graph." + outputFormat);
        renderDiagram(uml, diagramPath);
        log.info("Generated dependency diagram at: {}", diagramPath);
    }

    private String buildClassDiagram(List<ClassInfo> classes, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("skinparam classAttributeIconSize 0\n");
        sb.append("skinparam classFontSize 12\n");
        sb.append("skinparam packageFontSize 14\n");
        sb.append("hide empty members\n");

        if (title != null && !title.isEmpty()) {
            sb.append("title ").append(escapeText(title)).append("\n\n");
        }

        // Group by package
        Map<String, List<ClassInfo>> byPackage = classes.stream()
                .collect(Collectors.groupingBy(c ->
                        c.getPackageName().isEmpty() ? "(default)" : c.getPackageName()));

        for (Map.Entry<String, List<ClassInfo>> entry : byPackage.entrySet()) {
            String pkgName = entry.getKey();
            List<ClassInfo> pkgClasses = entry.getValue();

            if (byPackage.size() > 1) {
                sb.append("package \"").append(pkgName).append("\" {\n");
            }

            for (ClassInfo cls : pkgClasses) {
                appendClassDefinition(sb, cls);
            }

            if (byPackage.size() > 1) {
                sb.append("}\n");
            }
        }

        // Add relationships
        sb.append("\n");
        for (ClassInfo cls : classes) {
            appendRelationships(sb, cls, classes);
        }

        sb.append("@enduml\n");
        return sb.toString();
    }

    private void appendClassDefinition(StringBuilder sb, ClassInfo cls) {
        // Determine the type keyword
        String typeKeyword = switch (cls.getClassType()) {
            case INTERFACE -> "interface";
            case ENUM -> "enum";
            case ANNOTATION -> "annotation";
            case RECORD -> "class";
            default -> cls.isAbstract() ? "abstract class" : "class";
        };

        sb.append(typeKeyword).append(" ").append(cls.getName());

        // Add stereotype for records
        if (cls.getClassType() == ClassType.RECORD) {
            sb.append(" <<record>>");
        }

        sb.append(" {\n");

        // Fields
        if (includeFields) {
            for (FieldInfo field : cls.getFields()) {
                if (includePrivate || !field.isPrivate()) {
                    sb.append("  ");
                    sb.append(getVisibility(field.getModifiers()));
                    if (field.isStatic()) sb.append("{static} ");
                    sb.append(field.getType()).append(" ").append(field.getName());
                    sb.append("\n");
                }
            }
        }

        // Methods
        if (includeMethods) {
            for (MethodInfo method : cls.getMethods()) {
                if (includePrivate || !method.isPrivate()) {
                    sb.append("  ");
                    sb.append(getVisibility(method.getModifiers()));
                    if (method.isStatic()) sb.append("{static} ");
                    if (method.isAbstract()) sb.append("{abstract} ");
                    sb.append(method.getName()).append("(");
                    sb.append(method.getParameters().stream()
                            .map(p -> p.getType())
                            .collect(Collectors.joining(", ")));
                    sb.append(")");
                    if (method.getReturnType() != null && !method.getReturnType().equals("void")) {
                        sb.append(" : ").append(method.getReturnType());
                    }
                    sb.append("\n");
                }
            }
        }

        sb.append("}\n\n");
    }

    private void appendRelationships(StringBuilder sb, ClassInfo cls, List<ClassInfo> allClasses) {
        Set<String> allClassNames = allClasses.stream()
                .map(ClassInfo::getName)
                .collect(Collectors.toSet());

        // Inheritance
        if (cls.getSuperClass() != null && allClassNames.contains(getSimpleName(cls.getSuperClass()))) {
            sb.append(getSimpleName(cls.getSuperClass()))
                    .append(" <|-- ")
                    .append(cls.getName())
                    .append("\n");
        }

        // Interface implementation
        for (String iface : cls.getInterfaces()) {
            String simpleName = getSimpleName(iface);
            if (allClassNames.contains(simpleName)) {
                sb.append(simpleName)
                        .append(" <|.. ")
                        .append(cls.getName())
                        .append("\n");
            }
        }
    }

    private String buildPackageDiagram(List<PackageInfo> packages) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("skinparam packageStyle rectangle\n");
        sb.append("title Package Structure\n\n");

        for (PackageInfo pkg : packages) {
            String pkgName = pkg.getName().isEmpty() ? "(default)" : pkg.getName();
            sb.append("package \"").append(pkgName).append("\" {\n");
            for (ClassInfo cls : pkg.getClasses()) {
                String typeKeyword = switch (cls.getClassType()) {
                    case INTERFACE -> "interface";
                    case ENUM -> "enum";
                    default -> "class";
                };
                sb.append("  ").append(typeKeyword).append(" ").append(cls.getName()).append("\n");
            }
            sb.append("}\n\n");
        }

        sb.append("@enduml\n");
        return sb.toString();
    }

    private String buildDependencyDiagram(ProjectInfo project) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("skinparam componentStyle rectangle\n");
        sb.append("title Package Dependencies\n\n");

        // Create components for each package
        for (PackageInfo pkg : project.getPackages()) {
            String pkgName = pkg.getName().isEmpty() ? "default" : pkg.getName();
            sb.append("component [").append(pkgName).append("] as ").append(sanitizeId(pkgName)).append("\n");
        }

        sb.append("\n");

        // Analyze dependencies between packages
        for (PackageInfo pkg : project.getPackages()) {
            Set<String> dependencies = new HashSet<>();
            for (ClassInfo cls : pkg.getClasses()) {
                // Check superclass
                if (cls.getSuperClass() != null) {
                    findPackageForType(cls.getSuperClass(), project.getPackages())
                            .ifPresent(dependencies::add);
                }
                // Check interfaces
                for (String iface : cls.getInterfaces()) {
                    findPackageForType(iface, project.getPackages())
                            .ifPresent(dependencies::add);
                }
            }

            // Add dependency arrows
            String fromPkg = pkg.getName().isEmpty() ? "default" : pkg.getName();
            for (String toPkg : dependencies) {
                if (!toPkg.equals(fromPkg)) {
                    sb.append(sanitizeId(fromPkg))
                            .append(" --> ")
                            .append(sanitizeId(toPkg))
                            .append("\n");
                }
            }
        }

        sb.append("@enduml\n");
        return sb.toString();
    }

    private Optional<String> findPackageForType(String typeName, List<PackageInfo> packages) {
        String simpleName = getSimpleName(typeName);
        for (PackageInfo pkg : packages) {
            for (ClassInfo cls : pkg.getClasses()) {
                if (cls.getName().equals(simpleName)) {
                    return Optional.of(pkg.getName().isEmpty() ? "default" : pkg.getName());
                }
            }
        }
        return Optional.empty();
    }

    private void renderDiagram(String uml, Path outputPath) {
        try {
            SourceStringReader reader = new SourceStringReader(uml);
            FileFormat format = "svg".equals(outputFormat) ? FileFormat.SVG : FileFormat.PNG;

            try (OutputStream os = new FileOutputStream(outputPath.toFile())) {
                reader.outputImage(os, new FileFormatOption(format));
            }

            log.debug("Rendered diagram: {}", outputPath);
        } catch (IOException e) {
            throw new GenerationException("Failed to render diagram: " + outputPath, e);
        }
    }

    private String getVisibility(Set<Modifier> modifiers) {
        if (modifiers.contains(Modifier.PUBLIC)) return "+ ";
        if (modifiers.contains(Modifier.PROTECTED)) return "# ";
        if (modifiers.contains(Modifier.PRIVATE)) return "- ";
        return "~ "; // package-private
    }

    private String getSimpleName(String typeName) {
        int lastDot = typeName.lastIndexOf('.');
        int genericStart = typeName.indexOf('<');
        if (genericStart >= 0) {
            typeName = typeName.substring(0, genericStart);
        }
        return lastDot >= 0 ? typeName.substring(lastDot + 1) : typeName;
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9.-]", "_");
    }

    private String sanitizeId(String name) {
        return name.replaceAll("[^a-zA-Z0-9]", "_");
    }

    private String escapeText(String text) {
        return text.replace("\"", "\\\"");
    }
}
