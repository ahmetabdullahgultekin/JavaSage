package io.javasage.core.rule;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link Violation}.
 */
class ViolationTest {

    @Test
    @DisplayName("Should create violation with builder")
    void shouldCreateViolationWithBuilder() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .location("com.test.TestClass")
                .line(42)
                .severity(Rule.Severity.WARNING)
                .suggestion("Fix it")
                .build();

        assertThat(violation.getRuleId()).isEqualTo("test-rule");
        assertThat(violation.getMessage()).isEqualTo("Test message");
        assertThat(violation.getLocation()).isEqualTo("com.test.TestClass");
        assertThat(violation.getLine()).isEqualTo(42);
        assertThat(violation.getSeverity()).isEqualTo(Rule.Severity.WARNING);
        assertThat(violation.getSuggestion()).isEqualTo("Fix it");
    }

    @Test
    @DisplayName("Should require ruleId")
    void shouldRequireRuleId() {
        assertThatThrownBy(() -> Violation.builder()
                .message("Test message")
                .severity(Rule.Severity.WARNING)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ruleId");
    }

    @Test
    @DisplayName("Should require message")
    void shouldRequireMessage() {
        assertThatThrownBy(() -> Violation.builder()
                .ruleId("test-rule")
                .severity(Rule.Severity.WARNING)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("message");
    }

    @Test
    @DisplayName("Should require severity")
    void shouldRequireSeverity() {
        assertThatThrownBy(() -> Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .severity(null)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("severity");
    }

    @Test
    @DisplayName("Should have default severity of WARNING")
    void shouldHaveDefaultSeverityOfWarning() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .build();

        assertThat(violation.getSeverity()).isEqualTo(Rule.Severity.WARNING);
    }

    @Test
    @DisplayName("Should allow null location")
    void shouldAllowNullLocation() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .build();

        assertThat(violation.getLocation()).isNull();
    }

    @Test
    @DisplayName("Should allow zero line number")
    void shouldAllowZeroLineNumber() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .build();

        assertThat(violation.getLine()).isZero();
    }

    @Test
    @DisplayName("Should format toString with location and line")
    void shouldFormatToStringWithLocationAndLine() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .location("TestClass")
                .line(10)
                .severity(Rule.Severity.ERROR)
                .build();

        String result = violation.toString();

        assertThat(result).contains("[ERROR]");
        assertThat(result).contains("test-rule");
        assertThat(result).contains("Test message");
        assertThat(result).contains("TestClass:10");
    }

    @Test
    @DisplayName("Should format toString without line when zero")
    void shouldFormatToStringWithoutLineWhenZero() {
        Violation violation = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .location("TestClass")
                .severity(Rule.Severity.WARNING)
                .build();

        String result = violation.toString();

        assertThat(result).contains("TestClass");
        assertThat(result).doesNotContain(":0");
    }

    @Test
    @DisplayName("Should implement equals and hashCode")
    void shouldImplementEqualsAndHashCode() {
        Violation v1 = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .location("TestClass")
                .line(10)
                .build();

        Violation v2 = Violation.builder()
                .ruleId("test-rule")
                .message("Test message")
                .location("TestClass")
                .line(10)
                .build();

        Violation v3 = Violation.builder()
                .ruleId("other-rule")
                .message("Test message")
                .location("TestClass")
                .line(10)
                .build();

        assertThat(v1).isEqualTo(v2);
        assertThat(v1.hashCode()).isEqualTo(v2.hashCode());
        assertThat(v1).isNotEqualTo(v3);
    }
}
