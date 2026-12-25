package net.celsiusqc.totw_modded.worldgen;

import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/** Runs {@link TowerBaseCheck} on the terrain as it will be generated with the tower in it. */
final class TowerTerrain {
    /** How far around the tower the terrain change is applied; the same margin the game uses. */
    private static final int AFFECTED_RANGE = 24;

    private TowerTerrain() {
    }

    /**
     * Checks the ground under the base in the terrain as it will be generated with this tower in it.
     * Plain heightmap lookups leave out the ground that terrain_adaptation adds under the tower.
     */
    static boolean isGrounded(ChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor,
                              BoundingBox base, Beardifier beard) {
        int terrainFloor = Math.max(generator.getMinY(), heightAccessor.getMinY());
        if (!(generator instanceof NoiseBasedChunkGenerator noiseGenerator)) {
            return check(generator, randomState, heightAccessor, base, terrainFloor,
                    (dx, dz) -> generator.getBaseColumn(base.minX() + dx, base.minZ() + dz, heightAccessor, randomState));
        }
        NoiseSettings noise = noiseGenerator.generatorSettings().value().noiseSettings().clampToHeightAccessor(heightAccessor);
        if (noise.height() <= 0) {
            return false;
        }
        DensityVolume volume = new DensityVolume(base.getXSpan(), noise.height(), base.getZSpan(),
                base.minX(), noise.minY(), base.minZ());
        ContextMap fields = ContextMap.builder().set(Beardifier.CONTEXT_KEY, beard).build();
        try (NoiseChunk terrain = noiseGenerator.createNoiseChunk(randomState, volume, fields)) {
            return check(generator, randomState, heightAccessor, base, terrainFloor, terrain::prepareColumn);
        }
    }

    private static boolean check(ChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor,
                                 BoundingBox base, int terrainFloor, FinalColumns finalColumns) {
        return TowerBaseCheck.isGrounded(base.minY(), base.getXSpan(), base.getZSpan(), terrainFloor, new TowerBaseCheck.Terrain() {
            @Override
            public int naturalSurface(int dx, int dz) {
                return generator.getFirstFreeHeight(base.minX() + dx, base.minZ() + dz, Heightmap.Types.WORLD_SURFACE_WG,
                        heightAccessor, randomState);
            }

            @Override
            public IntPredicate solidColumn(int dx, int dz) {
                return finalColumns.get(dx, dz)::isSolid;
            }
        });
    }

    @FunctionalInterface
    private interface FinalColumns {
        NoiseColumn get(int dx, int dz);
    }

    /** The terrain change the game makes around these pieces. Same rules as Beardifier.forStructuresInChunk. */
    static Beardifier beardFor(List<StructurePiece> pieces, TerrainAdjustment adjustment) {
        if (adjustment == TerrainAdjustment.NONE) {
            return Beardifier.EMPTY;
        }
        List<Beardifier.Rigid> rigids = new ArrayList<>();
        List<JigsawJunction> junctions = new ArrayList<>();
        for (StructurePiece piece : pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece) {
                if (poolPiece.getElement().getProjection() == StructureTemplatePool.Projection.RIGID) {
                    rigids.add(new Beardifier.Rigid(piece.getBoundingBox(), adjustment, poolPiece.getGroundLevelDelta()));
                }
                junctions.addAll(poolPiece.getJunctions());
            } else {
                rigids.add(new Beardifier.Rigid(piece.getBoundingBox(), adjustment, 0));
            }
        }
        BoundingBox affected = pieces.getFirst().getBoundingBox().inflatedBy(AFFECTED_RANGE);
        return new Beardifier(rigids, junctions, affected);
    }
}
