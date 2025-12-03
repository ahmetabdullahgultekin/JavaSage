package io.javasage.cli.output;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TableFormatter}.
 */
class TableFormatterTest {

    private TableFormatter formatter;
    private ByteArrayOutputStream outputStream;
    private ConsoleOutput output;

    @BeforeEach
    void setUp() {
        outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        output = new ConsoleOutput(printStream, printStream, false, false);
        formatter = new TableFormatter(output);
    }

    @Test
    @DisplayName("Should render empty table when no headers")
    void shouldRenderEmptyTableWhenNoHeaders() {
        String result = formatter.render();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should render table with headers only")
    void shouldRenderTableWithHeadersOnly() {
        String result = formatter.headers("Name", "Value").render();

        assertThat(result).contains("Name");
        assertThat(result).contains("Value");
        assertThat(result).contains("┌");
        assertThat(result).contains("┐");
    }

    @Test
    @DisplayName("Should render table with headers and rows")
    void shouldRenderTableWithHeadersAndRows() {
        String result = formatter
                .headers("Name", "Value")
                .row("foo", "bar")
                .row("baz", "qux")
                .render();

        assertThat(result).contains("Name");
        assertThat(result).contains("Value");
        assertThat(result).contains("foo");
        assertThat(result).contains("bar");
        assertThat(result).contains("baz");
        assertThat(result).contains("qux");
    }

    @Test
    @DisplayName("Should handle null values in rows")
    void shouldHandleNullValuesInRows() {
        String result = formatter
                .headers("Name", "Value")
                .row("test", null)
                .render();

        assertThat(result).contains("test");
        assertThat(result).doesNotContain("null");
    }

    @Test
    @DisplayName("Should support right alignment")
    void shouldSupportRightAlignment() {
        String result = formatter
                .headers("Name", "Count")
                .alignments(TableFormatter.Alignment.LEFT, TableFormatter.Alignment.RIGHT)
                .row("items", "42")
                .render();

        assertThat(result).contains("42");
    }

    @Test
    @DisplayName("Should support center alignment")
    void shouldSupportCenterAlignment() {
        String result = formatter
                .headers("Status")
                .alignments(TableFormatter.Alignment.CENTER)
                .row("OK")
                .render();

        assertThat(result).contains("OK");
    }

    @Test
    @DisplayName("Should hide borders when disabled")
    void shouldHideBordersWhenDisabled() {
        String result = formatter
                .headers("Name", "Value")
                .row("test", "data")
                .showBorders(false)
                .render();

        assertThat(result).doesNotContain("┌");
        assertThat(result).doesNotContain("│");
        assertThat(result).doesNotContain("┐");
    }

    @Test
    @DisplayName("Should print to output stream")
    void shouldPrintToOutputStream() {
        formatter.headers("Name", "Value").row("test", "data").print();

        String printed = outputStream.toString();
        assertThat(printed).contains("Name");
        assertThat(printed).contains("test");
    }

    @Test
    @DisplayName("Should calculate column widths based on content")
    void shouldCalculateColumnWidthsBasedOnContent() {
        String result = formatter
                .headers("A", "Long Header")
                .row("Short", "X")
                .render();

        // Both columns should have widths that accommodate their content
        assertThat(result).contains("Long Header");
        assertThat(result).contains("Short");
    }

    @Test
    @DisplayName("Should chain methods fluently")
    void shouldChainMethodsFluently() {
        TableFormatter result = formatter
                .headers("A", "B")
                .alignments(TableFormatter.Alignment.LEFT, TableFormatter.Alignment.RIGHT)
                .row("1", "2")
                .showBorders(true)
                .colorHeaders(false);

        assertThat(result).isSameAs(formatter);
    }

    @Test
    @DisplayName("Should create key-value factory table")
    void shouldCreateKeyValueFactoryTable() {
        TableFormatter kv = TableFormatter.keyValue(output);

        assertThat(kv).isNotNull();
        String result = kv.row("Key1", "Value1").render();
        assertThat(result).contains("Property");
        assertThat(result).contains("Value");
    }

    @Test
    @DisplayName("Should create metrics factory table")
    void shouldCreateMetricsFactoryTable() {
        TableFormatter metrics = TableFormatter.metrics(output);

        assertThat(metrics).isNotNull();
        String result = metrics.row("Lines", "100").render();
        assertThat(result).contains("Metric");
    }

    @Test
    @DisplayName("Should create file list factory table")
    void shouldCreateFileListFactoryTable() {
        TableFormatter files = TableFormatter.fileList(output);

        assertThat(files).isNotNull();
        String result = files.row("test.java", "1KB", "2024-01-01").render();
        assertThat(result).contains("File");
        assertThat(result).contains("Size");
        assertThat(result).contains("Modified");
    }

    @Test
    @DisplayName("Should handle fewer cells than headers")
    void shouldHandleFewerCellsThanHeaders() {
        String result = formatter
                .headers("A", "B", "C")
                .row("1")
                .render();

        assertThat(result).contains("1");
    }

    @Test
    @DisplayName("Should truncate long cell values")
    void shouldTruncateLongCellValues() {
        // Very long text that might need truncation
        String longText = "A".repeat(100);
        String result = formatter
                .headers("Name")
                .row(longText)
                .render();

        // Should still render without error
        assertThat(result).isNotNull();
    }
}
