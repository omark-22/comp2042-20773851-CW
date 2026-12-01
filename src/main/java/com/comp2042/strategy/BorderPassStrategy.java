package com.comp2042.strategy;

/**
 * Strategy (Strategy pattern) allowing the snake to wrap cleanly across board borders.
 */
public class BorderPassStrategy implements PowerUpStrategy {

    /**
     * Constructs a {@code BorderPassStrategy}.
     */
    public BorderPassStrategy() {
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
        context.getSnake().setIgnoreBorders(true);
        context.getGame().setActivePowerUp("BORDER WRAP", 0);
    }

    @Override
    public String getEffectName() {
        return "BORDER WRAP";
    }
}
