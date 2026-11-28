package com.comp2042.model.coin;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.SpawnObstaclesStrategy;

/**
 * Silver coin that dynamically spawns new obstacles on the grid when collected.
 */
public class SilverCoin extends Coin {

    /**
     * Spawns a SilverCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public SilverCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new SpawnObstaclesStrategy());
    }

    /**
     * Spawns a SilverCoin at a fixed position.
     *
     * @param pos target position
     */
    public SilverCoin(Position pos) {
        super(pos, new SpawnObstaclesStrategy());
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String getImagePath() {
        return GameConstants.RES_BASE_PATH + "silvercoin.png";
    }
}
