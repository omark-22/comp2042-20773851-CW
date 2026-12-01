package com.comp2042.service;

import com.comp2042.event.GameEventType;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void missingOrMalformedFileReturnsZero() throws IOException {
        Path missing = tempDir.resolve("missing.dat");
        assertEquals(0, new HighScoreService(missing).getHighScore());

        Path malformed = tempDir.resolve("bad.dat");
        Files.writeString(malformed, "not-a-number");
        assertEquals(0, new HighScoreService(malformed).getHighScore());
    }

    @Test
    void updateIfHigherPersistsAndObserverUpdatesOnGameOver() {
        Path file = tempDir.resolve("scores.dat");
        HighScoreService service = new HighScoreService(file);

        assertTrue(service.updateIfHigher(25));
        assertFalse(service.updateIfHigher(10));
        assertEquals(25, new HighScoreService(file).getHighScore());

        Game game = new Game(20, 20, false, Difficulty.NORMAL, GameMode.CLASSIC);
        game.addPoints(60);
        service.onGameEvent(GameEventType.GAME_OVER, game);
        assertEquals(60, service.getHighScore());
    }
}
