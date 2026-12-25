package net.celsiusqc.totw_modded.worldgen;

import org.junit.jupiter.api.Test;

import java.util.function.IntBinaryOperator;
import java.util.function.IntPredicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TowerBaseCheckTest {
    private static final int BASE_Y = 144;
    /** Enderscape's End terrain floor. */
    private static final int FLOOR = -48;
    private static final int NO_GROUND = Integer.MIN_VALUE;

    private static boolean grounded(IntBinaryOperator groundY) {
        return grounded(groundY, (dx, dz) -> BASE_Y + 1);
    }

    /** Terrain given as the y of the highest solid block under the base in each cell, and the natural surface. */
    private static boolean grounded(IntBinaryOperator groundY, IntBinaryOperator naturalSurface) {
        return TowerBaseCheck.isGrounded(BASE_Y, 9, 9, FLOOR, new TowerBaseCheck.Terrain() {
            @Override
            public int naturalSurface(int dx, int dz) {
                return naturalSurface.applyAsInt(dx, dz);
            }

            @Override
            public IntPredicate solidColumn(int dx, int dz) {
                return y -> y == groundY.applyAsInt(dx, dz);
            }
        });
    }

    @Test
    void acceptsLevelGround() {
        assertTrue(grounded((dx, dz) -> BASE_Y - 1));
    }

    @Test
    void rejectsCliffEdge() {
        // Enderscape, seed cb113end, -7128,5032: about a third of the base hung 20 blocks above the next ledge.
        assertFalse(grounded((dx, dz) -> dx >= 6 ? BASE_Y - 21 : BASE_Y - 1));
    }

    @Test
    void rejectsThinIslandRim() {
        // Enderscape, seed cb113end, -4752,4544: one block thick at the edge, and the base replaces that block.
        assertFalse(grounded((dx, dz) -> dx >= 6 ? BASE_Y : BASE_Y - 1));
    }

    @Test
    void checksEveryCellForGapsOverThree() {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                int cellX = x;
                int cellZ = z;
                assertTrue(grounded((dx, dz) -> dx == cellX && dz == cellZ ? BASE_Y - 4 : BASE_Y - 1), "gap 3 at " + x + "," + z);
                assertFalse(grounded((dx, dz) -> dx == cellX && dz == cellZ ? BASE_Y - 5 : BASE_Y - 1), "gap 4 at " + x + "," + z);
            }
        }
    }

    @Test
    void rejectsVoid() {
        assertFalse(grounded((dx, dz) -> dx == 0 && dz == 4 ? NO_GROUND : BASE_Y - 1));
        // The game can build a ledge under the tower over open void. That does not count: the natural surface must be there.
        assertFalse(grounded((dx, dz) -> BASE_Y - 1, (dx, dz) -> dx == 0 && dz == 4 ? FLOOR : BASE_Y + 1));
        assertFalse(grounded((dx, dz) -> BASE_Y - 1, (dx, dz) -> FLOOR + 10));
        assertTrue(grounded((dx, dz) -> BASE_Y - 1, (dx, dz) -> FLOOR + 11));
    }

    @Test
    void rejectsBaseBelowForty() {
        assertFalse(TowerBaseCheck.isHighEnough(39));
        assertTrue(TowerBaseCheck.isHighEnough(40));
    }

    @Test
    void fillsHoleDugByAnotherStructure() {
        // BetterEnd, seed cb113end, 239,3656: base at y60, a lake left air at y57-59 and water at y56, end stone from y55.
        assertEquals(4, TowerBaseCheck.supportDepth(60, y -> y <= 55));
        // Small gaps stay as they are, and open void is not bridged.
        assertEquals(0, TowerBaseCheck.supportDepth(60, y -> y <= 56));
        assertEquals(0, TowerBaseCheck.supportDepth(60, y -> false));
        assertEquals(16, TowerBaseCheck.supportDepth(60, y -> y <= 43));
        assertEquals(0, TowerBaseCheck.supportDepth(60, y -> y <= 42));
    }
}
