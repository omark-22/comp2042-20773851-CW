package com.comp2042.strategy;

/**
 * Strategy allowing the snake to wrap cleanly across board borders.
 */
public class BorderPassStrategy implements PowerUpStrategy {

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
