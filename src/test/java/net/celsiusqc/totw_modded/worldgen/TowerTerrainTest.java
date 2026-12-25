package net.celsiusqc.totw_modded.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs the check on the real vanilla End terrain, seed cb113end. */
class TowerTerrainTest {
    private static final LevelHeightAccessor END_HEIGHT = LevelHeightAccessor.create(0, 256);

    private static NoiseBasedChunkGenerator generator;
    private static RandomState randomState;

    @BeforeAll
    static void createEndGenerator() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HolderLookup.Provider registries = VanillaRegistries.createWorldLookup();
        generator = new NoiseBasedChunkGenerator(TheEndBiomeSource.create(registries.lookupOrThrow(Registries.BIOME)),
                registries.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.END));
        randomState = RandomState.createForGenerator(registries.lookupOrThrow(Registries.NOISE),
                WorldOptions.parseSeed("cb113end").orElseThrow(), generator, END_HEIGHT);
    }

    private static boolean grounded(BoundingBox base, Beardifier beard) {
        return TowerTerrain.isGrounded(generator, randomState, END_HEIGHT, base, beard);
    }

    private static Beardifier beard(BoundingBox base) {
        return new Beardifier(List.of(new Beardifier.Rigid(base, TerrainAdjustment.BEARD_THIN, 1)), List.of(), base.inflatedBy(24));
    }

    /** v3 dropped these towers. The game fills in the slope under them, and they stood on 81/81 solid blocks in v2. */
    @Test
    void countsTheGroundTheGameAddsUnderTheTower() {
        for (BoundingBox base : List.of(new BoundingBox(-1248, 54, 816, -1240, 84, 824),
                new BoundingBox(-7128, 53, 5032, -7120, 83, 5040))) {
            assertFalse(grounded(base, Beardifier.EMPTY), "bare terrain should have a gap at " + base);
            assertTrue(grounded(base, beard(base)), "tower should be accepted at " + base);
        }
    }

    @Test
    void stillRejectsOpenVoid() {
        // The same tower lifted 20 blocks: the added ground does not reach down to the terrain.
        BoundingBox lifted = new BoundingBox(-1248, 74, 816, -1240, 104, 824);
        assertFalse(grounded(lifted, Beardifier.EMPTY));
        // Over the empty ring between the main island and the outer islands.
        BoundingBox overVoid = new BoundingBox(500, 60, 500, 508, 90, 508);
        assertFalse(grounded(overVoid, beard(overVoid)));
    }
}
