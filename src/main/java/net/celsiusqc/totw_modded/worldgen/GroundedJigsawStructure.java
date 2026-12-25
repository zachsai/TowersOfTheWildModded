package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

/**
 * A minecraft:jigsaw structure that is skipped when any part of its base has no ground under it, or it would sit too low.
 * Same JSON fields as minecraft:jigsaw. Used by the End tower: over the End void the surface heightmap
 * has no surface to project to, so a plain jigsaw starts at the bottom of the world and floats there.
 */
public final class GroundedJigsawStructure extends Structure {
    /** Half the width of the 9x9 tower base: centre to edge. */
    private static final int BASE_RADIUS = 4;
    /** Surface this close to the bottom of the terrain counts as void. */
    private static final int MIN_GROUND_HEIGHT = 10;
    /** Lowest allowed y for the tower base. Lower ground is deep below the main End islands. */
    private static final int MIN_BASE_Y = 40;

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
        // The stub position is the centre of the start piece, already rotated. The base sits one block below it.
        return jigsaw.findGenerationPoint(context)
                .filter(stub -> stub.position().getY() - 1 >= MIN_BASE_Y && hasGround(context, stub.position()));
    }

    /** True if every cell of the tower base is above real ground. */
    private static boolean hasGround(GenerationContext context, BlockPos centre) {
        for (int x = centre.getX() - BASE_RADIUS; x <= centre.getX() + BASE_RADIUS; x++) {
            for (int z = centre.getZ() - BASE_RADIUS; z <= centre.getZ() + BASE_RADIUS; z++) {
                if (!hasGround(context, x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean hasGround(GenerationContext context, int x, int z) {
        int surface = context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        // An empty column reports the terrain generator's floor, which can be above the dimension's floor (Enderscape).
        int floor = Math.max(context.chunkGenerator().getMinY(), context.heightAccessor().getMinY());
        return surface > floor + MIN_GROUND_HEIGHT;
    }

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }
}
