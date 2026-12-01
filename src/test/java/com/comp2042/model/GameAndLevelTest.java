package com.comp2042.model;

import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;
import com.comp2042.factory.LevelFactory;
import com.comp2042.model.coin.GoldCoin;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameAndLevelTest {

    @Test
    void levelFactoryCreatesThreeDistinctLevels() {
        Level l1 = LevelFactory.createLevel(1, 20, 20);
        Level l2 = LevelFactory.createLevel(2, 20, 20);
        Level l3 = LevelFactory.createLevel(3, 20, 20);

        assertEquals(1, l1.getLevelNumber());
        assertTrue(l1.getPresetObstacles().isEmpty());
        assertEquals(2, l2.getLevelNumber());
        assertFalse(l2.getPresetObstacles().isEmpty());
        assertEquals(3, l3.getLevelNumber());
        assertFalse(l3.getPresetObstacles().isEmpty());
    }

    @Test
    void campaignProgressionAndObserverNotificationsWork() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL, GameMode.CAMPAIGN);
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        List<GameEventType> events = new ArrayList<>();
        GameEventListener listener = (type, g) -> events.add(type);
        game.addListener(listener);

        game.setState(GameState.PLAYING);
        assertTrue(events.contains(GameEventType.STATE_CHANGED));

        for (int i = 0; i < 3; i++) {
            game.collectCoin(new GoldCoin(new Position(2, 2)), snake, obstacle);
        }
        assertEquals(45, game.getScorePoints());
        assertTrue(game.shouldAdvanceLevel());

        game.advanceToNextLevel(obstacle);
        assertEquals(2, game.getCurrentLevel().getLevelNumber());
        assertTrue(events.contains(GameEventType.LEVEL_COMPLETED));

        game.removeListener(listener);
        int sizeBefore = events.size();
        game.setState(GameState.PAUSED);
        assertEquals(sizeBefore, events.size());
    }

    @Test
    void powerUpTimerExpiresAndDifficultyFromCodeDefaultsToNormal() {
        assertEquals(Difficulty.EASY, Difficulty.fromCode('e'));
        assertEquals(Difficulty.HARD, Difficulty.fromCode('H'));
        assertEquals(Difficulty.NORMAL, Difficulty.fromCode('X'));

        Game game = new Game(20, 20, true, 'N');
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        snake.setGhostMode(true);
        game.setActivePowerUp("GHOST MODE", 1.0);

        assertFalse(game.tickPowerUpTimer(0.5, snake));
        assertTrue(game.tickPowerUpTimer(0.6, snake));
        assertFalse(snake.isGhostMode());
        assertEquals("", game.getActivePowerUpName());
    }
}
