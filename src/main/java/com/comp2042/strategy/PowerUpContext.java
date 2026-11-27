package com.comp2042.strategy;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;

/**
 * Context passed to {@link PowerUpStrategy} implementations so coin effects
 * can modify game state without coupling to JavaFX controllers or timelines.
 */
public class PowerUpContext {
    private final Game game;
    private final Snake snake;
    private final Obstacle obstacle;
    private final Coin coin;

    /**
     * Constructs a power-up execution context.
     *
     * @param game     active game model
     * @param snake    active snake
     * @param obstacle obstacle manager
     * @param coin     collected coin
     */
    public PowerUpContext(Game game, Snake snake, Obstacle obstacle, Coin coin) {
        this.game = game;
        this.snake = snake;
        this.obstacle = obstacle;
        this.coin = coin;
    }

    /** @return active game model */
    public Game getGame() {
        return game;
    }

    /** @return active snake */
    public Snake getSnake() {
        return snake;
    }

    /** @return obstacle manager */
    public Obstacle getObstacle() {
        return obstacle;
    }

    /** @return collected coin */
    public Coin getCoin() {
        return coin;
    }
}
