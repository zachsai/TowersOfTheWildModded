package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Optional;
import java.util.function.IntPredicate;

/**
 * A minecraft:jigsaw structure that is skipped when any part of its base has no ground close below it,
 * or it would sit too low. See {@link TowerBaseCheck}.
 * Same JSON fields as minecraft:jigsaw. Used by the End tower: over the End void the surface heightmap
 * has no surface to project to, so a plain jigsaw starts at the bottom of the world and floats there.
 */
public final class GroundedJigsawStructure extends Structure {
    public static final MapCodec<GroundedJigsawStructure> CODEC =
            JigsawStructure.CODEC.xmap(GroundedJigsawStructure::new, structure -> structure.jigsaw);

    public static final StructureType<GroundedJigsawStructure> TYPE = () -> CODEC;

    // JigsawStructure is final, so it is wrapped instead of extended.
    private final JigsawStructure jigsaw;

    private GroundedJigsawStructure(JigsawStructure jigsaw) {
        super(new StructureSettings(jigsaw.biomes(), jigsaw.spawnOverrides(), jigsaw.step(), jigsaw.terrainAdaptation()));
        this.jigsaw = jigsaw;
    }

    /** Registers the type as totw_modded:grounded_jigsaw. Called once from onInitialize. */
    public static void register() {
        Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(TowersOfTheWildModded.MODID, "grounded_jigsaw"), TYPE);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return jigsaw.findGenerationPoint(context).filter(stub -> isGrounded(context, stub.position()));
    }

    /** The stub position is the centre of the start piece, already rotated. The base sits one block below it. */
    private static boolean isGrounded(GenerationContext context, BlockPos centre) {
        // An empty column reports the terrain generator's floor, which can be above the dimension's floor (Enderscape).
        int terrainFloor = Math.max(context.chunkGenerator().getMinY(), context.heightAccessor().getMinY());
        return TowerBaseCheck.isGrounded(centre.getY() - 1, terrainFloor, new TowerBaseCheck.Terrain() {
            @Override
            public int firstFreeHeight(int dx, int dz) {
                return context.chunkGenerator().getFirstFreeHeight(centre.getX() + dx, centre.getZ() + dz,
                        Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            }

            @Override
            public IntPredicate solidColumn(int dx, int dz) {
                return context.chunkGenerator().getBaseColumn(centre.getX() + dx, centre.getZ() + dz,
                        context.heightAccessor(), context.randomState())::isSolid;
            }
        });
    }

    @Override
    public StructureType<?> type() {
        return TYPE;
    }
}
