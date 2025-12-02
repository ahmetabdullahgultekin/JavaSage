package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ProjectInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link RuleEngine}.
 */
class RuleEngineTest {

    private RuleEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RuleEngine();
    }

    @Test
    @DisplayName("Should load built-in rules")
    void shouldLoadBuiltInRules() {
        assertThat(engine.getRules()).isNotEmpty();
        assertThat(engine.getRule("naming-convention")).isNotNull();
        assertThat(engine.getRule("method-length")).isNotNull();
        assertThat(engine.getRule("class-complexity")).isNotNull();
        assertThat(engine.getRule("javadoc")).isNotNull();
    }

    @Test
    @DisplayName("Should register custom rule")
    void shouldRegisterCustomRule() {
        Rule customRule = createTestRule("custom-rule", "Custom Rule");

        engine.register(customRule);

        assertThat(engine.getRule("custom-rule")).isEqualTo(customRule);
    }

    @Test
    @DisplayName("Should enable rule")
    void shouldEnableRule() {
        engine.disable("naming-convention");
        assertThat(engine.isEnabled("naming-convention")).isFalse();

        engine.enable("naming-convention");
        assertThat(engine.isEnabled("naming-convention")).isTrue();
    }

    @Test
    @DisplayName("Should disable rule")
    void shouldDisableRule() {
        assertThat(engine.isEnabled("naming-convention")).isTrue();

        engine.disable("naming-convention");
        assertThat(engine.isEnabled("naming-convention")).isFalse();
    }

    @Test
    @DisplayName("Should get active rules only")
    void shouldGetActiveRulesOnly() {
        engine.disable("naming-convention");

        List<Rule> activeRules = engine.getActiveRules();

        assertThat(activeRules).noneMatch(r -> r.getId().equals("naming-convention"));
    }

    @Test
    @DisplayName("Should analyze class and find violations")
    void shouldAnalyzeClassAndFindViolations() {
        ClassInfo classInfo = createClassInfo("badClassName", List.of("BadMethod"));

        List<Violation> violations = engine.analyze(classInfo);

        // Should find naming convention violations
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Should analyze project")
    void shouldAnalyzeProject() {
        ProjectInfo project = createTestProject();

        RuleEngine.AnalysisReport report = engine.analyze(project);

        assertThat(report.getProjectName()).isEqualTo("TestProject");
        assertThat(report.getClassesAnalyzed()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should override severity")
    void shouldOverrideSeverity() {
        engine.setSeverity("naming-convention", Rule.Severity.ERROR);

        ClassInfo classInfo = createClassInfo("badClassName", Collections.emptyList());
        List<Violation> violations = engine.analyze(classInfo);

        violations.stream()
                .filter(v -> v.getRuleId().equals("naming-convention"))
                .forEach(v -> assertThat(v.getSeverity()).isEqualTo(Rule.Severity.ERROR));
    }

    @Test
    @DisplayName("Should handle rule exceptions gracefully")
    void shouldHandleRuleExceptionsGracefully() {
        Rule failingRule = new Rule() {
            @Override public String getId() { return "failing-rule"; }
            @Override public String getName() { return "Failing Rule"; }
            @Override public String getDescription() { return "Always fails"; }
            @Override public Severity getSeverity() { return Severity.ERROR; }
            @Override public String getCategory() { return "Test"; }
            @Override public List<Violation> analyze(ClassInfo classInfo) {
                throw new RuntimeException("Intentional failure");
            }
        };

        engine.register(failingRule);
        ClassInfo classInfo = createClassInfo("TestClass", Collections.emptyList());

        // Should not throw
        List<Violation> violations = engine.analyze(classInfo);
        assertThat(violations).isNotNull();
    }

    @Test
    @DisplayName("Should return violations by severity in report")
    void shouldReturnViolationsBySeverityInReport() {
        ProjectInfo project = createTestProject();

        RuleEngine.AnalysisReport report = engine.analyze(project);

        assertThat(report.getViolationsBySeverity()).isNotNull();
    }

    @Test
    @DisplayName("Should return violations by rule in report")
    void shouldReturnViolationsByRuleInReport() {
        ProjectInfo project = createTestProject();

        RuleEngine.AnalysisReport report = engine.analyze(project);

        assertThat(report.getViolationsByRule()).isNotNull();
    }

    @Test
    @DisplayName("Should chain configuration methods")
    void shouldChainConfigurationMethods() {
        RuleEngine result = engine
                .enable("rule1")
                .disable("rule2")
                .setSeverity("rule3", Rule.Severity.ERROR);

        assertThat(result).isSameAs(engine);
    }

    private Rule createTestRule(String id, String name) {
        return new Rule() {
            @Override public String getId() { return id; }
            @Override public String getName() { return name; }
            @Override public String getDescription() { return "Test rule"; }
            @Override public Severity getSeverity() { return Severity.INFO; }
            @Override public String getCategory() { return "Test"; }
            @Override public List<Violation> analyze(ClassInfo classInfo) {
                return Collections.emptyList();
            }
        };
    }

    private ClassInfo createClassInfo(String name, List<String> methodNames) {
        List<MethodInfo> methods = methodNames.stream()
                .map(m -> MethodInfo.builder()
                        .name(m)
                        .returnType("void")
                        .modifiers(Set.of("public"))
                        .build())
                .toList();

        return ClassInfo.builder()
                .name(name)
                .fullyQualifiedName("com.test." + name)
                .modifiers(Set.of("public"))
                .methods(methods)
                .build();
    }

    private ProjectInfo createTestProject() {
        ClassInfo testClass = createClassInfo("TestClass", List.of("testMethod"));
        PackageInfo pkg = PackageInfo.builder()
                .name("com.test")
                .classes(List.of(testClass))
                .build();

        return ProjectInfo.builder()
                .name("TestProject")
                .packages(List.of(pkg))
                .build();
    }
}
