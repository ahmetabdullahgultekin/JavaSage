package io.javasage.cli.output;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Formats data as ASCII tables for CLI output.
 *
 * <p>Supports column alignment, dynamic width calculation,
 * and optional color support for headers.
 *
 * @since 1.0.0
 */
public class TableFormatter {

    /**
     * Column alignment options.
     */
    public enum Alignment {
        LEFT, CENTER, RIGHT
    }

    private final List<String> headers;
    private final List<List<String>> rows;
    private final List<Alignment> alignments;
    private final ConsoleOutput output;
    private boolean showBorders;
    private boolean colorHeaders;

    /**
     * Creates a TableFormatter with default output.
     */
    public TableFormatter() {
        this(new ConsoleOutput());
    }

    /**
     * Creates a TableFormatter with custom output.
     *
     * @param output the console output
     */
    public TableFormatter(ConsoleOutput output) {
        this.headers = new ArrayList<>();
        this.rows = new ArrayList<>();
        this.alignments = new ArrayList<>();
        this.output = output;
        this.showBorders = true;
        this.colorHeaders = true;
    }

    /**
     * Sets the table headers.
     *
     * @param headers the column headers
     * @return this formatter for chaining
     */
    public TableFormatter headers(String... headers) {
        this.headers.clear();
        this.headers.addAll(Arrays.asList(headers));

        // Default alignments
        alignments.clear();
        for (int i = 0; i < headers.length; i++) {
            alignments.add(Alignment.LEFT);
        }

        return this;
    }

    /**
     * Sets column alignments.
     *
     * @param alignments the alignments for each column
     * @return this formatter for chaining
     */
    public TableFormatter alignments(Alignment... alignments) {
        this.alignments.clear();
        this.alignments.addAll(Arrays.asList(alignments));
        return this;
    }

    /**
     * Adds a data row.
     *
     * @param cells the cell values
     * @return this formatter for chaining
     */
    public TableFormatter row(Object... cells) {
        List<String> row = new ArrayList<>();
        for (Object cell : cells) {
            row.add(cell != null ? cell.toString() : "");
        }
        rows.add(row);
        return this;
    }

    /**
     * Sets whether to show borders.
     *
     * @param show true to show borders
     * @return this formatter for chaining
     */
    public TableFormatter showBorders(boolean show) {
        this.showBorders = show;
        return this;
    }

    /**
     * Sets whether to color headers.
     *
     * @param color true to color headers
     * @return this formatter for chaining
     */
    public TableFormatter colorHeaders(boolean color) {
        this.colorHeaders = color;
        return this;
    }

    /**
     * Renders the table and prints to output.
     */
    public void print() {
        output.println(render());
    }

    /**
     * Renders the table to a string.
     *
     * @return the formatted table
     */
    public String render() {
        if (headers.isEmpty()) {
            return "";
        }

        int[] widths = calculateColumnWidths();
        StringBuilder sb = new StringBuilder();

        if (showBorders) {
            sb.append(renderBorderLine(widths, "┌", "┬", "┐")).append("\n");
        }

        // Headers
        sb.append(renderRow(headers, widths, true)).append("\n");

        if (showBorders) {
            sb.append(renderBorderLine(widths, "├", "┼", "┤")).append("\n");
        } else {
            sb.append(renderSeparator(widths)).append("\n");
        }

        // Data rows
        for (List<String> row : rows) {
            sb.append(renderRow(row, widths, false)).append("\n");
        }

        if (showBorders) {
            sb.append(renderBorderLine(widths, "└", "┴", "┘"));
        }

        return sb.toString();
    }

    private int[] calculateColumnWidths() {
        int[] widths = new int[headers.size()];

        // Header widths
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
        }

        // Row widths
        for (List<String> row : rows) {
            for (int i = 0; i < row.size() && i < widths.length; i++) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }

        // Add padding
        for (int i = 0; i < widths.length; i++) {
            widths[i] += 2;
        }

        return widths;
    }

    private String renderRow(List<String> cells, int[] widths, boolean isHeader) {
        StringBuilder sb = new StringBuilder();

        if (showBorders) {
            sb.append("│");
        }

        for (int i = 0; i < headers.size(); i++) {
            String cell = i < cells.size() ? cells.get(i) : "";
            Alignment align = i < alignments.size() ? alignments.get(i) : Alignment.LEFT;

            String formatted = alignText(cell, widths[i], align);

            if (isHeader && colorHeaders && output.isColorsEnabled()) {
                formatted = output.color(ConsoleOutput.BOLD + ConsoleOutput.CYAN, formatted);
            }

            sb.append(formatted);

            if (showBorders && i < headers.size() - 1) {
                sb.append("│");
            }
        }

        if (showBorders) {
            sb.append("│");
        }

        return sb.toString();
    }

    private String renderBorderLine(int[] widths, String left, String mid, String right) {
        StringBuilder sb = new StringBuilder();
        sb.append(left);

        for (int i = 0; i < widths.length; i++) {
            sb.append("─".repeat(widths[i]));
            if (i < widths.length - 1) {
                sb.append(mid);
            }
        }

        sb.append(right);
        return sb.toString();
    }

    private String renderSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < widths.length; i++) {
            sb.append("─".repeat(widths[i]));
            if (i < widths.length - 1) {
                sb.append("─");
            }
        }
        return sb.toString();
    }

    private String alignText(String text, int width, Alignment alignment) {
        if (text.length() >= width) {
            return " " + text.substring(0, width - 2) + " ";
        }

        int padding = width - text.length();

        return switch (alignment) {
            case LEFT -> " " + text + " ".repeat(padding - 1);
            case RIGHT -> " ".repeat(padding - 1) + text + " ";
            case CENTER -> {
                int leftPad = padding / 2;
                int rightPad = padding - leftPad;
                yield " ".repeat(leftPad) + text + " ".repeat(rightPad);
            }
        };
    }

    /**
     * Creates a simple key-value table.
     *
     * @param output the console output
     * @return a new formatter configured for key-value display
     */
    public static TableFormatter keyValue(ConsoleOutput output) {
        return new TableFormatter(output)
                .headers("Property", "Value")
                .alignments(Alignment.LEFT, Alignment.LEFT)
                .showBorders(false);
    }

    /**
     * Creates a metrics table.
     *
     * @param output the console output
     * @return a new formatter configured for metrics display
     */
    public static TableFormatter metrics(ConsoleOutput output) {
        return new TableFormatter(output)
                .headers("Metric", "Value")
                .alignments(Alignment.LEFT, Alignment.RIGHT);
    }

    /**
     * Creates a file list table.
     *
     * @param output the console output
     * @return a new formatter configured for file listing
     */
    public static TableFormatter fileList(ConsoleOutput output) {
        return new TableFormatter(output)
                .headers("File", "Size", "Modified")
                .alignments(Alignment.LEFT, Alignment.RIGHT, Alignment.LEFT);
    }
}
