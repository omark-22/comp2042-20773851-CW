package com.comp2042.strategy;

import com.comp2042.constant.GameConstants;

/**
 * Strategy (Strategy pattern) enabling Ghost Mode so the snake can phase safely through walls,
 * obstacles, and its own body for a limited duration.
 */
public class GhostModeStrategy implements PowerUpStrategy {

    /**
     * Constructs a {@code GhostModeStrategy}.
     */
    public GhostModeStrategy() {
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
        context.getSnake().setGhostMode(true);
        context.getGame().setActivePowerUp("GHOST MODE", GameConstants.POWERUP_DURATION_SECONDS);
    }

    @Override
    public String getEffectName() {
        return "GHOST MODE";
    }
}
