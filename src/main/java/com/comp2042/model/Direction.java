package com.comp2042.model;

/**
 * Represents the four cardinal movement directions of the snake on the grid.
 */
public enum Direction {
    /** Move upward (negative Y). */
    UP(0, -1, 0),
    /** Move downward (positive Y). */
    DOWN(0, 1, 180),
    /** Move leftward (negative X). */
    LEFT(-1, 0, 270),
    /** Move rightward (positive X). */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotationAngle;

    Direction(int dx, int dy, int rotationAngle) {
        this.dx = dx;
        this.dy = dy;
        this.rotationAngle = rotationAngle;
    }

    /**
     * Gets the horizontal unit delta for this direction.
     *
     * @return -1, 0, or 1
     */
    public int getDx() {
        return dx;
    }

    /**
     * Gets the vertical unit delta for this direction.
     *
     * @return -1, 0, or 1
     */
    public int getDy() {
        return dy;
    }

    /**
     * Gets the sprite rotation angle in degrees matching this direction.
     *
     * @return angle in degrees (0, 90, 180, 270)
     */
    public int getRotationAngle() {
        return rotationAngle;
    }

    /**
     * Determines whether the specified direction is directly opposite to this direction.
     *
     * @param other the direction to compare against
     * @return {@code true} if {@code other} is the exact opposite direction
     */
    public boolean isOpposite(Direction other) {
        if (other == null) {
            return false;
        }
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
}
