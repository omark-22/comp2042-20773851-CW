package com.comp2042.strategy;

import com.comp2042.model.Game;

import java.util.Random;

/**
 * Strategy (Strategy pattern) that spawns additional obstacles on the grid and adjusts the win threshold.
 */
public class SpawnObstaclesStrategy implements PowerUpStrategy {
    private final Random random = new Random();

    /**
     * Constructs a {@code SpawnObstaclesStrategy}.
     */
    public SpawnObstaclesStrategy() {
    }

    @Override
    public void apply(PowerUpContext context) {
        Game game = context.getGame();
        game.clearTemporaryEffects(context.getSnake());
        int count = random.nextInt(Math.max(1, game.getWidth() * game.getHeight() / 20)) + 3;
        context.getObstacle().newObstacles(context.getSnake(), context.getCoin(), count);
        game.decMaxScore(context.getObstacle().getObstacles().size());
        game.setActivePowerUp("OBSTACLE HAZARD", 0);
    }

    @Override
    public String getEffectName() {
        return "OBSTACLE HAZARD";
    }
}
