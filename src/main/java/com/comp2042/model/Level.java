package com.comp2042.model;

import java.util.Collections;
import java.util.List;

/**
 * Immutable configuration describing a playable game level, including its
 * target score threshold, speed multiplier, color theme, and fixed obstacle layout.
 */
public class Level {
    private final int levelNumber;
    private final String name;
    private final int targetScore;
    private final double speedMultiplier;
    private final boolean forceSolidBorders;
    private final String boardColorHex;
    private final String obstacleColorHex;
    private final List<Position> presetObstacles;

    /**
     * Constructs a new {@code Level} definition.
     *
     * @param levelNumber       1-based level number
     * @param name              level title
     * @param targetScore       cumulative score required to clear the level
     * @param speedMultiplier   factor applied to base difficulty speed
     * @param forceSolidBorders whether borders are forced solid regardless of difficulty
     * @param boardColorHex     hex background color for the level canvas
     * @param obstacleColorHex  hex fill color for level obstacles
     * @param presetObstacles   fixed obstacle coordinates for the level
     */
    public Level(int levelNumber, String name, int targetScore, double speedMultiplier,
                 boolean forceSolidBorders, String boardColorHex, String obstacleColorHex,
                 List<Position> presetObstacles) {
        this.levelNumber = levelNumber;
        this.name = name;
        this.targetScore = targetScore;
        this.speedMultiplier = speedMultiplier;
        this.forceSolidBorders = forceSolidBorders;
        this.boardColorHex = boardColorHex;
        this.obstacleColorHex = obstacleColorHex;
        this.presetObstacles = List.copyOf(presetObstacles);
    }

    /**
     * Returns the 1-based level index.
     *
     * @return 1-based level index
     */
    public int getLevelNumber() {
        return levelNumber;
    }

    /**
     * Returns the level title.
     *
     * @return level title
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the cumulative score required to clear this level.
     *
     * @return score required to clear this level
     */
    public int getTargetScore() {
        return targetScore;
    }

    /**
     * Returns the speed multiplier for this level.
     *
     * @return speed multiplier for this level
     */
    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    /**
     * Returns whether this level enforces solid walls.
     *
     * @return {@code true} if level enforces solid walls
     */
    public boolean isForceSolidBorders() {
        return forceSolidBorders;
    }

    /**
     * Returns the hex color for the board background.
     *
     * @return hex color for the board background
     */
    public String getBoardColorHex() {
        return boardColorHex;
    }

    /**
     * Returns the hex color for obstacle blocks.
     *
     * @return hex color for obstacle blocks
     */
    public String getObstacleColorHex() {
        return obstacleColorHex;
    }

    /**
     * Returns an unmodifiable list of fixed obstacle coordinates.
     *
     * @return unmodifiable list of fixed obstacle coordinates
     */
    public List<Position> getPresetObstacles() {
        return Collections.unmodifiableList(presetObstacles);
    }
}
