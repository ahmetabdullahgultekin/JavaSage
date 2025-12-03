package io.javasage.core.parser;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link JavaSourceParser}.
 */
class JavaSourceParserTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should parse simple class")
    void shouldParseSimpleClass() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                public class SimpleClass {
                    private String name;

                    public String getName() {
                        return name;
                    }
                }
                """, "io/test/SimpleClass.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        assertThat(result.getClasses()).hasSize(1);
        ClassInfo classInfo = result.getClasses().get(0);
        assertThat(classInfo.getName()).isEqualTo("SimpleClass");
        assertThat(classInfo.getPackageName()).isEqualTo("io.test");
        assertThat(classInfo.getFields()).hasSize(1);
        assertThat(classInfo.getMethods()).hasSize(1);
    }

    @Test
    @DisplayName("Should parse interface")
    void shouldParseInterface() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                public interface TestInterface {
                    void doSomething();
                    String getValue();
                }
                """, "io/test/TestInterface.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        assertThat(result.getClasses()).hasSize(1);
        ClassInfo classInfo = result.getClasses().get(0);
        assertThat(classInfo.isInterface()).isTrue();
        assertThat(classInfo.getMethods()).hasSize(2);
    }

    @Test
    @DisplayName("Should parse enum")
    void shouldParseEnum() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                public enum Status {
                    ACTIVE,
                    INACTIVE,
                    PENDING
                }
                """, "io/test/Status.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        assertThat(result.getClasses()).hasSize(1);
        ClassInfo classInfo = result.getClasses().get(0);
        assertThat(classInfo.isEnum()).isTrue();
    }

    @Test
    @DisplayName("Should parse class with constructor")
    void shouldParseClassWithConstructor() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                public class WithConstructor {
                    private final String value;

                    public WithConstructor(String value) {
                        this.value = value;
                    }
                }
                """, "io/test/WithConstructor.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        ClassInfo classInfo = result.getClasses().get(0);
        assertThat(classInfo.getConstructors()).hasSize(1);
        assertThat(classInfo.getConstructors().get(0).getParameters()).hasSize(1);
    }

    @Test
    @DisplayName("Should parse method with annotations")
    void shouldParseMethodWithAnnotations() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                public class Annotated {
                    @Override
                    @Deprecated
                    public String toString() {
                        return "Annotated";
                    }
                }
                """, "io/test/Annotated.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        ClassInfo classInfo = result.getClasses().get(0);
        MethodInfo method = classInfo.getMethods().get(0);
        assertThat(method.getAnnotations()).contains("@Override", "@Deprecated");
    }

    @Test
    @DisplayName("Should parse Javadoc comments")
    void shouldParseJavadocComments() throws IOException {
        Path sourceDir = createTestSource("""
                package io.test;

                /**
                 * This is a documented class.
                 */
                public class Documented {
                    /**
                     * Gets the value.
                     * @return the value
                     */
                    public String getValue() {
                        return "value";
                    }
                }
                """, "io/test/Documented.java");

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        ClassInfo classInfo = result.getClasses().get(0);
        assertThat(classInfo.getJavadoc()).contains("documented class");
        assertThat(classInfo.getMethods().get(0).getJavadoc()).contains("Gets the value");
    }

    @Test
    @DisplayName("Should handle multiple classes in project")
    void shouldHandleMultipleClassesInProject() throws IOException {
        Path sourceDir = tempDir.resolve("src");
        Files.createDirectories(sourceDir.resolve("io/test"));

        Files.writeString(sourceDir.resolve("io/test/ClassA.java"), """
                package io.test;
                public class ClassA {}
                """);
        Files.writeString(sourceDir.resolve("io/test/ClassB.java"), """
                package io.test;
                public class ClassB extends ClassA {}
                """);

        JavaSourceParser parser = new JavaSourceParser();
        AnalysisResult result = parser.analyze(sourceDir);

        assertThat(result.getClasses()).hasSize(2);
        assertThat(result.getProject().getTotalClassCount()).isEqualTo(2);
    }

    private Path createTestSource(String content, String relativePath) throws IOException {
        Path sourceDir = tempDir.resolve("src");
        Path filePath = sourceDir.resolve(relativePath);
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, content);
        return sourceDir;
    }
}
