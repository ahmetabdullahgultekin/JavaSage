package io.javasage.diagram.mermaid;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.service.DiagramGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates Mermaid diagrams from analysis results.
 *
 * <p>Mermaid is a JavaScript-based diagramming tool that renders Markdown-inspired
 * text definitions to create diagrams. This generator creates Mermaid syntax
 * for class diagrams, flowcharts, and sequence diagrams.
 *
 * @since 1.0.0
 */
public class MermaidGenerator implements DiagramGenerator {

    private static final Logger log = LoggerFactory.getLogger(MermaidGenerator.class);

    private DiagramType currentType = DiagramType.CLASS;

    /**
     * Diagram types supported by Mermaid.
     */
    public enum DiagramType {
        CLASS,
        FLOWCHART,
        SEQUENCE,
        STATE,
        ER
    }

    /**
     * Creates a new MermaidGenerator.
     */
    public MermaidGenerator() {
    }

    /**
     * Sets the diagram type to generate.
     *
     * @param type the diagram type
     * @return this generator
     */
    public MermaidGenerator type(DiagramType type) {
        this.currentType = type;
        return this;
    }

    @Override
    public String getName() {
        return "mermaid";
    }

    @Override
    public String generate(AnalysisResult result) {
        return switch (currentType) {
            case CLASS -> generateClassDiagram(result.getClasses());
            case FLOWCHART -> generateFlowchart(result);
            case SEQUENCE -> generateSequenceDiagram(result);
            case STATE -> generateStateDiagram(result);
            case ER -> generateERDiagram(result);
        };
    }

    @Override
    public void generate(AnalysisResult result, Path outputPath) {
        throw new UnsupportedOperationException("Use generate(result) and write to file separately");
    }

    /**
     * Generates a class diagram in Mermaid syntax.
     *
     * @param classes the classes to diagram
     * @return the Mermaid diagram content
     */
    public String generateClassDiagram(List<ClassInfo> classes) {
        StringBuilder sb = new StringBuilder();
        sb.append("classDiagram\n");

        Set<String> classNames = classes.stream()
            .map(ClassInfo::getName)
            .collect(Collectors.toSet());

        // Generate class definitions
        for (ClassInfo cls : classes) {
            generateClassDefinition(sb, cls);
        }

        // Generate relationships
        for (ClassInfo cls : classes) {
            generateRelationships(sb, cls, classNames);
        }

        return sb.toString();
    }

    private void generateClassDefinition(StringBuilder sb, ClassInfo cls) {
        String name = sanitizeName(cls.getName());

        // Class annotation
        if (cls.isInterface()) {
            sb.append("    class ").append(name).append("{\n");
            sb.append("        <<interface>>\n");
        } else if (cls.isAbstract()) {
            sb.append("    class ").append(name).append("{\n");
            sb.append("        <<abstract>>\n");
        } else if (cls.isEnum()) {
            sb.append("    class ").append(name).append("{\n");
            sb.append("        <<enumeration>>\n");
        } else {
            sb.append("    class ").append(name).append("{\n");
        }

        // Fields
        for (FieldInfo field : cls.getFields()) {
            sb.append("        ");
            sb.append(getMermaidVisibility(field.getVisibility()));
            sb.append(simplifyType(field.getType())).append(" ").append(field.getName());
            sb.append("\n");
        }

        // Methods
        for (MethodInfo method : cls.getMethods()) {
            sb.append("        ");
            sb.append(getMermaidVisibility(method.getVisibility()));
            sb.append(method.getName()).append("(");
            sb.append(method.getParameters().stream()
                .map(p -> simplifyType(p.getType()))
                .collect(Collectors.joining(", ")));
            sb.append(")");
            if (method.getReturnType() != null && !method.getReturnType().equals("void")) {
                sb.append(" ").append(simplifyType(method.getReturnType()));
            }
            if (method.isAbstract()) {
                sb.append("*");
            }
            if (method.isStatic()) {
                sb.append("$");
            }
            sb.append("\n");
        }

        sb.append("    }\n");
    }

    private void generateRelationships(StringBuilder sb, ClassInfo cls, Set<String> classNames) {
        String name = sanitizeName(cls.getName());

        // Inheritance
        if (cls.getSuperClass() != null && !cls.getSuperClass().equals("Object")) {
            String superName = simplifyType(cls.getSuperClass());
            if (classNames.contains(superName)) {
                sb.append("    ").append(sanitizeName(superName)).append(" <|-- ").append(name).append("\n");
            }
        }

        // Interface implementation
        for (String iface : cls.getInterfaces()) {
            String ifaceName = simplifyType(iface);
            if (classNames.contains(ifaceName)) {
                sb.append("    ").append(sanitizeName(ifaceName)).append(" <|.. ").append(name).append("\n");
            }
        }

        // Associations (from fields)
        Set<String> associations = new HashSet<>();
        for (FieldInfo field : cls.getFields()) {
            String fieldType = simplifyType(field.getType());
            if (classNames.contains(fieldType) && !associations.contains(fieldType)) {
                associations.add(fieldType);
                sb.append("    ").append(name).append(" --> ").append(sanitizeName(fieldType)).append("\n");
            }
        }
    }

