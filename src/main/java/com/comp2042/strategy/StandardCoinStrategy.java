package com.comp2042.strategy;

/**
 * Default strategy for standard coins that award points without special side effects.
 */
public class StandardCoinStrategy implements PowerUpStrategy {

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
    }
}
