package com.comp2042.strategy;

/**
 * Default strategy (Strategy pattern) for standard coins that award points without special side effects.
 */
public class StandardCoinStrategy implements PowerUpStrategy {

    /**
     * Constructs a {@code StandardCoinStrategy}.
     */
    public StandardCoinStrategy() {
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
    }
}
