package io.javasage.diagram.mermaid;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.model.ProjectInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MermaidGenerator}.
 */
class MermaidGeneratorTest {

    private MermaidGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new MermaidGenerator();
    }

    @Test
    @DisplayName("Should return correct generator name")
    void shouldReturnCorrectGeneratorName() {
        assertThat(generator.getName()).isEqualTo("mermaid");
    }

    @Test
    @DisplayName("Should generate class diagram header")
    void shouldGenerateClassDiagramHeader() {
        AnalysisResult result = createEmptyAnalysisResult();

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).startsWith("classDiagram");
    }

    @Test
    @DisplayName("Should generate flowchart header")
    void shouldGenerateFlowchartHeader() {
        AnalysisResult result = createEmptyAnalysisResult();

        String diagram = generator.type(MermaidGenerator.DiagramType.FLOWCHART).generate(result);

        assertThat(diagram).startsWith("flowchart TD");
    }

    @Test
    @DisplayName("Should generate sequence diagram header")
    void shouldGenerateSequenceDiagramHeader() {
        AnalysisResult result = createEmptyAnalysisResult();

        String diagram = generator.type(MermaidGenerator.DiagramType.SEQUENCE).generate(result);

        assertThat(diagram).startsWith("sequenceDiagram");
    }

    @Test
    @DisplayName("Should include class with interface stereotype")
    void shouldIncludeClassWithInterfaceStereotype() {
        ClassInfo interfaceInfo = ClassInfo.builder()
                .name("TestInterface")
                .qualifiedName("io.test.TestInterface")
                .packageName("io.test")
                .classType(ClassType.INTERFACE)
                .build();

        AnalysisResult result = createAnalysisResult(interfaceInfo);

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("TestInterface");
        assertThat(diagram).contains("<<interface>>");
    }

    @Test
    @DisplayName("Should include class with enum stereotype")
    void shouldIncludeClassWithEnumStereotype() {
        ClassInfo enumInfo = ClassInfo.builder()
                .name("Status")
                .qualifiedName("io.test.Status")
                .packageName("io.test")
                .classType(ClassType.ENUM)
                .build();

        AnalysisResult result = createAnalysisResult(enumInfo);

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("Status");
        assertThat(diagram).contains("<<enumeration>>");
    }

    @Test
    @DisplayName("Should include fields in class diagram")
    void shouldIncludeFieldsInClassDiagram() {
        FieldInfo field = FieldInfo.builder()
                .name("name")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("Person")
                .qualifiedName("io.test.Person")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .fields(List.of(field))
                .build();

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("String name");
    }

    @Test
    @DisplayName("Should include methods in class diagram")
    void shouldIncludeMethodsInClassDiagram() {
        MethodInfo method = MethodInfo.builder()
                .name("getName")
                .returnType("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of())
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("Person")
                .qualifiedName("io.test.Person")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .methods(List.of(method))
                .build();

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("getName()");
        assertThat(diagram).contains("String");
    }

    @Test
    @DisplayName("Should show visibility symbols")
    void shouldShowVisibilitySymbols() {
        FieldInfo publicField = FieldInfo.builder()
                .name("publicField")
                .type("int")
                .modifiers(Set.of(Modifier.PUBLIC))
                .build();

        FieldInfo privateField = FieldInfo.builder()
                .name("privateField")
                .type("int")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .fields(List.of(publicField, privateField))
                .build();

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("+int publicField");
        assertThat(diagram).contains("-int privateField");
    }

    @Test
    @DisplayName("Should include inheritance relationship")
    void shouldIncludeInheritanceRelationship() {
        ClassInfo parent = ClassInfo.builder()
                .name("Animal")
                .qualifiedName("io.test.Animal")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        ClassInfo child = ClassInfo.builder()
                .name("Dog")
                .qualifiedName("io.test.Dog")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .superClass("Animal")
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(parent, child))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        AnalysisResult result = AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("Animal <|-- Dog");
    }

    @Test
    @DisplayName("Should include interface implementation")
    void shouldIncludeInterfaceImplementation() {
        ClassInfo iface = ClassInfo.builder()
                .name("Runnable")
                .qualifiedName("io.test.Runnable")
                .packageName("io.test")
                .classType(ClassType.INTERFACE)
                .build();

        ClassInfo impl = ClassInfo.builder()
                .name("Task")
                .qualifiedName("io.test.Task")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .interfaces(List.of("Runnable"))
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(iface, impl))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        AnalysisResult result = AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();

        String diagram = generator.type(MermaidGenerator.DiagramType.CLASS).generate(result);

        assertThat(diagram).contains("Runnable <|.. Task");
    }

    @Test
    @DisplayName("Should support fluent type configuration")
    void shouldSupportFluentTypeConfiguration() {
        MermaidGenerator configured = generator.type(MermaidGenerator.DiagramType.FLOWCHART);

        assertThat(configured).isSameAs(generator);
    }

    private AnalysisResult createEmptyAnalysisResult() {
        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of())
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResult(ClassInfo classInfo) {
        PackageInfo pkg = PackageInfo.builder()
                .name(classInfo.getPackageName())
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }
}
