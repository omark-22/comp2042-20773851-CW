package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;

/**
 * Rainbow coin that grants a temporary speed boost when collected.
 */
public class RainbowCoin extends Coin {

    /**
     * Spawns a RainbowCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public RainbowCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle);
    }

    /**
     * Spawns a RainbowCoin at a fixed position.
     *
     * @param pos target position
     */
    public RainbowCoin(Position pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 5;
    }

    /**
     * Returns the speed increment applied to the game loop.
     *
     * @return speed bonus
     */
    public double getSpeedBonus() {
        return 5.0;
    }

    @Override
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "rainbowcoin.png";
    }
}
