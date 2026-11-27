package com.comp2042.constant;

/**
 * Central repository of constant configuration values and resource paths
 * used throughout the Snake application.
 */
public final class GameConstants {

    private GameConstants() {
        // Prevent instantiation
    }

    /** Default number of horizontal cells on the game board. */
    public static final int DEFAULT_GRID_WIDTH = 20;

    /** Default number of vertical cells on the game board. */
    public static final int DEFAULT_GRID_HEIGHT = 20;

    /** Standard cell size in pixels for boards up to 50 rows. */
    public static final double DEFAULT_CELL_SIZE = 20.0;

    /** Compact cell size in pixels for large boards exceeding 50 rows. */
    public static final double COMPACT_CELL_SIZE = 10.0;

    /** Threshold grid height above which compact cell scaling is used. */
    public static final int COMPACT_GRID_THRESHOLD = 50;

    /** Minimum snake length preserved even after shrink effects. */
    public static final int MIN_SNAKE_LENGTH = 2;

    /** Duration in seconds for timed power-ups such as Ghost and Freeze. */
    public static final double POWERUP_DURATION_SECONDS = 6.0;

    /** Base path to classpath view resources. */
    public static final String VIEWS_BASE_PATH = "/resources/views/";

    /** Base path to image and audio assets. */
    public static final String RES_BASE_PATH = VIEWS_BASE_PATH + "res/";

    /** Path to the main menu FXML layout. */
    public static final String MAIN_MENU_FXML = VIEWS_BASE_PATH + "MainMenu.fxml";

    /** Path to the application stylesheet. */
    public static final String STYLESHEET = VIEWS_BASE_PATH + "styling.css";

    /** Path to the window icon image. */
    public static final String LOGO_ICON = RES_BASE_PATH + "SnakeLogoWhite.png";

    /** Path to the coin collection sound effect. */
    public static final String COIN_SOUND = RES_BASE_PATH + "coinSound.wav";
}
