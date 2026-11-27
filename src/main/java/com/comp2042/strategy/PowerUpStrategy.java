package com.comp2042.strategy;

/**
 * Strategy interface for polymorphic coin power-up effects (Open-Closed Principle).
 */
public interface PowerUpStrategy {

    /**
     * Applies this coin's effect to the game context.
     *
     * @param context execution context containing game, snake, obstacle, and coin
     */
    void apply(PowerUpContext context);

    /**
     * Returns a short human-readable label describing the effect, or empty string for standard coins.
     *
     * @return effect display name
     */
    default String getEffectName() {
        return "";
    }
}
