package com.comp2042.model;

/**
 * Represents an immutable 2D grid coordinate within the game board.
 * Replaces {@code java.awt.Point} to decouple domain logic from AWT.
 *
 * @param x horizontal grid coordinate (zero-based)
 * @param y vertical grid coordinate (zero-based)
 */
public record Position(int x, int y) {

    /**
     * Returns a new {@code Position} offset by the specified deltas.
     *
     * @param dx horizontal offset
     * @param dy vertical offset
     * @return translated {@code Position}
     */
    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    /**
     * Returns a new {@code Position} shifted one grid cell in the given direction.
     *
     * @param direction movement direction
     * @return translated {@code Position}
     */
    public Position move(Direction direction) {
        return new Position(x + direction.getDx(), y + direction.getDy());
    }
}
