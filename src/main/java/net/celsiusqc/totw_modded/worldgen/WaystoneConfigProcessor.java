package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jspecify.annotations.Nullable;

/**
 * Removes or replaces tower waystones according to totw_modded-common.toml.
 * Does nothing while waystones = true.
 */
public class WaystoneConfigProcessor implements StructureProcessor {
    public static final TagKey<Block> TOWER_WAYSTONES =
            BlockTags.create(Identifier.fromNamespaceAndPath(TowersOfTheWildModded.MODID, "tower_waystones"));

    public static final WaystoneConfigProcessor INSTANCE = new WaystoneConfigProcessor();
    public static final MapCodec<WaystoneConfigProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TowersOfTheWildModded.MODID);
    public static final RegistryObject<MapCodec<WaystoneConfigProcessor>> TYPE =
            PROCESSORS.register("waystone_config", () -> CODEC);

    private WaystoneConfigProcessor() {
    }

    @Override
    public StructureTemplate.@Nullable StructureBlockInfo processBlock(LevelReader level, BlockPos targetPosition,
                                                                       BlockPos referencePos, BlockPos templateRelativePos,
                                                                       StructureTemplate.StructureBlockInfo processedBlockInfo,
                                                                       StructurePlaceSettings settings,
                                                                       @Nullable StructureTemplate template) {
        if (processedBlockInfo == null) {
            return null;
        }
        BlockState waystone = processedBlockInfo.state();
        if (!waystone.is(TOWER_WAYSTONES) || TotwConfig.keepWaystones()) {
            return processedBlockInfo;
        }

        BlockState replacement = TotwConfig.replacementState();
        boolean upperHalf = isUpperHalf(waystone);
        BlockState result;
        if (replacement.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            // Two-tall replacement: lower half where the waystone's lower half was, upper where the upper was.
            result = copyFacing(waystone, replacement)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, upperHalf ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
        } else if (upperHalf) {
            // One-block replacement: only the lower spot gets it, so it is never stacked twice.
            result = Blocks.AIR.defaultBlockState();
        } else {
            result = copyFacing(waystone, replacement);
        }
        // Null NBT: the waystone's block entity data is dropped.
        return new StructureTemplate.StructureBlockInfo(processedBlockInfo.pos(), result, null);
    }

    /** Reads the waystone's "half" property; anything that is not "upper" counts as the lower half. */
    private static boolean isUpperHalf(BlockState state) {
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
        }
        Property<?> half = state.getBlock().getStateDefinition().getProperty("half");
        return half != null && "upper".equals(valueName(state, half));
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    /** Copies the waystone's facing onto the replacement when the replacement can face that way. */
    private static BlockState copyFacing(BlockState from, BlockState to) {
        Property<?> fromFacing = from.getBlock().getStateDefinition().getProperty("facing");
        Property<?> toFacing = to.getBlock().getStateDefinition().getProperty("facing");
        if (fromFacing != null && toFacing != null
                && fromFacing.getValueClass() == Direction.class && toFacing.getValueClass() == Direction.class) {
            @SuppressWarnings("unchecked")
            Property<Direction> fromDir = (Property<Direction>) fromFacing;
            @SuppressWarnings("unchecked")
            Property<Direction> toDir = (Property<Direction>) toFacing;
            Direction direction = from.getValue(fromDir);
            if (toDir.getPossibleValues().contains(direction)) {
                return to.setValue(toDir, direction);
            }
        }
        return to;
    }

    @Override
    public MapCodec<? extends StructureProcessor> codec() {
        return TYPE.get();
    }
}
