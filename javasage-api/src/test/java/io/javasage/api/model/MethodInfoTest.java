package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MethodInfo}.
 */
class MethodInfoTest {

    @Test
    @DisplayName("Should build MethodInfo with all properties")
    void shouldBuildMethodInfoWithAllProperties() {
        MethodInfo methodInfo = MethodInfo.builder()
                .name("testMethod")
                .returnType("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of(
                        new ParameterInfo("param1", "String", List.of(), false),
                        new ParameterInfo("param2", "int", List.of(), false)
                ))
                .thrownExceptions(List.of("IOException"))
                .build();

        assertThat(methodInfo.getName()).isEqualTo("testMethod");
        assertThat(methodInfo.getReturnType()).isEqualTo("String");
        assertThat(methodInfo.getParameters()).hasSize(2);
        assertThat(methodInfo.getThrownExceptions()).containsExactly("IOException");
    }

    @Test
    @DisplayName("Should generate correct method signature")
    void shouldGenerateCorrectMethodSignature() {
        MethodInfo methodInfo = MethodInfo.builder()
                .name("process")
                .returnType("void")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of(
                        new ParameterInfo("input", "String", List.of(), false)
                ))
                .build();

        String signature = methodInfo.getSignature();
        assertThat(signature).contains("public");
        assertThat(signature).contains("void");
        assertThat(signature).contains("process");
        assertThat(signature).contains("String input");
    }

    @Test
    @DisplayName("Should identify static method correctly")
    void shouldIdentifyStaticMethodCorrectly() {
        MethodInfo staticMethod = MethodInfo.builder()
                .name("staticMethod")
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.STATIC))
                .build();

        assertThat(staticMethod.isStatic()).isTrue();
    }

    @Test
    @DisplayName("Should identify constructor correctly")
    void shouldIdentifyConstructorCorrectly() {
        MethodInfo constructor = MethodInfo.builder()
                .name("TestClass")
                .constructor(true)
                .build();

        assertThat(constructor.isConstructor()).isTrue();
    }

    @Test
    @DisplayName("Should handle varargs parameter")
    void shouldHandleVarargsParameter() {
        ParameterInfo varargParam = new ParameterInfo("args", "String...", List.of(), true);

        MethodInfo methodInfo = MethodInfo.builder()
                .name("varargMethod")
                .parameters(List.of(varargParam))
                .build();

        assertThat(methodInfo.getParameters().get(0).isVarArgs()).isTrue();
    }
}
