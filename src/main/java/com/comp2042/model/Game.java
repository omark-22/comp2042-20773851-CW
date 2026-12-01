package com.comp2042.model;

import com.comp2042.constant.GameConstants;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;
import com.comp2042.factory.LevelFactory;
import com.comp2042.model.coin.Coin;
import com.comp2042.strategy.PowerUpContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Core game state model encapsulating board dimensions, difficulty, campaign level progression,
 * speed modifiers, scoring, active power-up timers, observer notifications (Observer pattern), and win conditions.
 */
public class Game {
    private final int width;
    private final int height;
    private int coinsCollected;
    private int maxScore;
    private final double multiplier;
    private int scorePoints;
    private final Difficulty difficulty;
    private final GameMode mode;
    private Level currentLevel;
    private double baseSpeed;
    private double speedOffset = 0.0;
    private double speedFactor = 1.0;
    private final boolean powerUp;
    private boolean noBorder;
    private String activePowerUpName = "";
    private double powerUpRemainingSeconds = 0.0;
    private GameState state = GameState.READY;
    private final List<GameEventListener> listeners = new ArrayList<>();

    /**
     * Constructs a new {@code Game} using a legacy difficulty character code.
     *
     * @param width      grid width in cells
     * @param height     grid height in cells
     * @param powerUp    whether power-up coins are enabled
     * @param difficulty difficulty code ('E', 'N', or 'H')
     */
    public Game(int width, int height, boolean powerUp, char difficulty) {
        this(width, height, powerUp, Difficulty.fromCode(difficulty), GameMode.CLASSIC);
    }

    /**
     * Constructs a new {@code Game} with explicit {@link Difficulty} and {@link GameMode}.
     *
     * @param width      grid width in cells
     * @param height     grid height in cells
     * @param powerUp    whether power-up coins are enabled
     * @param difficulty selected difficulty tier
     * @param mode       selected gameplay mode
     */
    public Game(int width, int height, boolean powerUp, Difficulty difficulty, GameMode mode) {
        this.width = width;
        this.height = height;
        this.powerUp = powerUp;
        this.difficulty = difficulty != null ? difficulty : Difficulty.NORMAL;
        this.mode = mode != null ? mode : GameMode.CAMPAIGN;
        this.currentLevel = LevelFactory.createLevel(1, width, height);
        this.maxScore = width * height - 2;
        this.multiplier = (height > GameConstants.COMPACT_GRID_THRESHOLD)
                ? GameConstants.COMPACT_CELL_SIZE
                : GameConstants.DEFAULT_CELL_SIZE;
        applyLevelSettings(null);
    }

    /**
     * Applies current level speed, border rules, and fixed obstacles.
     *
     * @param obstacle obstacle manager to populate (may be null)
     */
    public void applyLevelSettings(Obstacle obstacle) {
        this.baseSpeed = difficulty.getBaseSpeed() * currentLevel.getSpeedMultiplier();
        this.noBorder = difficulty.isDefaultNoBorder() && !currentLevel.isForceSolidBorders();
        if (obstacle != null) {
            obstacle.reset();
            for (Position wall : currentLevel.getPresetObstacles()) {
                obstacle.addObstacle(wall);
            }
        }
    }

    /**
     * Checks if the player has met the score threshold to advance to the next campaign level.
     *
     * @return {@code true} if campaign progression should trigger
     */
    public boolean shouldAdvanceLevel() {
        return mode == GameMode.CAMPAIGN
                && currentLevel.getLevelNumber() < LevelFactory.TOTAL_LEVELS
                && scorePoints >= currentLevel.getTargetScore();
    }

    /**
     * Advances the game to the next campaign level and updates obstacles and speed.
     *
     * @param obstacle obstacle manager to reconfigure for the new level
     */
    public void advanceToNextLevel(Obstacle obstacle) {
        int nextLevelNum = Math.min(LevelFactory.TOTAL_LEVELS, currentLevel.getLevelNumber() + 1);
        this.currentLevel = LevelFactory.createLevel(nextLevelNum, width, height);
        applyLevelSettings(obstacle);
        this.speedOffset = 0.0;
        this.speedFactor = 1.0;
        this.activePowerUpName = "";
        this.powerUpRemainingSeconds = 0.0;
        notifyListeners(GameEventType.LEVEL_COMPLETED);
    }

    /**
     * Resets campaign progression back to Level 1 and zeroes scores.
     *
     * @param obstacle obstacle manager to reset
     */
    public void resetToFirstLevel(Obstacle obstacle) {
        this.currentLevel = LevelFactory.createLevel(1, width, height);
        resetScore();
        applyLevelSettings(obstacle);
    }

    /**
     * Applies a collected coin's points and polymorphic power-up strategy.
     *
     * @param coin     collected coin
     * @param snake    active snake
     * @param obstacle obstacle manager
     */
    public void collectCoin(Coin coin, Snake snake, Obstacle obstacle) {
        if (coin == null) {
            return;
        }
        coin.applyEffect(new PowerUpContext(this, snake, obstacle, coin));
        addPoints(coin.getPoints());
        incScore();
        notifyListeners(GameEventType.COIN_COLLECTED);
    }

