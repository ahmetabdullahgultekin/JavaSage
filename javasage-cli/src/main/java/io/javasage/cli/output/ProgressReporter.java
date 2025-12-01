package io.javasage.cli.output;

import io.javasage.api.exception.JavaSageException;

import java.io.PrintStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Reports progress for long-running operations.
 *
 * <p>Provides progress bars, spinners, and percentage completion indicators.
 *
 * @since 1.0.0
 */
public class ProgressReporter {

    private static final String[] SPINNER_FRAMES = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
    private static final int BAR_WIDTH = 30;

    private final PrintStream out;
    private final boolean interactive;
    private final AtomicInteger current;
    private final AtomicLong lastUpdate;
    private int total;
    private String task;
    private boolean started;
    private long startTime;

    /**
     * Creates a ProgressReporter.
     */
    public ProgressReporter() {
        this(System.out, System.console() != null);
    }

    /**
     * Creates a ProgressReporter with custom settings.
     *
     * @param out         the output stream
     * @param interactive whether to use interactive display
     */
    public ProgressReporter(PrintStream out, boolean interactive) {
        this.out = out;
        this.interactive = interactive;
        this.current = new AtomicInteger(0);
        this.lastUpdate = new AtomicLong(0);
        this.total = 0;
        this.task = "";
        this.started = false;
    }

    /**
     * Starts progress reporting for a task.
     *
     * @param taskName the task name
     * @param total    the total number of items
     */
    public void start(String taskName, int total) {
        this.task = taskName;
        this.total = total;
        this.current.set(0);
        this.startTime = System.currentTimeMillis();
        this.started = true;

        if (interactive) {
            renderProgress();
        } else {
            out.println(taskName + " (0/" + total + ")...");
        }
    }

    /**
     * Updates progress by one unit.
     */
    public void advance() {
        advance(1);
    }

    /**
     * Updates progress by a specified amount.
     *
     * @param amount the amount to advance
     */
    public void advance(int amount) {
        int newValue = current.addAndGet(amount);
        long now = System.currentTimeMillis();

        // Throttle updates to avoid too frequent rendering
        if (now - lastUpdate.get() >= 100 || newValue >= total) {
            lastUpdate.set(now);
            if (interactive) {
                renderProgress();
            } else if (newValue >= total) {
                out.println(task + " completed.");
            }
        }
    }

    /**
     * Sets the current progress value.
     *
     * @param value the current value
     */
    public void setCurrent(int value) {
        current.set(value);
        if (interactive) {
            renderProgress();
        }
    }

    /**
     * Updates the task message.
     *
     * @param message the new message
     */
    public void setMessage(String message) {
        this.task = message;
        if (interactive) {
            renderProgress();
        }
    }

    /**
     * Completes the progress reporting.
     */
    public void complete() {
        current.set(total);
        if (interactive) {
            renderProgress();
            out.println(); // Move to next line
        }
        long elapsed = System.currentTimeMillis() - startTime;
        out.printf("Completed in %.2f seconds%n", elapsed / 1000.0);
        started = false;
    }

    /**
     * Cancels the progress reporting.
     *
     * @param reason the cancellation reason
     */
    public void cancel(String reason) {
        if (interactive) {
            out.print("\r" + " ".repeat(80) + "\r"); // Clear line
        }
        out.println("Cancelled: " + reason);
        started = false;
    }

    /**
     * Runs a spinner while executing a task.
     *
     * @param message the message to display
     * @param task    the task to execute
     * @param <T>     the result type
     * @return the task result
     */
    public <T> T spin(String message, java.util.concurrent.Callable<T> task) {
        if (!interactive) {
            out.println(message + "...");
            try {
                T result = task.call();
                out.println(message + " done.");
                return result;
            } catch (Exception e) {
                out.println(message + " failed: " + e.getMessage());
                throw new JavaSageException("Task failed: " + message, e);
            }
        }

        Thread spinnerThread = new Thread(() -> {
            int frame = 0;
            while (!Thread.interrupted()) {
                out.print("\r" + SPINNER_FRAMES[frame % SPINNER_FRAMES.length] + " " + message);
                frame++;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        spinnerThread.start();
        try {
            T result = task.call();
            spinnerThread.interrupt();
            spinnerThread.join();
            out.print("\r✓ " + message + " ".repeat(20) + "\n");
            return result;
        } catch (Exception e) {
            spinnerThread.interrupt();
            try { spinnerThread.join(); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            out.print("\r✗ " + message + " ".repeat(20) + "\n");
            throw new JavaSageException("Task failed: " + message, e);
        }
    }

    private void renderProgress() {
        int curr = current.get();
        double percentage = total > 0 ? (double) curr / total : 0;
        int filled = (int) (BAR_WIDTH * percentage);
        int empty = BAR_WIDTH - filled;

        String bar = "█".repeat(filled) + "░".repeat(empty);
        String percentStr = String.format("%3d%%", (int) (percentage * 100));

        String elapsed = formatDuration(System.currentTimeMillis() - startTime);
        String eta = calculateEta(curr, percentage);

        String line = String.format("\r%s [%s] %s (%d/%d) %s%s",
                task, bar, percentStr, curr, total, elapsed, eta);

        out.print(line);
        out.flush();
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        if (seconds < 60) {
            return String.format("%ds", seconds);
        }
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%dm%ds", minutes, seconds);
    }

    private String calculateEta(int current, double percentage) {
        if (current == 0 || percentage == 0) {
            return "";
        }
        long elapsed = System.currentTimeMillis() - startTime;
        long estimated = (long) (elapsed / percentage);
        long remaining = estimated - elapsed;
        if (remaining > 0) {
            return " (ETA: " + formatDuration(remaining) + ")";
        }
        return "";
    }

    /**
     * Checks if currently reporting progress.
     *
     * @return true if started
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Gets the current progress value.
     *
     * @return the current value
     */
    public int getCurrent() {
        return current.get();
    }

    /**
     * Gets the total value.
     *
     * @return the total
     */
    public int getTotal() {
        return total;
    }
}
