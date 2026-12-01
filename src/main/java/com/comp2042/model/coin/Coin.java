package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.PowerUpContext;
import com.comp2042.strategy.PowerUpStrategy;
import com.comp2042.strategy.StandardCoinStrategy;

import java.util.Random;

/**
 * Base domain class representing a collectible coin on the game grid.
 * Delegates special pickup behaviors to a {@link PowerUpStrategy} (Strategy pattern).
 */
public class Coin {
    private final Position pos;
    private final PowerUpStrategy strategy;

    /**
     * Spawns a standard coin at a random unoccupied grid position.
     *
     * @param width    grid width in cells
     * @param height   grid height in cells
     * @param snake    snake whose head and body are avoided
     * @param obstacle obstacles to avoid
     */
    public Coin(int width, int height, Snake snake, Obstacle obstacle) {
        this(findFreePosition(width, height, snake, obstacle), new StandardCoinStrategy());
    }

    /**
     * Spawns a coin with a specific strategy at a random unoccupied grid position.
     *
     * @param width    grid width in cells
     * @param height   grid height in cells
     * @param snake    snake to avoid
     * @param obstacle obstacles to avoid
     * @param strategy power-up effect strategy
     */
    protected Coin(int width, int height, Snake snake, Obstacle obstacle, PowerUpStrategy strategy) {
        this(findFreePosition(width, height, snake, obstacle), strategy);
    }

    /**
     * Constructs a coin at an explicit grid position using the standard strategy.
     *
     * @param pos target grid position
     */
    public Coin(Position pos) {
        this(pos, new StandardCoinStrategy());
    }

    /**
     * Constructs a coin at an explicit grid position with the given strategy.
     *
     * @param pos      target grid position
     * @param strategy power-up effect strategy
     */
    protected Coin(Position pos, PowerUpStrategy strategy) {
        this.pos = pos;
        this.strategy = strategy != null ? strategy : new StandardCoinStrategy();
    }

    /**
     * Searches for a random unoccupied grid cell avoiding the snake and obstacles.
     *
     * @param width    grid width in cells
     * @param height   grid height in cells
     * @param snake    snake to avoid
     * @param obstacle obstacles to avoid
     * @return candidate free {@link Position}
     */
    private static Position findFreePosition(int width, int height, Snake snake, Obstacle obstacle) {
        Random rnd = new Random();
        Position candidate;
        int maxAttempts = width * height * 2;
        int attempts = 0;
        do {
            int tx = rnd.nextInt(width);
            int ty = rnd.nextInt(height);
            candidate = new Position(tx, ty);
            attempts++;
        } while (attempts < maxAttempts && (
                snake.getHead().equals(candidate)
                        || snake.getBody().contains(candidate)
                        || (obstacle != null && obstacle.contains(candidate))));
        return candidate;
    }

    /**
     * Applies this coin's {@link PowerUpStrategy} to the provided context.
     *
     * @param context game execution context
     */
    public void applyEffect(PowerUpContext context) {
        strategy.apply(context);
    }

    /**
     * Returns the strategy associated with this coin.
     *
     * @return coin {@link PowerUpStrategy}
     */
    public PowerUpStrategy getStrategy() {
        return strategy;
    }

    /**
     * Returns the coin's grid position.
     *
     * @return coin grid {@link Position}
     */
    public Position getPos() {
        return pos;
    }

    /**
     * Returns the base point value awarded by this coin.
     *
     * @return base point value
     */
    public int getPoints() {
        return 5;
    }

    /**
     * Returns the classpath image resource path for this coin, or {@code null} if drawn procedurally.
     *
     * @return classpath resource path, or {@code null} for procedural coins
     */
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "redcoin.png";
    }

    /**
     * Returns the hex color string used when rendering procedural coins.
     *
     * @return hex color used when drawing procedural coins
     */
    public String getDisplayColorHex() {
        return "e74c3c";
    }

    /**
     * Returns the single-character badge rendered inside procedural coins.
     *
     * @return single-character badge rendered inside procedural coins
     */
    public String getBadgeSymbol() {
        return "";
    }
}
