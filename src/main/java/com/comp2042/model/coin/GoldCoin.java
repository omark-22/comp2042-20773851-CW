package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;

/**
 * Gold coin that awards triple points (15) when collected.
 */
public class GoldCoin extends Coin {

    /**
     * Spawns a GoldCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public GoldCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle);
    }

    /**
     * Spawns a GoldCoin at a fixed position.
     *
     * @param pos target position
     */
    public GoldCoin(Position pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 15;
    }

    @Override
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "goldcoin.png";
    }
}
