package com.comp2042.model;

/**
 * Defines the selectable gameplay mode.
 */
public enum GameMode {
    /** Progressive 3-level campaign with increasing obstacle layouts and speed. */
    CAMPAIGN("Campaign"),
    /** Traditional open-ended single-board Snake mode. */
    CLASSIC("Classic Endless");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable mode title.
     *
     * @return human-readable mode title
     */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
