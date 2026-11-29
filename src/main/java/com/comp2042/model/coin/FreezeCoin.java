package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.FreezeSpeedStrategy;

/**
 * Cyan Freeze coin granting temporary slow-motion control for tight mazes.
 */
public class FreezeCoin extends Coin {

    /**
     * Spawns a FreezeCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public FreezeCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new FreezeSpeedStrategy());
    }

    /**
     * Spawns a FreezeCoin at a fixed position.
     *
     * @param pos target position
     */
    public FreezeCoin(Position pos) {
        super(pos, new FreezeSpeedStrategy());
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
        return "00bcd4";
    }

    @Override
    public String getBadgeSymbol() {
        return "F";
    }
}
