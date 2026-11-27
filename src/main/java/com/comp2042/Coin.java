package com.comp2042;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Position;

import java.util.Random;

/**
 * Base domain class representing a collectible coin on the game grid.
 * Decoupled from JavaFX UI components; rendering metadata is exposed via resource path.
 */
public class Coin {
    private final Position pos;

    /**
     * Spawns a coin at a random unoccupied grid position.
     *
     * @param width    grid width in cells
     * @param height   grid height in cells
     * @param snake    snake whose head and body are avoided
     * @param obstacle obstacles to avoid
     */
    public Coin(int width, int height, Snake snake, Obstacle obstacle) {
        this(findFreePosition(width, height, snake, obstacle));
    }

    /**
     * Constructs a coin at an explicit grid position (useful for deterministic testing).
     *
     * @param pos target grid position
     */
    public Coin(Position pos) {
        this.pos = pos;
    }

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
     * Returns the grid position of this coin.
     *
     * @return coin {@link Position}
     */
    public Position getPos() {
        return pos;
    }

    /**
     * Returns the base point value awarded when collected.
     *
     * @return point value
     */
    public int getPoints() {
        return 5;
    }

    /**
     * Returns the classpath resource path of this coin's sprite image.
     *
     * @return classpath resource path, or {@code null} if drawn procedurally
     */
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "redcoin.png";
    }
}
