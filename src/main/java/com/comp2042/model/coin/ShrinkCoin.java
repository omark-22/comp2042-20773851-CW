package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.strategy.ShrinkSnakeStrategy;

/**
 * Emerald Shrink coin that trims up to 3 segments from the snake's tail while awarding bonus points.
 */
public class ShrinkCoin extends Coin {

    private static final int SHRINK_SEGMENTS = 3;

    /**
     * Spawns a ShrinkCoin at a random free position.
     *
     * @param width    grid width
     * @param height   grid height
     * @param snake    snake instance
     * @param obstacle obstacle manager
     */
    public ShrinkCoin(int width, int height, Snake snake, Obstacle obstacle) {
        super(width, height, snake, obstacle, new ShrinkSnakeStrategy(SHRINK_SEGMENTS));
    }

    /**
     * Spawns a ShrinkCoin at a fixed position.
     *
     * @param pos target position
     */
    public ShrinkCoin(Position pos) {
        super(pos, new ShrinkSnakeStrategy(SHRINK_SEGMENTS));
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
        return "2ecc71";
    }

    @Override
    public String getBadgeSymbol() {
        return "S";
    }
}
