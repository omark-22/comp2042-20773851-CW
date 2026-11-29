package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.GhostModeStrategy;

/**
 * Violet Ghost coin granting temporary wall, obstacle, and self-collision immunity.
 */
public class GhostCoin extends Coin {

    /**
     * Spawns a GhostCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public GhostCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new GhostModeStrategy());
    }

    /**
     * Spawns a GhostCoin at a fixed position.
     *
     * @param pos target position
     */
    public GhostCoin(Position pos) {
        super(pos, new GhostModeStrategy());
    }

    @Override
    public int getPoints() {
        return 10;
    }

    @Override
    public String getImagePath() {
        return null;
    }

    @Override
    public String getDisplayColorHex() {
        return "9b59b6";
    }

    @Override
    public String getBadgeSymbol() {
        return "G";
    }
}
