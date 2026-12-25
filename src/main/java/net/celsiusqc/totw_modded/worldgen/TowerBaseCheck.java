package net.celsiusqc.totw_modded.worldgen;

import java.util.function.IntPredicate;

/** Decides whether the 9x9 base of an End tower stands on real ground. No Minecraft classes, so it can be unit tested. */
final class TowerBaseCheck {
    /** Half the width of the 9x9 tower base: centre to edge. */
    static final int BASE_RADIUS = 4;
    /** Surface this close to the bottom of the terrain counts as void. */
    static final int MIN_GROUND_HEIGHT = 10;
    /** Lowest allowed y for the tower base. Lower ground is deep below the main End islands. */
    static final int MIN_BASE_Y = 40;
    /** Most empty blocks allowed between the tower base and the ground under any cell. */
    static final int MAX_GAP = 3;

    /** The terrain as the generator will make it, by x and z offset from the base centre. */
    interface Terrain {
        /** y of the first empty block above the surface. */
        int firstFreeHeight(int dx, int dz);

        /** Tells for each y in this column whether the block is solid. */
        IntPredicate solidColumn(int dx, int dz);
    }

    private TowerBaseCheck() {
    }

    /**
     * True if the base is high enough and every one of its 81 cells has ground close below it.
     *
     * @param baseY        y of the lowest tower blocks
     * @param terrainFloor lowest y the terrain can reach; an empty column reports this height
     */
    static boolean isGrounded(int baseY, int terrainFloor, Terrain terrain) {
        if (baseY < MIN_BASE_Y) {
            return false;
        }
        for (int dx = -BASE_RADIUS; dx <= BASE_RADIUS; dx++) {
            for (int dz = -BASE_RADIUS; dz <= BASE_RADIUS; dz++) {
                int firstFree = terrain.firstFreeHeight(dx, dz);
                boolean overVoid = firstFree <= terrainFloor + MIN_GROUND_HEIGHT;
                int gap = baseY - firstFree;
                if (overVoid || gap > MAX_GAP || !hasGroundBelow(baseY, terrain.solidColumn(dx, dz))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * The base replaces the surface block, so on the thin rim of an island the surface can look right
     * with nothing left below the tower. Look for solid ground under the base itself.
     */
    private static boolean hasGroundBelow(int baseY, IntPredicate solid) {
        for (int y = baseY - 1; y >= baseY - 1 - MAX_GAP; y--) {
            if (solid.test(y)) {
                return true;
            }
        }
        return false;
    }
}