    /**
     * Generates a flowchart diagram.
     *
     * @param result the analysis result
     * @return the Mermaid flowchart content
     */
    public String generateFlowchart(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("flowchart TD\n");

        // Generate nodes for each class
        int nodeId = 0;
        Map<String, String> nodeIds = new HashMap<>();

        for (ClassInfo cls : result.getClasses()) {
            String id = "N" + nodeId++;
            nodeIds.put(cls.getName(), id);

            String shape = cls.isInterface() ? "([" + cls.getName() + "])" :
                          cls.isAbstract() ? "[[" + cls.getName() + "]]" :
                          "[" + cls.getName() + "]";
            sb.append("    ").append(id).append(shape).append("\n");
        }

        // Generate edges for relationships
        for (ClassInfo cls : result.getClasses()) {
            String fromId = nodeIds.get(cls.getName());

            if (cls.getSuperClass() != null && nodeIds.containsKey(simplifyType(cls.getSuperClass()))) {
                String toId = nodeIds.get(simplifyType(cls.getSuperClass()));
                sb.append("    ").append(fromId).append(" --> ").append(toId).append("\n");
            }

            for (String iface : cls.getInterfaces()) {
                String ifaceName = simplifyType(iface);
                if (nodeIds.containsKey(ifaceName)) {
                    String toId = nodeIds.get(ifaceName);
                    sb.append("    ").append(fromId).append(" -.-> ").append(toId).append("\n");
                }
            }
        }

        return sb.toString();
    }

    /**
     * Generates a sequence diagram for method calls.
     *
     * @param result the analysis result
     * @return the Mermaid sequence diagram content
     */
    public String generateSequenceDiagram(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("sequenceDiagram\n");

        // This is a simplified sequence diagram showing potential interactions
        List<ClassInfo> classes = result.getClasses();
        if (classes.size() < 2) {
            sb.append("    Note over Actor: Not enough classes for sequence diagram\n");
            return sb.toString();
        }

        // Generate participants
        sb.append("    participant Client\n");
        for (ClassInfo cls : classes) {
            if (!cls.isInterface()) {
                sb.append("    participant ").append(sanitizeName(cls.getName())).append("\n");
            }
        }

        // Generate sample interactions based on method calls
        for (ClassInfo cls : classes) {
            if (cls.isInterface()) continue;
            String name = sanitizeName(cls.getName());

            for (MethodInfo method : cls.getMethods()) {
                if ("public".equals(method.getVisibility()) && !method.isStatic()) {
                    sb.append("    Client->>").append(name).append(": ").append(method.getName()).append("()\n");
                    if (method.getReturnType() != null && !method.getReturnType().equals("void")) {
                        sb.append("    ").append(name).append("-->>Client: ").append(simplifyType(method.getReturnType())).append("\n");
                    }
                    break; // Just show one method per class for simplicity
                }
            }
        }

        return sb.toString();
    }

    /**
     * Generates a state diagram.
     *
     * @param result the analysis result
     * @return the Mermaid state diagram content
     */
    public String generateStateDiagram(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("stateDiagram-v2\n");

        // Look for enum classes to use as state models
        List<ClassInfo> enums = result.getClasses().stream()
            .filter(ClassInfo::isEnum)
            .collect(Collectors.toList());

        if (enums.isEmpty()) {
            sb.append("    [*] --> Active\n");
            sb.append("    Active --> [*]\n");
        } else {
            // Use first enum as state example
            ClassInfo enumClass = enums.get(0);
            sb.append("    [*] --> ").append(enumClass.getName()).append("\n");
            sb.append("    state ").append(enumClass.getName()).append(" {\n");
            for (FieldInfo field : enumClass.getFields()) {
                if (field.isStatic() && field.getType().equals(enumClass.getName())) {
                    sb.append("        ").append(field.getName()).append("\n");
                }
            }
            sb.append("    }\n");
        }

        return sb.toString();
    }

    /**
     * Generates an ER diagram.
     *
     * @param result the analysis result
     * @return the Mermaid ER diagram content
     */
    public String generateERDiagram(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("erDiagram\n");

        for (ClassInfo cls : result.getClasses()) {
            if (cls.isInterface() || cls.isEnum()) continue;

            String name = sanitizeName(cls.getName());
            sb.append("    ").append(name).append(" {\n");
            for (FieldInfo field : cls.getFields()) {
                if (!field.isStatic()) {
                    sb.append("        ").append(simplifyType(field.getType())).append(" ")
                      .append(field.getName()).append("\n");
                }
            }
            sb.append("    }\n");
        }

        return sb.toString();
    }

    private String getMermaidVisibility(String visibility) {
        return switch (visibility.toLowerCase()) {
            case "public" -> "+";
            case "private" -> "-";
            case "protected" -> "#";
            default -> "~";
        };
    }

    private String simplifyType(String type) {
        if (type == null) return "";
        int dot = type.lastIndexOf('.');
        int generic = type.indexOf('<');
        if (generic > 0 && (dot < 0 || dot > generic)) {
            return type.substring(0, generic);
        }
        return dot >= 0 ? type.substring(dot + 1) : type;
    }

    private String sanitizeName(String name) {
        // Mermaid doesn't like certain characters in names
        return name.replaceAll("[<>]", "_");
    }
}
