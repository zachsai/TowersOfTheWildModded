package net.celsiusqc.totw_modded.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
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

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }
}
