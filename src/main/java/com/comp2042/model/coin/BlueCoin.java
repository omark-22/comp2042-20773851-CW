package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.BorderPassStrategy;

/**
 * Blue coin that grants temporary border-wrapping ability when collected.
 */
public class BlueCoin extends Coin {

    /**
     * Spawns a BlueCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public BlueCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new BorderPassStrategy());
    }

    /**
     * Spawns a BlueCoin at a fixed position.
     *
     * @param pos target position
     */
    public BlueCoin(Position pos) {
        super(pos, new BorderPassStrategy());
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "bluecoin.png";
    }
}
