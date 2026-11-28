package com.comp2042.model;

import com.comp2042.constant.GameConstants;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;
import com.comp2042.model.coin.Coin;
import com.comp2042.strategy.PowerUpContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Core game state model encapsulating board dimensions, speed modifiers, scoring,
 * active power-up timers, observer notifications, border rules, and win-condition tracking.
 */
public class Game {
    private final int width;
    private final int height;
    private int coinsCollected;
    private int maxScore;
    private final double multiplier;
    private int scorePoints;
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
     * Constructs a new {@code Game} configuration.
     *
     * @param width      grid width in cells
     * @param height     grid height in cells
     * @param powerUp    whether power-up coins are enabled
     * @param difficulty difficulty code ('E', 'N', or 'H')
     */
    public Game(int width, int height, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            this.baseSpeed = 8.5;
            this.noBorder = true;
        } else if (difficulty == 'H') {
            this.baseSpeed = 13.0;
            this.noBorder = false;
        } else {
            this.baseSpeed = 8.5;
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

    /** @return current {@link GameState} */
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

    /** @return board width in cells */
    public int getWidth() {
        return width;
    }

    /** @return board height in cells */
    public int getHeight() {
        return height;
    }

    /** Resets collected coin count and point score to zero. */
    public void resetScore() {
        coinsCollected = 0;
        scorePoints = 0;
    }

    /** @return cell pixel multiplier */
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

    /** @return current point score */
    public int getScorePoints() {
        return scorePoints;
    }

    /** @return {@code true} if power-ups are enabled */
    public boolean isPowerUp() {
        return powerUp;
    }

    /** @return base speed before modifiers */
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
     * Sets additive speed offset (used by speed boost power-ups).
     *
     * @param speedOffset additive rate delta
     */
    public void setSpeedOffset(double speedOffset) {
        this.speedOffset = speedOffset;
    }

    /**
     * Sets multiplicative speed factor (used by freeze/slow-motion power-ups).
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
     * @param duration duration in seconds (0 for instant/single-pickup indicator)
     */
    public void setActivePowerUp(String name, double duration) {
        this.activePowerUpName = name == null ? "" : name;
        this.powerUpRemainingSeconds = duration;
    }

    /** @return active power-up display label */
    public String getActivePowerUpName() {
        return activePowerUpName;
    }

    /** @return remaining seconds on active timed power-up */
    public double getPowerUpRemainingSeconds() {
        return powerUpRemainingSeconds;
    }

    /** @return {@code true} if borders wrap around */
    public boolean isNoBorder() {
        return noBorder;
    }
}
