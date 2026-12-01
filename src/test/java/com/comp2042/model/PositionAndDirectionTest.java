package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionAndDirectionTest {

    @Test
    void translateReturnsNewOffsetPosition() {
        Position start = new Position(5, 8);
        Position moved = start.translate(-2, 3);
        assertEquals(new Position(3, 11), moved);
        assertEquals(new Position(5, 8), start);
    }

    @Test
    void moveAppliesDirectionDeltas() {
        Position origin = new Position(10, 10);
        assertEquals(new Position(10, 9), origin.move(Direction.UP));
        assertEquals(new Position(10, 11), origin.move(Direction.DOWN));
        assertEquals(new Position(9, 10), origin.move(Direction.LEFT));
        assertEquals(new Position(11, 10), origin.move(Direction.RIGHT));
    }

    @Test
    void isOppositeDetectsOppositeDirectionsAndHandlesNull() {
        assertTrue(Direction.UP.isOpposite(Direction.DOWN));
        assertTrue(Direction.DOWN.isOpposite(Direction.UP));
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT));
        assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT));

        assertFalse(Direction.UP.isOpposite(Direction.LEFT));
        assertFalse(Direction.UP.isOpposite(Direction.UP));
        assertFalse(Direction.LEFT.isOpposite(null));
    }
}
