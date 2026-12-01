package com.comp2042.strategy;

import com.comp2042.constant.GameConstants;

/**
 * Strategy (Strategy pattern) temporarily slowing down the game tick rate for precision maneuvering.
 */
public class FreezeSpeedStrategy implements PowerUpStrategy {
    private static final double SLOW_FACTOR = 0.55;

    /**
     * Constructs a {@code FreezeSpeedStrategy}.
     */
    public FreezeSpeedStrategy() {
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
        context.getGame().setSpeedFactor(SLOW_FACTOR);
        context.getGame().setActivePowerUp("SLOW MOTION", GameConstants.POWERUP_DURATION_SECONDS);
    }

    @Override
    public String getEffectName() {
        return "SLOW MOTION";
    }
}
