package io.javasage.diagram.mermaid;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.diagram.common.DiagramBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Builds Mermaid flowchart diagrams.
 *
 * <p>Creates flowcharts showing class hierarchies, method call flows,
 * or package dependencies.
 *
 * @since 1.0.0
 */
public class FlowchartBuilder implements DiagramBuilder {

    /**
     * Direction of the flowchart.
     */
    public enum Direction {
        TB("TD"),  // Top to Bottom
        BT("BT"),  // Bottom to Top
        LR("LR"),  // Left to Right
        RL("RL"); // Right to Left

        private final String code;

        Direction(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    /**
     * Node shape styles.
     */
    public enum NodeShape {
        RECTANGLE,
        ROUNDED,
        STADIUM,
        CIRCLE,
        RHOMBUS,
        HEXAGON,
        PARALLELOGRAM
    }

    private Direction direction = Direction.TB;
    private NodeShape defaultShape = NodeShape.RECTANGLE;
    private boolean showMethods = false;
    private String title;

    /**
     * Creates a new FlowchartBuilder.
     */
    public FlowchartBuilder() {
    }

    /**
     * Sets the flowchart direction.
     *
     * @param direction the direction
     * @return this builder
     */
    public FlowchartBuilder direction(Direction direction) {
        this.direction = direction;
        return this;
    }

    /**
     * Sets the default node shape.
     *
     * @param shape the node shape
     * @return this builder
     */
    public FlowchartBuilder defaultShape(NodeShape shape) {
        this.defaultShape = shape;
        return this;
    }

    /**
     * Sets whether to show method nodes.
     *
     * @param show true to show methods
     * @return this builder
     */
    public FlowchartBuilder showMethods(boolean show) {
        this.showMethods = show;
        return this;
    }

    /**
     * Sets the flowchart title.
     *
     * @param title the title
     * @return this builder
     */
    public FlowchartBuilder title(String title) {
        this.title = title;
        return this;
    }

    @Override
    public String build(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("flowchart ").append(direction.getCode()).append("\n");

        if (title != null) {
            sb.append("    subgraph ").append(sanitize(title)).append("\n");
        }

        Map<String, String> nodeIds = new HashMap<>();
        int idCounter = 0;

        // Create nodes for classes
        for (ClassInfo cls : result.getClasses()) {
            String nodeId = "C" + idCounter++;
            nodeIds.put(cls.getName(), nodeId);

            String label = cls.getName();
            String shape = getShapeCode(cls);
            sb.append("    ").append(nodeId).append(shape.replace("LABEL", label)).append("\n");

            // Add method sub-nodes if enabled
            if (showMethods) {
                for (MethodInfo method : cls.getMethods()) {
                    if ("public".equals(method.getVisibility())) {
                        String methodId = "M" + idCounter++;
                        String methodLabel = method.getName() + "()";
                        sb.append("    ").append(methodId).append("([").append(methodLabel).append("])\n");
                        sb.append("    ").append(nodeId).append(" --- ").append(methodId).append("\n");
                    }
                }
            }
        }

        // Create edges for relationships
        for (ClassInfo cls : result.getClasses()) {
            String fromId = nodeIds.get(cls.getName());

            // Inheritance
            if (cls.getSuperClass() != null && !cls.getSuperClass().equals("Object")) {
                String superName = simplifyType(cls.getSuperClass());
                if (nodeIds.containsKey(superName)) {
                    sb.append("    ").append(fromId).append(" -->|extends| ").append(nodeIds.get(superName)).append("\n");
                }
            }

            // Interfaces
            for (String iface : cls.getInterfaces()) {
                String ifaceName = simplifyType(iface);
                if (nodeIds.containsKey(ifaceName)) {
                    sb.append("    ").append(fromId).append(" -.->|implements| ").append(nodeIds.get(ifaceName)).append("\n");
                }
            }
        }

        if (title != null) {
            sb.append("    end\n");
        }

        return sb.toString();
    }

    private String getShapeCode(ClassInfo cls) {
        if (cls.isInterface()) {
            return "([LABEL])";  // Stadium shape for interfaces
        } else if (cls.isAbstract()) {
            return "[[LABEL]]"; // Double brackets for abstract
        } else if (cls.isEnum()) {
            return "{{LABEL}}"; // Hexagon for enums
        }

        return switch (defaultShape) {
            case RECTANGLE -> "[LABEL]";
            case ROUNDED -> "(LABEL)";
            case STADIUM -> "([LABEL])";
            case CIRCLE -> "((LABEL))";
            case RHOMBUS -> "{LABEL}";
            case HEXAGON -> "{{LABEL}}";
            case PARALLELOGRAM -> "[/LABEL/]";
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

    private String sanitize(String text) {
        return text.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    @Override
    public String getType() {
        return "flowchart";
    }

    @Override
    public String getFileExtension() {
        return "mmd";
    }
}
