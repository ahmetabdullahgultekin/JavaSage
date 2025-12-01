package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CodeMetrics}.
 */
class CodeMetricsTest {

    @Test
    @DisplayName("Should build CodeMetrics with all properties")
    void shouldBuildCodeMetricsWithAllProperties() {
        CodeMetrics metrics = CodeMetrics.builder()
                .totalClasses(10)
                .totalInterfaces(5)
                .totalEnums(3)
                .totalRecords(2)
                .totalMethods(100)
                .totalFields(50)
                .totalLinesOfCode(5000)
                .totalCommentLines(1000)
                .averageMethodsPerClass(5.0)
                .averageFieldsPerClass(2.5)
                .commentRatio(0.2)
                .build();

        assertThat(metrics.getTotalClasses()).isEqualTo(10);
        assertThat(metrics.getTotalInterfaces()).isEqualTo(5);
        assertThat(metrics.getTotalEnums()).isEqualTo(3);
        assertThat(metrics.getTotalRecords()).isEqualTo(2);
        assertThat(metrics.getTotalMethods()).isEqualTo(100);
        assertThat(metrics.getTotalFields()).isEqualTo(50);
        assertThat(metrics.getTotalLinesOfCode()).isEqualTo(5000);
        assertThat(metrics.getTotalCommentLines()).isEqualTo(1000);
        assertThat(metrics.getAverageMethodsPerClass()).isEqualTo(5.0);
        assertThat(metrics.getAverageFieldsPerClass()).isEqualTo(2.5);
        assertThat(metrics.getCommentRatio()).isEqualTo(0.2);
    }

    @Test
    @DisplayName("Should calculate total types correctly")
    void shouldCalculateTotalTypesCorrectly() {
        CodeMetrics metrics = CodeMetrics.builder()
                .totalClasses(10)
                .totalInterfaces(5)
                .totalEnums(3)
                .totalRecords(2)
                .build();

        assertThat(metrics.getTotalTypes()).isEqualTo(20);
    }

    @Test
    @DisplayName("Should handle zero values")
    void shouldHandleZeroValues() {
        CodeMetrics metrics = CodeMetrics.builder().build();

        assertThat(metrics.getTotalClasses()).isZero();
        assertThat(metrics.getTotalInterfaces()).isZero();
        assertThat(metrics.getTotalEnums()).isZero();
        assertThat(metrics.getTotalRecords()).isZero();
        assertThat(metrics.getTotalMethods()).isZero();
        assertThat(metrics.getTotalFields()).isZero();
        assertThat(metrics.getTotalLinesOfCode()).isZero();
        assertThat(metrics.getTotalTypes()).isZero();
    }

    @Test
    @DisplayName("Should format toString correctly")
    void shouldFormatToStringCorrectly() {
        CodeMetrics metrics = CodeMetrics.builder()
                .totalClasses(10)
                .totalInterfaces(5)
                .totalMethods(100)
                .totalLinesOfCode(5000)
                .build();

        String str = metrics.toString();
        assertThat(str).contains("15 types");
        assertThat(str).contains("100 methods");
        assertThat(str).contains("5000 LOC");
    }

    @Test
    @DisplayName("Should build incrementally")
    void shouldBuildIncrementally() {
        CodeMetrics.Builder builder = CodeMetrics.builder();

        builder.totalClasses(5);
        builder.totalInterfaces(3);
        builder.totalMethods(50);

        CodeMetrics metrics = builder.build();

        assertThat(metrics.getTotalClasses()).isEqualTo(5);
        assertThat(metrics.getTotalInterfaces()).isEqualTo(3);
        assertThat(metrics.getTotalMethods()).isEqualTo(50);
    }

    @Test
    @DisplayName("Should handle large numbers")
    void shouldHandleLargeNumbers() {
        CodeMetrics metrics = CodeMetrics.builder()
                .totalClasses(10000)
                .totalMethods(500000)
                .totalLinesOfCode(5000000)
                .build();

        assertThat(metrics.getTotalClasses()).isEqualTo(10000);
        assertThat(metrics.getTotalMethods()).isEqualTo(500000);
        assertThat(metrics.getTotalLinesOfCode()).isEqualTo(5000000);
    }

    @Test
    @DisplayName("Should handle decimal averages")
    void shouldHandleDecimalAverages() {
        CodeMetrics metrics = CodeMetrics.builder()
                .averageMethodsPerClass(7.5)
                .averageFieldsPerClass(3.33)
                .commentRatio(0.15)
                .build();

        assertThat(metrics.getAverageMethodsPerClass()).isEqualTo(7.5);
        assertThat(metrics.getAverageFieldsPerClass()).isEqualTo(3.33);
        assertThat(metrics.getCommentRatio()).isEqualTo(0.15);
    }
}
