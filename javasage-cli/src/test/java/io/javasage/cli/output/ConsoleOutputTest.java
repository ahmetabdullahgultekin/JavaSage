package io.javasage.cli.output;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ConsoleOutput}.
 */
class ConsoleOutputTest {

    private ByteArrayOutputStream outStream;
    private ByteArrayOutputStream errStream;
    private ConsoleOutput output;

    @BeforeEach
    void setUp() {
        outStream = new ByteArrayOutputStream();
        errStream = new ByteArrayOutputStream();
        output = new ConsoleOutput(new PrintStream(outStream), new PrintStream(errStream), false, false);
    }

    @Test
    @DisplayName("Should print message with println")
    void shouldPrintMessageWithPrintln() {
        output.println("Hello World");

        assertThat(outStream.toString()).contains("Hello World");
    }

    @Test
    @DisplayName("Should print formatted message with printf")
    void shouldPrintFormattedMessageWithPrintf() {
        output.printf("Count: %d%n", 42);

        assertThat(outStream.toString()).contains("Count: 42");
    }

    @Test
    @DisplayName("Should print info message with prefix")
    void shouldPrintInfoMessageWithPrefix() {
        output.info("Information message");

        String result = outStream.toString();
        assertThat(result).contains("Information message");
    }

    @Test
    @DisplayName("Should print success message with prefix")
    void shouldPrintSuccessMessageWithPrefix() {
        output.success("Operation completed");

        String result = outStream.toString();
        assertThat(result).contains("Operation completed");
    }

    @Test
    @DisplayName("Should print warning message with prefix")
    void shouldPrintWarningMessageWithPrefix() {
        output.warn("Warning message");

        String result = outStream.toString();
        assertThat(result).contains("Warning message");
    }

    @Test
    @DisplayName("Should print error message to stderr")
    void shouldPrintErrorMessageToStderr() {
        output.error("Error occurred");

        String result = errStream.toString();
        assertThat(result).contains("Error occurred");
    }

    @Test
    @DisplayName("Should not print debug in non-verbose mode")
    void shouldNotPrintDebugInNonVerboseMode() {
        output.debug("Debug message");

        assertThat(outStream.toString()).isEmpty();
    }

    @Test
    @DisplayName("Should print debug in verbose mode")
    void shouldPrintDebugInVerboseMode() {
        ConsoleOutput verboseOutput = new ConsoleOutput(
                new PrintStream(outStream), new PrintStream(errStream), false, true);

        verboseOutput.debug("Debug message");

        assertThat(outStream.toString()).contains("Debug message");
    }

    @Test
    @DisplayName("Should print header with separator")
    void shouldPrintHeaderWithSeparator() {
        output.header("Title");

        String result = outStream.toString();
        assertThat(result).contains("Title");
        assertThat(result).contains("─");
    }

    @Test
    @DisplayName("Should print section with arrow")
    void shouldPrintSectionWithArrow() {
        output.section("Section Name");

        String result = outStream.toString();
        assertThat(result).contains("Section Name");
    }

    @Test
    @DisplayName("Should print blank line")
    void shouldPrintBlankLine() {
        output.blank();

        assertThat(outStream.toString()).isEqualTo(System.lineSeparator());
    }

    @Test
    @DisplayName("Should print horizontal rule")
    void shouldPrintHorizontalRule() {
        output.rule(20);

        String result = outStream.toString();
        assertThat(result).contains("─".repeat(20));
    }

    @Test
    @DisplayName("Should print key-value pair")
    void shouldPrintKeyValuePair() {
        output.keyValue("Name", "Value");

        String result = outStream.toString();
        assertThat(result).contains("Name");
        assertThat(result).contains("Value");
    }

    @Test
    @DisplayName("Should print list item with bullet")
    void shouldPrintListItemWithBullet() {
        output.listItem("List item");

        String result = outStream.toString();
        assertThat(result).contains("•");
        assertThat(result).contains("List item");
    }

    @Test
    @DisplayName("Should print numbered item")
    void shouldPrintNumberedItem() {
        output.numberedItem(1, "First item");

        String result = outStream.toString();
        assertThat(result).contains("1.");
        assertThat(result).contains("First item");
    }

    @Test
    @DisplayName("Should print code block")
    void shouldPrintCodeBlock() {
        output.code("System.out.println(\"Hello\");");

        String result = outStream.toString();
        assertThat(result).contains("```");
        assertThat(result).contains("System.out.println");
    }

    @Test
    @DisplayName("Should not apply color when disabled")
    void shouldNotApplyColorWhenDisabled() {
        String result = output.color(ConsoleOutput.RED, "text");

        assertThat(result).isEqualTo("text");
        assertThat(result).doesNotContain("\u001B");
    }

    @Test
    @DisplayName("Should apply color when enabled")
    void shouldApplyColorWhenEnabled() {
        ConsoleOutput colorOutput = new ConsoleOutput(
                new PrintStream(outStream), new PrintStream(errStream), true, false);

        String result = colorOutput.color(ConsoleOutput.RED, "text");

        assertThat(result).contains("\u001B[31m");
        assertThat(result).contains("text");
        assertThat(result).contains(ConsoleOutput.RESET);
    }

    @Test
    @DisplayName("Should report colors enabled status")
    void shouldReportColorsEnabledStatus() {
        assertThat(output.isColorsEnabled()).isFalse();

        ConsoleOutput colorOutput = new ConsoleOutput(
                new PrintStream(outStream), new PrintStream(errStream), true, false);
        assertThat(colorOutput.isColorsEnabled()).isTrue();
    }

    @Test
    @DisplayName("Should report verbose status")
    void shouldReportVerboseStatus() {
        assertThat(output.isVerbose()).isFalse();

        ConsoleOutput verboseOutput = new ConsoleOutput(
                new PrintStream(outStream), new PrintStream(errStream), false, true);
        assertThat(verboseOutput.isVerbose()).isTrue();
    }

    @Test
    @DisplayName("Should create verbose copy with withVerbose")
    void shouldCreateVerboseCopyWithWithVerbose() {
        ConsoleOutput verboseOutput = output.withVerbose();

        assertThat(verboseOutput.isVerbose()).isTrue();
        assertThat(verboseOutput.isColorsEnabled()).isFalse();
    }

    @Test
    @DisplayName("Should create no-color copy with withNoColor")
    void shouldCreateNoColorCopyWithWithNoColor() {
        ConsoleOutput colorOutput = new ConsoleOutput(
                new PrintStream(outStream), new PrintStream(errStream), true, false);

        ConsoleOutput noColorOutput = colorOutput.withNoColor();

        assertThat(noColorOutput.isColorsEnabled()).isFalse();
    }

    @Test
    @DisplayName("Should have correct ANSI color codes")
    void shouldHaveCorrectAnsiColorCodes() {
        assertThat(ConsoleOutput.RESET).isEqualTo("\u001B[0m");
        assertThat(ConsoleOutput.RED).isEqualTo("\u001B[31m");
        assertThat(ConsoleOutput.GREEN).isEqualTo("\u001B[32m");
        assertThat(ConsoleOutput.YELLOW).isEqualTo("\u001B[33m");
        assertThat(ConsoleOutput.BLUE).isEqualTo("\u001B[34m");
        assertThat(ConsoleOutput.CYAN).isEqualTo("\u001B[36m");
        assertThat(ConsoleOutput.BOLD).isEqualTo("\u001B[1m");
    }
}
