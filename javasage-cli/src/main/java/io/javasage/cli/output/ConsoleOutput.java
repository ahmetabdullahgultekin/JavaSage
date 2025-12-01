package io.javasage.cli.output;

import java.io.PrintStream;

/**
 * Utility for formatted console output.
 *
 * <p>Provides consistent formatting for CLI output including
 * colors, tables, progress indicators, and structured messages.
 *
 * @since 1.0.0
 */
public class ConsoleOutput {

    // ANSI color codes
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";

    private final PrintStream out;
    private final PrintStream err;
    private final boolean colorsEnabled;
    private final boolean verbose;

    /**
     * Creates a ConsoleOutput with default streams.
     */
    public ConsoleOutput() {
        this(System.out, System.err, detectColorSupport(), false);
    }

    /**
     * Creates a ConsoleOutput with custom settings.
     *
     * @param out           the output stream
     * @param err           the error stream
     * @param colorsEnabled whether to use ANSI colors
     * @param verbose       whether to show verbose output
     */
    public ConsoleOutput(PrintStream out, PrintStream err, boolean colorsEnabled, boolean verbose) {
        this.out = out;
        this.err = err;
        this.colorsEnabled = colorsEnabled;
        this.verbose = verbose;
    }

    /**
     * Prints a message.
     *
     * @param message the message
     */
    public void println(String message) {
        out.println(message);
    }

    /**
     * Prints a formatted message.
     *
     * @param format the format string
     * @param args   the format arguments
     */
    public void printf(String format, Object... args) {
        out.printf(format, args);
    }

    /**
     * Prints an info message.
     *
     * @param message the message
     */
    public void info(String message) {
        out.println(color(BLUE, "ℹ ") + message);
    }

    /**
     * Prints a success message.
     *
     * @param message the message
     */
    public void success(String message) {
        out.println(color(GREEN, "✓ ") + message);
    }

    /**
     * Prints a warning message.
     *
     * @param message the message
     */
    public void warn(String message) {
        out.println(color(YELLOW, "⚠ ") + message);
    }

    /**
     * Prints an error message.
     *
     * @param message the message
     */
    public void error(String message) {
        err.println(color(RED, "✗ ") + message);
    }

    /**
     * Prints a debug message (only in verbose mode).
     *
     * @param message the message
     */
    public void debug(String message) {
        if (verbose) {
            out.println(color(DIM, "  " + message));
        }
    }

    /**
     * Prints a header.
     *
     * @param title the header title
     */
    public void header(String title) {
        out.println();
        out.println(color(BOLD, title));
        out.println(color(DIM, "─".repeat(title.length())));
    }

    /**
     * Prints a section header.
     *
     * @param title the section title
     */
    public void section(String title) {
        out.println();
        out.println(color(CYAN, "▶ " + title));
    }

    /**
     * Prints a blank line.
     */
    public void blank() {
        out.println();
    }

    /**
     * Prints a horizontal rule.
     *
     * @param width the rule width
     */
    public void rule(int width) {
        out.println(color(DIM, "─".repeat(width)));
    }

    /**
     * Prints a key-value pair.
     *
     * @param key   the key
     * @param value the value
     */
    public void keyValue(String key, Object value) {
        out.printf("  %s: %s%n", color(DIM, key), value);
    }

    /**
     * Prints a list item.
     *
     * @param item the item text
     */
    public void listItem(String item) {
        out.println("  • " + item);
    }

    /**
     * Prints a numbered list item.
     *
     * @param number the item number
     * @param item   the item text
     */
    public void numberedItem(int number, String item) {
        out.printf("  %d. %s%n", number, item);
    }

    /**
     * Prints a code block.
     *
     * @param code the code
     */
    public void code(String code) {
        out.println(color(DIM, "```"));
        out.println(code);
        out.println(color(DIM, "```"));
    }

    /**
     * Applies color to text if colors are enabled.
     *
     * @param colorCode the ANSI color code
     * @param text      the text
     * @return the colored text
     */
    public String color(String colorCode, String text) {
        if (colorsEnabled) {
            return colorCode + text + RESET;
        }
        return text;
    }

    /**
     * Checks if colors are enabled.
     *
     * @return true if colors are enabled
     */
    public boolean isColorsEnabled() {
        return colorsEnabled;
    }

    /**
     * Checks if verbose mode is enabled.
     *
     * @return true if verbose
     */
    public boolean isVerbose() {
        return verbose;
    }

    /**
     * Creates a new ConsoleOutput with verbose enabled.
     *
     * @return a verbose console output
     */
    public ConsoleOutput withVerbose() {
        return new ConsoleOutput(out, err, colorsEnabled, true);
    }

    /**
     * Creates a new ConsoleOutput with colors disabled.
     *
     * @return a no-color console output
     */
    public ConsoleOutput withNoColor() {
        return new ConsoleOutput(out, err, false, verbose);
    }

    private static boolean detectColorSupport() {
        // Check for NO_COLOR environment variable
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }

        // Check for TERM environment variable
        String term = System.getenv("TERM");
        if (term == null || term.equals("dumb")) {
            return false;
        }

        // Check if we're in a TTY
        return System.console() != null;
    }
}
