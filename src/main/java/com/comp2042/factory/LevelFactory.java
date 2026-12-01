package com.comp2042.factory;

import com.comp2042.model.Level;
import com.comp2042.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory (Factory pattern) creating structured playable {@link Level} configurations for Campaign mode.
 */
public final class LevelFactory {

    /** Total number of playable campaign levels. */
    public static final int TOTAL_LEVELS = 3;

    private LevelFactory() {
        // Utility factory
    }

    /**
     * Builds the {@link Level} configuration for the given level number and grid dimensions.
     *
     * @param levelNumber 1-based level number (1..3)
     * @param width       grid width in cells
     * @param height      grid height in cells
     * @return configured {@link Level}
     */
    public static Level createLevel(int levelNumber, int width, int height) {
        return switch (levelNumber) {
            case 2 -> createLabyrinthLevel(width, height);
            case 3 -> createSpeedArenaLevel(width, height);
            default -> createGrasslandLevel();
        };
    }

    private static Level createGrasslandLevel() {
        return new Level(
                1,
                "Classic Grassland",
                40,
                1.0,
                false,
                "feffe4",
                "2c3e50",
                List.of()
        );
    }

    private static Level createLabyrinthLevel(int width, int height) {
        List<Position> walls = new ArrayList<>();
        int midY = height / 2;
        // Symmetrical horizontal bars above and below center lane
        for (int x = 4; x < width - 4; x++) {
            if (x != width / 2 && x != width / 2 - 1) {
                if (midY - 5 >= 0) {
                    walls.add(new Position(x, midY - 5));
                }
                if (midY + 5 < height) {
                    walls.add(new Position(x, midY + 5));
                }
            }
        }
        return new Level(
                2,
                "Stone Labyrinth",
                100,
                1.15,
                true,
                "eef5db",
                "34495e",
                walls
        );
    }

    private static Level createSpeedArenaLevel(int width, int height) {
        List<Position> walls = new ArrayList<>();
        // Corner bunkers (safe from center spawn lane)
        int[][] offsets = {{2, 2}, {3, 2}, {2, 3}};
        for (int[] off : offsets) {
            int ox = off[0];
            int oy = off[1];
            addSafe(walls, ox, oy, width, height);
            addSafe(walls, width - 1 - ox, oy, width, height);
            addSafe(walls, ox, height - 1 - oy, width, height);
            addSafe(walls, width - 1 - ox, height - 1 - oy, width, height);
        }
        // Vertical gate pillars away from center spawn row
        int leftPillarX = Math.max(4, width / 4);
        int rightPillarX = Math.min(width - 5, (width * 3) / 4);
        for (int y = 4; y < height - 4; y++) {
            if (Math.abs(y - height / 2) > 2) {
                addSafe(walls, leftPillarX, y, width, height);
                addSafe(walls, rightPillarX, y, width, height);
            }
        }
        return new Level(
                3,
                "Speed Arena",
                180,
                1.35,
                true,
                "e8f4f8",
                "1a252f",
                walls
        );
    }

    private static void addSafe(List<Position> list, int x, int y, int width, int height) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            Position p = new Position(x, y);
            if (!list.contains(p)) {
                list.add(p);
            }
        }
    }
}
