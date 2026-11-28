package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure domain model managing obstacle coordinates on the game grid.
 */
public class Obstacle {
    private final List<Position> obstacles = new ArrayList<>();
    private final int width;
    private final int height;
    private final Random random = new Random();

    /**
     * Constructs an obstacle manager for a grid of the given dimensions.
     *
     * @param width  grid width in cells
     * @param height grid height in cells
     */
    public Obstacle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Spawns {@code amount} random obstacles within valid grid bounds {@code [0, width-1] x [0, height-1]},
     * avoiding the snake, the current coin, and existing obstacles.
     *
     * @param snake  current snake instance
     * @param coin   current coin instance
     * @param amount number of obstacles to spawn
     */
    public void newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() > 50) {
            return;
        }
        int freeCells = (width * height) - obstacles.size() - snake.getLength() - 1;
        int toSpawn = Math.min(amount, Math.max(0, freeCells));

        for (int i = 0; i < toSpawn; i++) {
            Position p;
            int attempts = 0;
            do {
                p = new Position(random.nextInt(width), random.nextInt(height));
                attempts++;
            } while (attempts < width * height && isOccupied(p, snake, coin));
            if (!isOccupied(p, snake, coin)) {
                obstacles.add(p);
            }
        }
    }

    private boolean isOccupied(Position p, Snake snake, Coin coin) {
        boolean onCoin = coin != null && coin.getPos().equals(p);
        return onCoin || snake.getBody().contains(p) || snake.getHead().equals(p) || obstacles.contains(p);
    }

    /**
     * Adds a specific fixed obstacle position if it is within grid bounds and not already present.
     *
     * @param position target grid coordinate
     */
    public void addObstacle(Position position) {
        if (position != null
                && position.x() >= 0 && position.x() < width
                && position.y() >= 0 && position.y() < height
                && !obstacles.contains(position)) {
            obstacles.add(position);
        }
    }

    /**
     * Checks whether an obstacle occupies the given position.
     *
     * @param position grid coordinate to test
     * @return {@code true} if an obstacle is at {@code position}
     */
    public boolean contains(Position position) {
        return obstacles.contains(position);
    }

    /**
     * Returns an unmodifiable list of all obstacle positions.
     *
     * @return unmodifiable list of obstacles
     */
    public List<Position> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    /**
     * Clears all obstacles from the board.
     */
    public void reset() {
        obstacles.clear();
    }
}
