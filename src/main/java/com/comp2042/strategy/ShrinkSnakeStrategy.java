package com.comp2042.strategy;

/**
 * Strategy that trims segments from the snake's tail to relieve crowded board pressure.
 */
public class ShrinkSnakeStrategy implements PowerUpStrategy {
    private final int segmentsToTrim;

    /**
     * Constructs a shrink strategy removing up to {@code segmentsToTrim} tail cells.
     *
     * @param segmentsToTrim number of segments to remove
     */
    public ShrinkSnakeStrategy(int segmentsToTrim) {
        this.segmentsToTrim = segmentsToTrim;
    }

    @Override
    public void apply(PowerUpContext context) {
        context.getGame().clearTemporaryEffects(context.getSnake());
        context.getSnake().shrink(segmentsToTrim);
        context.getGame().setActivePowerUp("SHRINK TAIL", 0);
    }

    @Override
    public String getEffectName() {
        return "SHRINK TAIL";
    }
}
