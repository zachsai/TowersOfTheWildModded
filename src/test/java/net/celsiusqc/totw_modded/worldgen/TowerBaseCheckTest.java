package net.celsiusqc.totw_modded.worldgen;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntBinaryOperator;
import java.util.function.IntPredicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TowerBaseCheckTest {
    private static final int BASE_Y = 144;
    /** Enderscape's End terrain floor. */
    private static final int FLOOR = -48;
    /** On level ground the base replaces the top block, so the first free block is one above it. */
    private static final int LEVEL = BASE_Y + 1;

    private static boolean grounded(IntBinaryOperator firstFreeHeight) {
        return TowerBaseCheck.isGrounded(BASE_Y, FLOOR, terrain(firstFreeHeight, (dx, dz) -> 1000));
    }

    /** Terrain with this surface, solid for the given number of blocks below it. */
    private static TowerBaseCheck.Terrain terrain(IntBinaryOperator firstFreeHeight, IntBinaryOperator thickness) {
        return new TowerBaseCheck.Terrain() {
            @Override
            public int firstFreeHeight(int dx, int dz) {
                return firstFreeHeight.applyAsInt(dx, dz);
            }

            @Override
            public IntPredicate solidColumn(int dx, int dz) {
                int top = firstFreeHeight(dx, dz);
                return y -> y < top && y >= top - thickness.applyAsInt(dx, dz);
            }
        };
    }

    /** Level ground, except that the given cell has this many empty blocks between the base and the ground. */
    private static IntBinaryOperator gapAt(int x, int z, int gap) {
        return (dx, dz) -> dx == x && dz == z ? BASE_Y - gap : LEVEL;
    }

    @Test
    void acceptsLevelAndRisingGround() {
        assertTrue(grounded((dx, dz) -> LEVEL));
        assertTrue(grounded((dx, dz) -> LEVEL + 4 + dx));
    }

    @Test
    void rejectsCliffEdge() {
        // Enderscape, seed cb113end, -7128,5032: about a third of the base hung 20 blocks above the next ledge.
        assertFalse(grounded((dx, dz) -> dx >= 2 ? BASE_Y - 20 : LEVEL));
    }

    @Test
    void rejectsThinIslandRim() {
        // Enderscape, seed cb113end, -4752,4544: level surface, but one block thick at the edge, and the base replaces that block.
        assertFalse(TowerBaseCheck.isGrounded(BASE_Y, FLOOR, terrain((dx, dz) -> LEVEL, (dx, dz) -> dx >= 0 ? 1 : 9)));
        assertTrue(TowerBaseCheck.isGrounded(BASE_Y, FLOOR, terrain((dx, dz) -> LEVEL, (dx, dz) -> dx >= 0 ? 2 : 9)));
    }

    @Test
    void allowsGapsUpToThreeBlocks() {
        for (int gap = 1; gap <= 3; gap++) {
            assertTrue(grounded(gapAt(4, 4, gap)), "gap " + gap);
        }
        assertFalse(grounded(gapAt(4, 4, 4)));
    }

    @Test
    void checksEveryCell() {
        Set<List<Integer>> cells = new HashSet<>();
        assertTrue(grounded((dx, dz) -> {
            cells.add(List.of(dx, dz));
            return LEVEL;
        }));
        assertEquals(81, cells.size());
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                assertFalse(grounded(gapAt(x, z, 4)), "cell " + x + "," + z);
            }
        }
    }

    @Test
    void rejectsVoid() {
        assertFalse(grounded((dx, dz) -> dx == -4 && dz == 0 ? FLOOR : LEVEL));
        // Terrain floor just under the base: too close to the bottom even though the gap is fine.
        assertFalse(TowerBaseCheck.isGrounded(50, 41, terrain((dx, dz) -> 51, (dx, dz) -> 1000)));
    }

    @Test
    void rejectsBaseBelowForty() {
        assertFalse(TowerBaseCheck.isGrounded(39, 0, terrain((dx, dz) -> 40, (dx, dz) -> 1000)));
        assertTrue(TowerBaseCheck.isGrounded(40, 0, terrain((dx, dz) -> 41, (dx, dz) -> 1000)));
    }
}
