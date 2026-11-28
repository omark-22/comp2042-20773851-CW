package com.comp2042;

/**
 * Standalone launcher class that delegates to {@link Main#main(String[])}
 * to support running the application from IDEs or shaded JARs without explicit module-path flags.
 */
public final class Launcher {

    private Launcher() {
        // Prevent instantiation
    }

    /**
     * Application entry point delegating to {@link Main}.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
