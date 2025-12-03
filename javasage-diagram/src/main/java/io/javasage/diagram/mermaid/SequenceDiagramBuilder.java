package io.javasage.diagram.mermaid;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.diagram.common.DiagramBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Builds Mermaid sequence diagrams.
 *
 * <p>Creates sequence diagrams showing interactions between classes
 * based on method calls and dependencies.
 *
 * @since 1.0.0
 */
public class SequenceDiagramBuilder implements DiagramBuilder {

    private boolean autoNumber = true;
    private boolean showActivations = true;
    private String entryPoint;
    private int maxDepth = 5;
    private Set<String> includeClasses = new HashSet<>();

    /**
     * Creates a new SequenceDiagramBuilder.
     */
    public SequenceDiagramBuilder() {
    }

    /**
     * Enables or disables auto-numbering.
     *
     * @param enable true to enable
     * @return this builder
     */
    public SequenceDiagramBuilder autoNumber(boolean enable) {
        this.autoNumber = enable;
        return this;
    }

    /**
     * Enables or disables activation boxes.
     *
     * @param show true to show
     * @return this builder
     */
    public SequenceDiagramBuilder showActivations(boolean show) {
        this.showActivations = show;
        return this;
    }

    /**
     * Sets the entry point class for the sequence.
     *
     * @param className the entry point class name
     * @return this builder
     */
    public SequenceDiagramBuilder entryPoint(String className) {
        this.entryPoint = className;
        return this;
    }

    /**
     * Sets the maximum depth for interactions.
     *
     * @param depth the maximum depth
     * @return this builder
     */
    public SequenceDiagramBuilder maxDepth(int depth) {
        this.maxDepth = depth;
        return this;
    }

    /**
     * Includes specific classes in the diagram.
     *
     * @param classes the class names to include
     * @return this builder
     */
    public SequenceDiagramBuilder include(String... classes) {
        this.includeClasses.addAll(Arrays.asList(classes));
        return this;
    }

    @Override
    public String build(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("sequenceDiagram\n");

        if (autoNumber) {
            sb.append("    autonumber\n");
        }

        List<ClassInfo> classes = filterClasses(result.getClasses());
        if (classes.isEmpty()) {
            sb.append("    Note right of Actor: No classes to display\n");
            return sb.toString();
        }

        // Determine participants
        List<String> participants = determineParticipants(classes);

        // Generate participant declarations
        sb.append("    participant Client\n");
        for (String participant : participants) {
            sb.append("    participant ").append(sanitize(participant)).append("\n");
        }
        sb.append("\n");

        // Generate interactions
        generateInteractions(sb, classes, participants);

        return sb.toString();
    }

    private List<ClassInfo> filterClasses(List<ClassInfo> classes) {
        if (includeClasses.isEmpty()) {
            return classes.stream()
                .filter(cls -> !cls.isInterface())
                .limit(10) // Limit for readability
                .collect(Collectors.toList());
        }
        return classes.stream()
            .filter(cls -> includeClasses.contains(cls.getName()))
            .collect(Collectors.toList());
    }

    private List<String> determineParticipants(List<ClassInfo> classes) {
        List<String> participants = new ArrayList<>();

        if (entryPoint != null) {
            participants.add(entryPoint);
        }

        for (ClassInfo cls : classes) {
            if (!participants.contains(cls.getName()) && !cls.isInterface()) {
                participants.add(cls.getName());
            }
        }

        return participants;
    }

    private void generateInteractions(StringBuilder sb, List<ClassInfo> classes, List<String> participants) {
        Map<String, ClassInfo> classMap = classes.stream()
            .collect(Collectors.toMap(ClassInfo::getName, c -> c, (a, b) -> a));

        String lastActor = "Client";

        for (String participant : participants) {
            ClassInfo cls = classMap.get(participant);
            if (cls == null) continue;

            String safeName = sanitize(participant);

            // Show constructor call
            if (!cls.getConstructors().isEmpty()) {
                sb.append("    ").append(lastActor).append("->>").append(safeName);
                sb.append(": new ").append(participant).append("()\n");

                if (showActivations) {
                    sb.append("    activate ").append(safeName).append("\n");
                }
            }

            // Show public method calls
            int methodCount = 0;
            for (MethodInfo method : cls.getMethods()) {
                if (!"public".equals(method.getVisibility()) || method.isStatic()) {
                    continue;
                }
                if (methodCount >= 3) break; // Limit methods for readability

                String caller = lastActor;
                sb.append("    ").append(caller).append("->>").append(safeName);
                sb.append(": ").append(method.getName()).append("(");
                sb.append(method.getParameters().stream()
                    .map(ParameterInfo::getName)
                    .collect(Collectors.joining(", ")));
                sb.append(")\n");

                // Check for return value
                if (method.getReturnType() != null && !method.getReturnType().equals("void")) {
                    String returnType = simplifyType(method.getReturnType());
                    sb.append("    ").append(safeName).append("-->>").append(caller);
                    sb.append(": ").append(returnType).append("\n");
                }

                methodCount++;
            }

            if (showActivations && !cls.getConstructors().isEmpty()) {
                sb.append("    deactivate ").append(safeName).append("\n");
            }

            sb.append("\n");
            lastActor = safeName;
        }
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

    private String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    @Override
    public String getType() {
        return "sequence";
    }

    @Override
    public String getFileExtension() {
        return "mmd";
    }
}
