package com.comp2042.factory;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.FreezeCoin;
import com.comp2042.model.coin.GhostCoin;
import com.comp2042.model.coin.GoldCoin;
import com.comp2042.model.coin.RainbowCoin;
import com.comp2042.model.coin.ShrinkCoin;
import com.comp2042.model.coin.SilverCoin;

import java.util.Random;

/**
 * Factory (Factory pattern) responsible for instantiating standard and power-up coins
 * based on game settings and deterministic/random roll selection.
 */
public class CoinFactory {
    private final Random random;

    /**
     * Constructs a {@code CoinFactory} using a default {@link Random} generator.
     */
    public CoinFactory() {
        this(new Random());
    }

    /**
     * Constructs a {@code CoinFactory} with an explicit {@link Random} source (for testing).
     *
     * @param random random generator
     */
    public CoinFactory(Random random) {
        this.random = random;
    }

    /**
     * Creates the next coin for the board.
     *
     * @param game     active game configuration
     * @param snake    active snake
     * @param obstacle obstacle manager
     * @return newly spawned {@link Coin}
     */
    public Coin createNextCoin(Game game, Snake snake, Obstacle obstacle) {
        if (!game.isPowerUp()) {
            return new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        }
        int roll = random.nextInt(14);
        return createCoinByRoll(roll, game, snake, obstacle);
    }

    /**
     * Creates a coin corresponding to a specific roll index {@code [0, 13]}.
     *
     * @param roll     roll value
     * @param game     active game configuration
     * @param snake    active snake
     * @param obstacle obstacle manager
     * @return created {@link Coin}
     */
    public Coin createCoinByRoll(int roll, Game game, Snake snake, Obstacle obstacle) {
        int w = game.getWidth();
        int h = game.getHeight();
        return switch (roll) {
            case 1 -> new GoldCoin(w, h, snake, obstacle);
            case 2 -> new RainbowCoin(w, h, snake, obstacle);
            case 3 -> new BlueCoin(w, h, snake, obstacle);
            case 4 -> obstacle.getObstacles().isEmpty()
                    ? new SilverCoin(w, h, snake, obstacle)
                    : new Coin(w, h, snake, obstacle);
            case 5 -> new GhostCoin(w, h, snake, obstacle);
            case 6 -> new FreezeCoin(w, h, snake, obstacle);
            case 7 -> snake.getLength() > 4
                    ? new ShrinkCoin(w, h, snake, obstacle)
                    : new GoldCoin(w, h, snake, obstacle);
            default -> new Coin(w, h, snake, obstacle);
        };
    }
}
