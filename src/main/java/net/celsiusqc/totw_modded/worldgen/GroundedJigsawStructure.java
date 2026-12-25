package net.celsiusqc.totw_modded.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;

/**
 * A minecraft:jigsaw structure that is skipped when any part of its base has no ground close below it,
 * or it would sit too low. See {@link TowerBaseCheck}.
 * Same JSON fields as minecraft:jigsaw. Used by the End tower: over the End void the surface heightmap
 * has no surface to project to, so a plain jigsaw starts at the bottom of the world and floats there.
 */
public final class GroundedJigsawStructure extends Structure {
    public static final MapCodec<GroundedJigsawStructure> CODEC =
            JigsawStructure.CODEC.xmap(GroundedJigsawStructure::new, structure -> structure.jigsaw);

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, TowersOfTheWildModded.MODID);
    public static final DeferredHolder<StructureType<?>, StructureType<GroundedJigsawStructure>> TYPE =
            STRUCTURE_TYPES.register("grounded_jigsaw", () -> () -> CODEC);

    // JigsawStructure is final, so it is wrapped instead of extended.
    private final JigsawStructure jigsaw;

    private GroundedJigsawStructure(JigsawStructure jigsaw) {
        super(new StructureSettings(jigsaw.biomes(), jigsaw.spawnOverrides(), jigsaw.step(), jigsaw.terrainAdaptation()));
        this.jigsaw = jigsaw;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Optional<GenerationStub> found = jigsaw.findGenerationPoint(context).filter(context::isValidBiome);
        if (found.isEmpty()) {
            return found;
        }
        // Build the pieces now, so the check uses the real base. They are handed on, not built twice.
        StructurePiecesBuilder builder = found.get().getPiecesBuilder();
        if (builder.isEmpty()) {
            return Optional.empty();
        }
        List<StructurePiece> pieces = builder.build().pieces();
        BoundingBox base = pieces.getFirst().getBoundingBox();
        if (!TowerBaseCheck.isHighEnough(base.minY()) || !TowerTerrain.isGrounded(context.chunkGenerator(), context.randomState(),
                context.heightAccessor(), base, TowerTerrain.beardFor(pieces, terrainAdaptation()))) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(found.get().position(), Either.right(builder)));
    }

    /**
     * Other structures can dig under the tower after its spot was checked: a BetterEnd lake cuts into the ground
     * at 239,3656 on seed cb113end. Fill those cells back in, the way woodland mansions support themselves.
     * Covers the whole base each time, not only this chunk's part: a lake can also dig back into a finished neighbour chunk.
     */
    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
                           BoundingBox chunkBox, ChunkPos chunkPos, PiecesContainer pieces) {
        BoundingBox base = pieces.pieces().getFirst().getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = base.minX(); x <= base.maxX(); x++) {
            for (int z = base.minZ(); z <= base.maxZ(); z++) {
                // Only this chunk and its direct neighbours can be changed at this stage.
                if (Math.abs((x >> 4) - chunkPos.x()) > 1 || Math.abs((z >> 4) - chunkPos.z()) > 1) {
                    continue;
                }
                pos.set(x, base.minY(), z);
                int depth = TowerBaseCheck.supportDepth(base.minY(),
                        y -> level.getBlockState(pos.setY(y)).isFaceSturdy(level, pos, Direction.UP));
                for (int i = 1; i <= depth; i++) {
                    level.setBlock(pos.setY(base.minY() - i), Blocks.END_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }
}
