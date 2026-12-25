package net.celsiusqc.totw_modded.worldgen;

import java.util.function.IntPredicate;

/** Decides whether the base of an End tower stands on real ground. No Minecraft classes, so it can be unit tested. */
final class TowerBaseCheck {
    /** Natural surface this close to the bottom of the terrain counts as void. */
    static final int MIN_GROUND_HEIGHT = 10;
    /** Lowest allowed y for the tower base. Lower ground is deep below the main End islands. */
    static final int MIN_BASE_Y = 40;
    /** Most empty blocks allowed between the tower base and the ground under any cell. */
    static final int MAX_GAP = 3;
    /** Deepest hole that is filled in under the base. */
    static final int MAX_SUPPORT_DEPTH = 16;

    /** The terrain by x and z offset from the lowest corner of the base. */
    interface Terrain {
        /** y of the first empty block above the natural surface, without the tower. An empty column gives the terrain floor. */
        int naturalSurface(int dx, int dz);

        /** Tells for each y in this column whether the block is solid in the final terrain, with the tower in it. */
        IntPredicate solidColumn(int dx, int dz);
    }

    private TowerBaseCheck() {
    }

    /** True if the base is high enough. Separate from {@link #isGrounded} because it needs no terrain. */
    static boolean isHighEnough(int baseY) {
        return baseY >= MIN_BASE_Y;
    }

    /**
     * True if no cell of the base is over natural void, and every cell has final ground close below it.
     * Looks under the base, not at the surface: the base replaces the surface block, so on the thin rim
     * of an island the surface can look right with nothing left below the tower.
     *
     * @param baseY        y of the lowest tower blocks
     * @param terrainFloor lowest y the terrain can reach
     */
    static boolean isGrounded(int baseY, int sizeX, int sizeZ, int terrainFloor, Terrain terrain) {
        for (int dx = 0; dx < sizeX; dx++) {
            for (int dz = 0; dz < sizeZ; dz++) {
                if (terrain.naturalSurface(dx, dz) <= terrainFloor + MIN_GROUND_HEIGHT
                        || !hasSolid(terrain.solidColumn(dx, dz), baseY - 1 - MAX_GAP, baseY - 1)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * How many blocks to fill in directly under one base cell, or 0 if the ground is close enough already.
     * 0 too when there is no ground within reach: that is open void, not something to bridge.
     */
    static int supportDepth(int baseY, IntPredicate solid) {
        for (int gap = 0; gap <= MAX_SUPPORT_DEPTH; gap++) {
            if (solid.test(baseY - 1 - gap)) {
                return gap > MAX_GAP ? gap : 0;
            }
        }
        return 0;
    }

    private static boolean hasSolid(IntPredicate solid, int minY, int maxY) {
        for (int y = maxY; y >= minY; y--) {
            if (solid.test(y)) {
                return true;
            }
        }
        return false;
    }
}