    /**
     * Registers an observer to receive game lifecycle events.
     *
     * @param listener observer to add
     */
    public void addListener(GameEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a previously registered observer.
     *
     * @param listener observer to remove
     */
    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Broadcasts an event to all registered {@link GameEventListener} instances.
     *
     * @param eventType event kind
     */
    public void notifyListeners(GameEventType eventType) {
        for (GameEventListener listener : List.copyOf(listeners)) {
            listener.onGameEvent(eventType, this);
        }
    }

    /**
     * Returns the current game lifecycle state.
     *
     * @return current {@link GameState}
     */
    public GameState getState() {
        return state;
    }

    /**
     * Updates the current {@link GameState} and notifies observers.
     *
     * @param state new state
     */
    public void setState(GameState state) {
        this.state = state;
        notifyListeners(GameEventType.STATE_CHANGED);
    }

    /**
     * Clears transient power-up modifiers on the game and snake.
     *
     * @param snake active snake
     */
    public void clearTemporaryEffects(Snake snake) {
        this.speedOffset = 0.0;
        this.speedFactor = 1.0;
        this.activePowerUpName = "";
        this.powerUpRemainingSeconds = 0.0;
        if (snake != null) {
            snake.setIgnoreBorders(false);
            snake.setGhostMode(false);
        }
    }

    /**
     * Advances any active timed power-up countdown and clears it upon expiration.
     *
     * @param elapsedSeconds time elapsed since last tick
     * @param snake          active snake
     * @return {@code true} if an active power-up expired on this tick
     */
    public boolean tickPowerUpTimer(double elapsedSeconds, Snake snake) {
        if (powerUpRemainingSeconds <= 0.0) {
            return false;
        }
        powerUpRemainingSeconds = Math.max(0.0, powerUpRemainingSeconds - elapsedSeconds);
        if (powerUpRemainingSeconds <= 0.0) {
            clearTemporaryEffects(snake);
            return true;
        }
        return false;
    }

    /**
     * Checks whether the player has won the current mode (cleared final level in Campaign,
     * or filled all available cells in Classic mode).
     *
     * @return {@code true} if win condition is satisfied
     */
    public boolean gameWon() {
        if (mode == GameMode.CAMPAIGN && currentLevel.getLevelNumber() >= LevelFactory.TOTAL_LEVELS) {
            return scorePoints >= currentLevel.getTargetScore() || coinsCollected >= maxScore;
        }
        return coinsCollected >= maxScore;
    }

    /** Increments the collected coin counter. */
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
     * Returns the board width in grid cells.
     *
     * @return board width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in grid cells.
     *
     * @return board height in cells
     */
    public int getHeight() {
        return height;
    }

    /** Resets collected coin count and point score to zero. */
    public void resetScore() {
        coinsCollected = 0;
        scorePoints = 0;
    }

    /**
     * Returns the pixel size multiplier per grid cell.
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
     * Returns the player's current point score.
     *
     * @return current point score
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Returns whether power-up coins are enabled for this session.
     *
     * @return {@code true} if power-ups are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the base speed in frames per second before modifiers.
     *
     * @return base speed before modifiers
     */
    public double getSpeed() {
        return baseSpeed;
    }

    /**
     * Computes effective tick rate including active speed offsets and factors.
     *
     * @return effective frames per second
     */
    public double getEffectiveSpeed() {
        return Math.max(2.0, (baseSpeed + speedOffset) * speedFactor);
    }

    /**
     * Sets additive speed offset.
     *
     * @param speedOffset additive rate delta
     */
    public void setSpeedOffset(double speedOffset) {
        this.speedOffset = speedOffset;
    }

    /**
     * Sets multiplicative speed factor.
     *
     * @param speedFactor multiplicative speed scale
     */
    public void setSpeedFactor(double speedFactor) {
        this.speedFactor = speedFactor;
    }

    /**
     * Records the active power-up name and remaining duration for HUD display.
     *
     * @param name     power-up label
     * @param duration duration in seconds
     */
    public void setActivePowerUp(String name, double duration) {
        this.activePowerUpName = name == null ? "" : name;
        this.powerUpRemainingSeconds = duration;
    }

    /**
     * Returns the display label of the active power-up.
     *
     * @return active power-up display label
     */
    public String getActivePowerUpName() {
        return activePowerUpName;
    }

    /**
     * Returns the remaining duration in seconds for the active timed power-up.
     *
     * @return remaining seconds on active timed power-up
     */
    public double getPowerUpRemainingSeconds() {
        return powerUpRemainingSeconds;
    }

    /**
     * Returns whether board borders wrap around.
     *
     * @return {@code true} if borders wrap around
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the currently active campaign level.
     *
     * @return active {@link Level}
     */
    public Level getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Returns the selected difficulty tier.
     *
     * @return selected {@link Difficulty}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the selected gameplay mode.
     *
     * @return selected {@link GameMode}
     */
    public GameMode getMode() {
        return mode;
    }
}
