package com.comp2042;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Direction;
import com.comp2042.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure domain model representing the player's snake on a 2D grid.
 * Manages body segments, movement, boundary wrapping, and collision detection
 * without any dependency on UI or graphics frameworks.
 */
public class Snake {
    private boolean dead = false;
    private Position head;
    private final List<Position> body = new ArrayList<>();
    private final int gridWidth;
    private final int gridHeight;
    private boolean ignoreBorders = false;
    private boolean ghostMode = false;
    private final boolean noBorder;
    private final Obstacle obstacle;
    private Direction currentDirection = Direction.LEFT;

    /**
     * Creates a new {@code Snake} positioned at the center of the board facing left.
     *
     * @param gridWidth  width of the grid in cells
     * @param gridHeight height of the grid in cells
     * @param noBorder   whether screen-edge wrapping is enabled by default
     * @param obstacle   obstacle manager used for collision checks
     */
    public Snake(int gridWidth, int gridHeight, boolean noBorder, Obstacle obstacle) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.noBorder = noBorder;
        this.obstacle = obstacle;
        this.head = new Position(gridWidth / 2, gridHeight / 2);
        this.body.add(new Position(gridWidth / 2 + 1, gridHeight / 2));
    }

    /**
     * Advances the snake by one grid cell in the given direction,
     * applying border wrapping or collision checks as configured.
     *
     * @param direction movement direction for this tick
     */
    public void move(Direction direction) {
        if (dead) {
            return;
        }
        currentDirection = direction;
        body.add(head);
        Position nextHead = head.move(direction);

        if (isOutOfBounds(nextHead)) {
            if (ignoreBorders || noBorder || ghostMode) {
                nextHead = wrapPosition(nextHead);
            } else {
                body.remove(body.size() - 1);
                dead = true;
                return;
            }
        }

        if (!ghostMode && obstacle != null && obstacle.contains(nextHead)) {
            body.remove(body.size() - 1);
            dead = true;
            return;
        }

        // Tail tip (index 0) moves forward unless a coin is eaten, so ignore index 0 during move check
        if (!ghostMode && body.size() > 1 && body.subList(1, body.size()).contains(nextHead)) {
            body.remove(body.size() - 1);
            dead = true;
            return;
        }

        head = nextHead;
    }

    /**
     * Checks whether the snake's head is currently occupying the coin's position.
     * If it did not eat the coin, removes the trailing tail segment so length stays constant.
     *
     * @param coin the coin to check against
     * @return {@code true} if the snake ate the coin
     */
    public boolean ateCoin(Coin coin) {
        if (coin == null) {
            if (!body.isEmpty()) {
                body.remove(0);
            }
            return false;
        }
        boolean eaten = head.equals(coin.getPos());
        if (!eaten && !body.isEmpty()) {
            body.remove(0);
        }
        return eaten;
    }

    /**
     * Shrinks the snake's body by removing up to {@code count} segments from the tail,
     * while preserving at least {@link GameConstants#MIN_SNAKE_LENGTH} total segments.
     *
     * @param count maximum number of tail segments to remove
     */
    public void shrink(int count) {
        int minBodySize = Math.max(1, GameConstants.MIN_SNAKE_LENGTH - 1);
        for (int i = 0; i < count && body.size() > minBodySize; i++) {
            body.remove(0);
        }
    }

    private boolean isOutOfBounds(Position pos) {
        return pos.x() < 0 || pos.y() < 0 || pos.x() >= gridWidth || pos.y() >= gridHeight;
    }

    private Position wrapPosition(Position pos) {
        int wrappedX = Math.floorMod(pos.x(), gridWidth);
        int wrappedY = Math.floorMod(pos.y(), gridHeight);
        return new Position(wrappedX, wrappedY);
    }

    /**
     * Checks whether the snake head currently overlaps any of its body segments.
     *
     * @return {@code true} if a self-collision exists
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Returns an unmodifiable view of the snake's body positions from tail to neck.
     *
     * @return unmodifiable list of body positions
     */
    public List<Position> getBody() {
        return Collections.unmodifiableList(body);
    }

    /**
     * Returns the current position of the snake's head.
     *
     * @return head {@link Position}
     */
    public Position getHead() {
        return head;
    }

    /**
     * Returns the total length of the snake (head + body).
     *
     * @return snake length in cells
     */
    public int getLength() {
        return body.size() + 1;
    }

    /**
     * Indicates whether the snake has died from a collision.
     *
     * @return {@code true} if dead
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Enables or disables temporary border wrapping.
     *
     * @param ignore {@code true} to allow border wrapping
     */
    public void setIgnoreBorders(boolean ignore) {
        this.ignoreBorders = ignore;
    }

    /**
     * Returns whether temporary border wrapping is active.
     *
     * @return {@code true} if borders are ignored
     */
    public boolean isIgnoreBorders() {
        return ignoreBorders;
    }

    /**
     * Enables or disables Ghost Mode (passing through walls, obstacles, and body).
     *
     * @param ghostMode {@code true} to enable Ghost Mode
     */
    public void setGhostMode(boolean ghostMode) {
        this.ghostMode = ghostMode;
    }

    /**
     * Returns whether Ghost Mode is currently active.
     *
     * @return {@code true} if in Ghost Mode
     */
    public boolean isGhostMode() {
        return ghostMode;
    }

    /**
     * Returns the snake's current facing direction.
     *
     * @return current {@link Direction}
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Returns the sprite rotation angle for the snake's head.
     *
     * @return rotation angle in degrees
     */
    public int getSnakeDir() {
        return currentDirection.getRotationAngle();
    }
}
