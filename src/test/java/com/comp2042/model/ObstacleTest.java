package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleTest {

    @Test
    void newObstaclesStayWithinBoundsAndAvoidSnakeAndCoin() {
        Obstacle obstacle = new Obstacle(12, 12);
        Snake snake = new Snake(12, 12, false, obstacle);
        Coin coin = new Coin(new Position(2, 2));

        obstacle.newObstacles(snake, coin, 15);
        assertEquals(15, obstacle.getObstacles().size());

        for (Position p : obstacle.getObstacles()) {
            assertTrue(p.x() >= 0 && p.x() < 12);
            assertTrue(p.y() >= 0 && p.y() < 12);
            assertNotEquals(snake.getHead(), p);
            assertFalse(snake.getBody().contains(p));
            assertNotEquals(coin.getPos(), p);
        }
    }

    @Test
    void addObstacleIgnoresNullOutOfBoundsAndDuplicates() {
        Obstacle obstacle = new Obstacle(10, 10);
        obstacle.addObstacle(null);
        obstacle.addObstacle(new Position(-1, 5));
        obstacle.addObstacle(new Position(10, 5));
        obstacle.addObstacle(new Position(3, 4));
        obstacle.addObstacle(new Position(3, 4));

        assertEquals(1, obstacle.getObstacles().size());
        assertTrue(obstacle.contains(new Position(3, 4)));

        obstacle.reset();
        assertTrue(obstacle.getObstacles().isEmpty());
    }
}
