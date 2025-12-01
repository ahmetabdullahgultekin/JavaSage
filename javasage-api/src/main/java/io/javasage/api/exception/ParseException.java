package io.javasage.api.exception;

import java.nio.file.Path;

/**
 * Exception thrown when Java source code cannot be parsed.
 *
 * <p>This exception indicates that a Java file could not be parsed,
 * typically due to syntax errors or unsupported language features.
 *
 * @since 1.0.0
 */
public class ParseException extends JavaSageException {

    private final Path filePath;
    private final int lineNumber;
    private final int columnNumber;

    /**
     * Constructs a new parse exception with the specified message.
     *
     * @param message the detail message
     */
    public ParseException(String message) {
        super(message);
        this.filePath = null;
        this.lineNumber = -1;
        this.columnNumber = -1;
    }

    /**
     * Constructs a new parse exception with file location information.
     *
     * @param message      the detail message
     * @param filePath     the path to the file that could not be parsed
     * @param lineNumber   the line number where the error occurred (-1 if unknown)
     * @param columnNumber the column number where the error occurred (-1 if unknown)
     */
    public ParseException(String message, Path filePath, int lineNumber, int columnNumber) {
        super(formatMessage(message, filePath, lineNumber, columnNumber));
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
    }

    /**
     * Constructs a new parse exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public ParseException(String message, Throwable cause) {
        super(message, cause);
        this.filePath = null;
        this.lineNumber = -1;
        this.columnNumber = -1;
    }

    /**
     * Constructs a new parse exception with file location and cause.
     *
     * @param message      the detail message
     * @param filePath     the path to the file that could not be parsed
     * @param lineNumber   the line number where the error occurred
     * @param columnNumber the column number where the error occurred
     * @param cause        the cause of this exception
     */
    public ParseException(String message, Path filePath, int lineNumber, int columnNumber, Throwable cause) {
        super(formatMessage(message, filePath, lineNumber, columnNumber), cause);
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
    }

    private static String formatMessage(String message, Path filePath, int lineNumber, int columnNumber) {
        StringBuilder sb = new StringBuilder();
        if (filePath != null) {
            sb.append(filePath);
            if (lineNumber >= 0) {
                sb.append(":").append(lineNumber);
                if (columnNumber >= 0) {
                    sb.append(":").append(columnNumber);
                }
            }
            sb.append(" - ");
        }
        sb.append(message);
        return sb.toString();
    }

    /**
     * Returns the path to the file that could not be parsed.
     *
     * @return the file path, or null if not available
     */
    public Path getFilePath() {
        return filePath;
    }

    /**
     * Returns the line number where the parse error occurred.
     *
     * @return the line number, or -1 if not available
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns the column number where the parse error occurred.
     *
     * @return the column number, or -1 if not available
     */
    public int getColumnNumber() {
        return columnNumber;
    }
}
