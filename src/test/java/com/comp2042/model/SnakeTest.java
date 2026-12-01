package com.comp2042.model;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.coin.Coin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {

    @Test
    void initialSpawnHasExpectedHeadAndLength() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        assertEquals(new Position(10, 10), snake.getHead());
        assertEquals(2, snake.getLength());
        assertFalse(snake.isDead());
    }

    @Test
    void moveAndAteCoinGrowsSnakeWhenCoinEatenAndKeepsLengthOtherwise() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        Coin distantCoin = new Coin(new Position(0, 0));

        snake.move(Direction.LEFT);
        assertFalse(snake.ateCoin(distantCoin));
        assertEquals(new Position(9, 10), snake.getHead());
        assertEquals(2, snake.getLength());

        Coin nextCoin = new Coin(new Position(8, 10));
        snake.move(Direction.LEFT);
        assertTrue(snake.ateCoin(nextCoin));
        assertEquals(3, snake.getLength());
    }

    @Test
    void ateCoinHandlesNullWithoutThrowing() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        snake.move(Direction.LEFT);
        assertFalse(snake.ateCoin(null));
        assertEquals(2, snake.getLength());
    }

    @Test
    void solidBorderCausesDeathWhenOutOfBounds() {
        Snake snake = new Snake(10, 10, false, new Obstacle(10, 10));
        for (int i = 0; i < 6; i++) {
            snake.move(Direction.LEFT);
            if (!snake.isDead()) {
                snake.ateCoin(new Coin(new Position(0, 0)));
            }
        }
        assertTrue(snake.isDead());
    }

    @Test
    void borderWrapAndGhostModeWrapAcrossEdges() {
        Snake wrapSnake = new Snake(10, 10, true, new Obstacle(10, 10));
        for (int i = 0; i < 6; i++) {
            wrapSnake.move(Direction.LEFT);
            wrapSnake.ateCoin(new Coin(new Position(9, 9)));
        }
        assertFalse(wrapSnake.isDead());
        assertEquals(new Position(9, 5), wrapSnake.getHead());

        Snake ghostSnake = new Snake(10, 10, false, new Obstacle(10, 10));
        ghostSnake.setGhostMode(true);
        for (int i = 0; i < 6; i++) {
            ghostSnake.move(Direction.LEFT);
            ghostSnake.ateCoin(new Coin(new Position(9, 9)));
        }
        assertFalse(ghostSnake.isDead());
    }

    @Test
    void obstacleCollisionKillsUnlessGhostModeEnabled() {
        Obstacle obstacle = new Obstacle(20, 20);
        obstacle.addObstacle(new Position(9, 10));

        Snake normalSnake = new Snake(20, 20, false, obstacle);
        normalSnake.move(Direction.LEFT);
        assertTrue(normalSnake.isDead());

        Snake ghostSnake = new Snake(20, 20, false, obstacle);
        ghostSnake.setGhostMode(true);
        ghostSnake.move(Direction.LEFT);
        assertFalse(ghostSnake.isDead());
    }

    @Test
    void shrinkRespectsMinimumLengthAndZeroCount() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        for (int i = 0; i < 4; i++) {
            Position target = snake.getHead().move(Direction.LEFT);
            snake.move(Direction.LEFT);
            assertTrue(snake.ateCoin(new Coin(target)));
        }
        assertEquals(6, snake.getLength());

        snake.shrink(0);
        assertEquals(6, snake.getLength());

        snake.shrink(10);
        assertEquals(GameConstants.MIN_SNAKE_LENGTH, snake.getLength());
    }
}
