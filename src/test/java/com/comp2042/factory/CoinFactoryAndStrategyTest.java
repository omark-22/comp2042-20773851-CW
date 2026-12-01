package com.comp2042.factory;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.*;
import com.comp2042.strategy.*;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CoinFactoryAndStrategyTest {

    @Test
    void coinFactoryProducesExpectedTypesAndFallbacks() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL, GameMode.CLASSIC);
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        CoinFactory factory = new CoinFactory(new Random(42));

        assertInstanceOf(GoldCoin.class, factory.createCoinByRoll(1, game, snake, obstacle));
        assertInstanceOf(RainbowCoin.class, factory.createCoinByRoll(2, game, snake, obstacle));
        assertInstanceOf(BlueCoin.class, factory.createCoinByRoll(3, game, snake, obstacle));
        assertInstanceOf(SilverCoin.class, factory.createCoinByRoll(4, game, snake, obstacle));
        assertInstanceOf(GhostCoin.class, factory.createCoinByRoll(5, game, snake, obstacle));
        assertInstanceOf(FreezeCoin.class, factory.createCoinByRoll(6, game, snake, obstacle));
        // Snake length <= 4 falls back to GoldCoin for roll 7
        assertInstanceOf(GoldCoin.class, factory.createCoinByRoll(7, game, snake, obstacle));

        // Obstacles present -> SilverCoin falls back to standard Coin
        obstacle.addObstacle(new Position(1, 1));
        assertEquals(Coin.class, factory.createCoinByRoll(4, game, snake, obstacle).getClass());
    }

    @Test
    void powerUpStrategiesModifyGameAndSnakeState() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL, GameMode.CLASSIC);
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        Coin coin = new Coin(new Position(1, 1));
        PowerUpContext ctx = new PowerUpContext(game, snake, obstacle, coin);

        new BorderPassStrategy().apply(ctx);
        assertTrue(snake.isIgnoreBorders());
        assertEquals("BORDER WRAP", game.getActivePowerUpName());

        new GhostModeStrategy().apply(ctx);
        assertTrue(snake.isGhostMode());
        assertFalse(snake.isIgnoreBorders());
        assertEquals("GHOST MODE", game.getActivePowerUpName());

        new FreezeSpeedStrategy().apply(ctx);
        assertTrue(game.getEffectiveSpeed() < game.getSpeed());
        assertEquals("SLOW MOTION", game.getActivePowerUpName());

        new SpeedBoostStrategy(5.0).apply(ctx);
        assertEquals(game.getSpeed() + 5.0, game.getEffectiveSpeed());
        assertEquals("SPEED BOOST", game.getActivePowerUpName());
    }
}
