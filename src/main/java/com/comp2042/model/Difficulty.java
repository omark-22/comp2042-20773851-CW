package com.comp2042.model;

/**
 * Defines selectable difficulty tiers controlling base snake speed and default border behavior.
 */
public enum Difficulty {
    /** Relaxed speed with border wrapping enabled. */
    EASY("Easy", 7.0, true),
    /** Standard arcade speed with solid borders. */
    NORMAL("Normal", 8.5, false),
    /** High speed with solid borders. */
    HARD("Hard", 12.5, false);

    private final String displayName;
    private final double baseSpeed;
    private final boolean defaultNoBorder;

    Difficulty(String displayName, double baseSpeed, boolean defaultNoBorder) {
        this.displayName = displayName;
        this.baseSpeed = baseSpeed;
        this.defaultNoBorder = defaultNoBorder;
    }

    /**
     * Returns the human-readable difficulty name.
     *
     * @return human-readable difficulty name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the base frames per second for this difficulty.
     *
     * @return base frames per second for this difficulty
     */
    public double getBaseSpeed() {
        return baseSpeed;
    }

    /**
     * Returns whether borders wrap by default on this difficulty.
     *
     * @return {@code true} if borders wrap by default
     */
    public boolean isDefaultNoBorder() {
        return defaultNoBorder;
    }

    /**
     * Converts a legacy character code ('E', 'N', 'H') to a {@link Difficulty}.
     *
     * @param code character difficulty code
     * @return matching {@link Difficulty}, defaulting to {@link #NORMAL}
     */
    public static Difficulty fromCode(char code) {
        return switch (Character.toUpperCase(code)) {
            case 'E' -> EASY;
            case 'H' -> HARD;
            default -> NORMAL;
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
