package com.comp2042.service;

import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;
import com.comp2042.model.Game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Persists and retrieves the player's all-time high score using a local data file.
 * Observes {@link GameEventListener} events to automatically save new records.
 */
public class HighScoreService implements GameEventListener {

    private final Path storagePath;
    private int highScore;

    /**
     * Constructs a {@code HighScoreService} storing records in the user's home directory.
     */
    public HighScoreService() {
        this(Paths.get(System.getProperty("user.home"), ".comp2042_snake_highscore.dat"));
    }

    /**
     * Constructs a {@code HighScoreService} backed by an explicit file path (for testing).
     *
     * @param storagePath path to the score persistence file
     */
    public HighScoreService(Path storagePath) {
        this.storagePath = storagePath;
        this.highScore = loadHighScore();
    }

    /**
     * Loads the persisted high score from disk, returning 0 if unavailable or malformed.
     *
     * @return stored high score
     */
    public int loadHighScore() {
        if (storagePath == null || !Files.exists(storagePath)) {
            return 0;
        }
        try {
            String raw = Files.readString(storagePath, StandardCharsets.UTF_8).trim();
            return Math.max(0, Integer.parseInt(raw));
        } catch (IOException | NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Updates and persists the high score if {@code score} exceeds the current record.
     *
     * @param score candidate score
     * @return {@code true} if a new high score was set and persisted
     */
    public boolean updateIfHigher(int score) {
        if (score > highScore) {
            highScore = score;
            saveHighScore(highScore);
            return true;
        }
        return false;
    }

    private void saveHighScore(int score) {
        if (storagePath == null) {
            return;
        }
        try {
            Path parent = storagePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(storagePath, Integer.toString(score), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Gracefully ignore disk write failures in restricted environments
        }
    }

    /** @return current best high score */
    public int getHighScore() {
        return highScore;
    }

    @Override
    public void onGameEvent(GameEventType eventType, Game game) {
        if (game != null && (eventType == GameEventType.COIN_COLLECTED
                || eventType == GameEventType.GAME_OVER
                || eventType == GameEventType.GAME_WON)) {
            updateIfHigher(game.getScorePoints());
        }
    }
}
