package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link NamingConventionRule}.
 */
class NamingConventionRuleTest {

    private NamingConventionRule rule;

    @BeforeEach
    void setUp() {
        rule = new NamingConventionRule();
    }

    @Test
    @DisplayName("Should have correct rule metadata")
    void shouldHaveCorrectRuleMetadata() {
        assertThat(rule.getId()).isEqualTo("naming-convention");
        assertThat(rule.getName()).isEqualTo("Naming Convention");
        assertThat(rule.getCategory()).isEqualTo("Style");
        assertThat(rule.getSeverity()).isEqualTo(Rule.Severity.WARNING);
    }

    @Test
    @DisplayName("Should accept PascalCase class names")
    void shouldAcceptPascalCaseClassNames() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("MyClass")
                .fullyQualifiedName("com.test.MyClass")
                .modifiers(Set.of("public"))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).noneMatch(v -> v.getMessage().contains("Class name"));
    }

    @Test
    @DisplayName("Should reject lowercase class names")
    void shouldRejectLowercaseClassNames() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("myclass")
                .fullyQualifiedName("com.test.myclass")
                .modifiers(Set.of("public"))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).anyMatch(v -> v.getMessage().contains("Class name") &&
                                             v.getMessage().contains("PascalCase"));
    }

    @Test
    @DisplayName("Should accept camelCase method names")
    void shouldAcceptCamelCaseMethodNames() {
        MethodInfo method = MethodInfo.builder()
                .name("doSomething")
                .returnType("void")
                .modifiers(Set.of("public"))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .fullyQualifiedName("com.test.TestClass")
                .modifiers(Set.of("public"))
                .methods(List.of(method))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).noneMatch(v -> v.getMessage().contains("Method name"));
    }

    @Test
    @DisplayName("Should reject PascalCase method names")
    void shouldRejectPascalCaseMethodNames() {
        MethodInfo method = MethodInfo.builder()
                .name("DoSomething")
                .returnType("void")
                .modifiers(Set.of("public"))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .fullyQualifiedName("com.test.TestClass")
                .modifiers(Set.of("public"))
                .methods(List.of(method))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).anyMatch(v -> v.getMessage().contains("Method name") &&
                                             v.getMessage().contains("camelCase"));
    }

    @Test
    @DisplayName("Should accept camelCase field names")
    void shouldAcceptCamelCaseFieldNames() {
        FieldInfo field = FieldInfo.builder()
                .name("myField")
                .type("String")
                .modifiers(Set.of("private"))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .fullyQualifiedName("com.test.TestClass")
                .modifiers(Set.of("public"))
                .fields(List.of(field))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).noneMatch(v -> v.getMessage().contains("Field name"));
    }

    @Test
    @DisplayName("Should accept UPPER_SNAKE_CASE constants")
    void shouldAcceptUpperSnakeCaseConstants() {
        FieldInfo field = FieldInfo.builder()
                .name("MAX_SIZE")
                .type("int")
                .modifiers(Set.of("public", "static", "final"))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .fullyQualifiedName("com.test.TestClass")
                .modifiers(Set.of("public"))
                .fields(List.of(field))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).noneMatch(v -> v.getMessage().contains("Constant"));
    }

    @Test
    @DisplayName("Should reject camelCase constants")
    void shouldRejectCamelCaseConstants() {
        FieldInfo field = FieldInfo.builder()
                .name("maxSize")
                .type("int")
                .modifiers(Set.of("public", "static", "final"))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .fullyQualifiedName("com.test.TestClass")
                .modifiers(Set.of("public"))
                .fields(List.of(field))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations).anyMatch(v -> v.getMessage().contains("Constant") &&
                                             v.getMessage().contains("UPPER_SNAKE_CASE"));
    }

    @Test
    @DisplayName("Should include suggestion in violations")
    void shouldIncludeSuggestionInViolations() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("badname")
                .fullyQualifiedName("com.test.badname")
                .modifiers(Set.of("public"))
                .build();

        List<Violation> violations = rule.analyze(classInfo);

        assertThat(violations)
                .filteredOn(v -> v.getMessage().contains("Class name"))
                .allMatch(v -> v.getSuggestion() != null);
    }
}
