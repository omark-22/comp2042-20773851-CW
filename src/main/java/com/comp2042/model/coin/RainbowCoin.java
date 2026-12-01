package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.SpeedBoostStrategy;

/**
 * Rainbow coin that grants a temporary speed boost when collected.
 */
public class RainbowCoin extends Coin {

    private static final double SPEED_BONUS = 5.0;

    /**
     * Spawns a RainbowCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public RainbowCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new SpeedBoostStrategy(SPEED_BONUS));
    }

    /**
     * Spawns a RainbowCoin at a fixed position.
     *
     * @param pos target position
     */
    public RainbowCoin(Position pos) {
        super(pos, new SpeedBoostStrategy(SPEED_BONUS));
    }

    @Override
    public int getPoints() {
        return 5;
    }

    /**
     * Returns the speed bonus increment applied when this coin is collected.
     *
     * @return speed bonus increment
     */
    public double getSpeedBonus() {
        return SPEED_BONUS;
    }

    @Override
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "rainbowcoin.png";
    }
}
