package io.javasage.api.service;

/**
 * Callback interface for reporting progress of long-running operations.
 *
 * <p>Implementations can use this to update UI progress bars, log progress,
 * or cancel operations.
 *
 * <h2>Usage Example</h2>
 * <pre>{@code
 * analyzer.analyze(sourcePath, progress -> {
 *     System.out.printf("Progress: %d%% - %s%n",
 *         progress.getPercentComplete(),
 *         progress.getMessage());
 *     return !userCancelled; // return false to cancel
 * });
 * }</pre>
 *
 * @since 1.0.0
 */
@FunctionalInterface
public interface ProgressCallback {

    /**
     * Called when progress is updated.
     *
     * @param progress the current progress information
     * @return true to continue, false to request cancellation
     */
    boolean onProgress(ProgressInfo progress);

    /**
     * Returns a no-op callback that always continues.
     *
     * @return a no-op callback
     */
    static ProgressCallback none() {
        return progress -> true;
    }

    /**
     * Returns a callback that logs progress to stdout.
     *
     * @return a logging callback
     */
    static ProgressCallback logging() {
        return progress -> {
            System.out.printf("[%3d%%] %s%n", progress.getPercentComplete(), progress.getMessage());
            return true;
        };
    }

    /**
     * Information about current progress.
     */
    final class ProgressInfo {

        private final int current;
        private final int total;
        private final String message;
        private final String phase;

        private ProgressInfo(int current, int total, String message, String phase) {
            this.current = current;
            this.total = total;
            this.message = message != null ? message : "";
            this.phase = phase != null ? phase : "";
        }

        /**
         * Creates progress info for a determinate operation.
         *
         * @param current current item number
         * @param total   total number of items
         * @param message descriptive message
         * @return the progress info
         */
        public static ProgressInfo of(int current, int total, String message) {
            return new ProgressInfo(current, total, message, null);
        }

        /**
         * Creates progress info with a phase indicator.
         *
         * @param current current item number
         * @param total   total number of items
         * @param message descriptive message
         * @param phase   the current phase (e.g., "Parsing", "Analyzing")
         * @return the progress info
         */
        public static ProgressInfo of(int current, int total, String message, String phase) {
            return new ProgressInfo(current, total, message, phase);
        }

        /**
         * Creates progress info for an indeterminate operation.
         *
         * @param message descriptive message
         * @return the progress info
         */
        public static ProgressInfo indeterminate(String message) {
            return new ProgressInfo(-1, -1, message, null);
        }

        /**
         * Creates progress info for an indeterminate operation with phase.
         *
         * @param message descriptive message
         * @param phase   the current phase
         * @return the progress info
         */
        public static ProgressInfo indeterminate(String message, String phase) {
            return new ProgressInfo(-1, -1, message, phase);
        }

        /**
         * Returns the current item number.
         *
         * @return current item, or -1 if indeterminate
         */
        public int getCurrent() {
            return current;
        }

        /**
         * Returns the total number of items.
         *
         * @return total items, or -1 if indeterminate
         */
        public int getTotal() {
            return total;
        }

        /**
         * Returns the descriptive message.
         *
         * @return the message, never null
         */
        public String getMessage() {
            return message;
        }

        /**
         * Returns the current phase.
         *
         * @return the phase, never null (empty if not set)
         */
        public String getPhase() {
            return phase;
        }

        /**
         * Returns the completion percentage.
         *
         * @return percentage (0-100), or -1 if indeterminate
         */
        public int getPercentComplete() {
            if (total <= 0 || current < 0) {
                return -1;
            }
            return Math.min(100, (int) ((current * 100L) / total));
        }

        /**
         * Checks if this is a determinate progress.
         *
         * @return true if total is known
         */
        public boolean isDeterminate() {
            return total > 0;
        }

        /**
         * Checks if the operation is complete.
         *
         * @return true if current equals total
         */
        public boolean isComplete() {
            return total > 0 && current >= total;
        }

        @Override
        public String toString() {
            if (isDeterminate()) {
                String prefix = phase.isEmpty() ? "" : "[" + phase + "] ";
                return String.format("%s%d/%d (%d%%) - %s", prefix, current, total, getPercentComplete(), message);
            } else {
                String prefix = phase.isEmpty() ? "" : "[" + phase + "] ";
                return prefix + message;
            }
        }
    }
}
