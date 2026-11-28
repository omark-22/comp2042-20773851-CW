package com.comp2042.strategy;

/**
 * Strategy that applies a temporary speed boost to the game loop.
 */
public class SpeedBoostStrategy implements PowerUpStrategy {
    private final double speedBonus;

    /**
     * Constructs a speed boost strategy.
     *
     * @param speedBonus additional frames per second added to base speed
     */
    public SpeedBoostStrategy(double speedBonus) {
        this.speedBonus = speedBonus;
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
        context.getGame().setSpeedOffset(speedBonus);
        context.getGame().setActivePowerUp("SPEED BOOST", 0);
    }

    @Override
    public String getEffectName() {
        return "SPEED BOOST";
    }
}
