package com.comp2042.model;

import com.comp2042.constant.GameConstants;

/**
 * Core game state model encapsulating board dimensions, speed, scoring,
 * border rules, and win-condition tracking.
 */
public class Game {
    private final int width;
    private final int height;
    private int coinsCollected;
    private int maxScore;
    private final double multiplier;
    private int scorePoints;
    private final double speed;
    private final boolean powerUp;
    private final boolean noBorder;

    /**
     * Constructs a new {@code Game} configuration.
     *
     * @param width      grid width in cells
     * @param height     grid height in cells
     * @param powerUp    whether power-up coins are enabled
     * @param difficulty difficulty code ('E', 'N', or 'H')
     */
    public Game(int width, int height, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            this.speed = 8.5;
            this.noBorder = true;
        } else if (difficulty == 'H') {
            this.speed = 13.0;
            this.noBorder = false;
        } else {
            this.speed = 8.5;
            this.noBorder = false;
        }
        this.powerUp = powerUp;
        this.width = width;
        this.height = height;
        this.maxScore = width * height - 2;
        this.multiplier = (height > GameConstants.COMPACT_GRID_THRESHOLD)
                ? GameConstants.COMPACT_CELL_SIZE
                : GameConstants.DEFAULT_CELL_SIZE;
    }

    /**
     * Checks whether the player has collected enough coins to win the board.
     *
     * @return {@code true} if coins collected equals or exceeds {@code maxScore}
     */
    public boolean gameWon() {
        return coinsCollected >= maxScore;
    }

    /**
     * Increments the collected coin counter.
     */
    public void incScore() {
        coinsCollected++;
    }

    /**
     * Reduces the win-condition coin count when obstacles occupy grid cells.
     *
     * @param obstacleCount number of added obstacles
     */
    public void decMaxScore(int obstacleCount) {
        this.maxScore = Math.max(1, this.maxScore - Math.max(0, obstacleCount - 1));
    }

    /**
     * Returns the board width in cells.
     *
     * @return grid width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in cells.
     *
     * @return grid height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets both collected coin count and point score to zero.
     */
    public void resetScore() {
        coinsCollected = 0;
        scorePoints = 0;
    }

    /**
     * Returns the pixel size per grid cell.
     *
     * @return cell pixel multiplier
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds points to the player's score.
     *
     * @param points points to award
     */
    public void addPoints(int points) {
        scorePoints += points;
    }

    /**
     * Returns the current point score.
     *
     * @return total points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Returns whether power-up coins are enabled.
     *
     * @return {@code true} if power-ups are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the base tick rate (frames per second) of the game loop.
     *
     * @return base speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Returns whether border wrapping is enabled by default.
     *
     * @return {@code true} if borders wrap around
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
