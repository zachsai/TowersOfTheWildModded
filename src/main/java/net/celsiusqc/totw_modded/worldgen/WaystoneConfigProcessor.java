package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.processor.StructureProcessor;
import net.minecraft.structure.processor.StructureProcessorType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

/**
 * Removes or replaces tower waystones according to totw_modded-common.toml.
 * Does nothing while waystones = true.
 */
public class WaystoneConfigProcessor extends StructureProcessor {
    public static final TagKey<Block> TOWER_WAYSTONES = TagKey.of(RegistryKeys.BLOCK,
            Identifier.of("totw_modded", "tower_waystones"));

    public static final WaystoneConfigProcessor INSTANCE = new WaystoneConfigProcessor();
    public static final MapCodec<WaystoneConfigProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    public static StructureProcessorType<WaystoneConfigProcessor> TYPE;

    private WaystoneConfigProcessor() {
    }

    /** Registers totw_modded:waystone_config in the vanilla structure processor registry. */
    public static void register() {
        TYPE = Registry.register(Registries.STRUCTURE_PROCESSOR, Identifier.of("totw_modded", "waystone_config"),
                (StructureProcessorType<WaystoneConfigProcessor>) () -> CODEC);
    }

    @Override
    public StructureTemplate.StructureBlockInfo process(WorldView world, BlockPos pos, BlockPos pivot,
                                                       StructureTemplate.StructureBlockInfo originalBlockInfo,
                                                       StructureTemplate.StructureBlockInfo currentBlockInfo,
                                                       StructurePlacementData data) {
        if (currentBlockInfo == null) {
            return null;
        }
        BlockState waystone = currentBlockInfo.state();
        if (!waystone.isIn(TOWER_WAYSTONES) || TotwConfig.keepWaystones()) {
            return currentBlockInfo;
        }

        BlockState replacement = TotwConfig.replacementState();
        boolean upperHalf = isUpperHalf(waystone);
        BlockState result;
        if (replacement.contains(Properties.DOUBLE_BLOCK_HALF)) {
            // Two-tall replacement: lower half where the waystone's lower half was, upper where the upper was.
            result = copyFacing(waystone, replacement)
                    .with(Properties.DOUBLE_BLOCK_HALF, upperHalf ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
        } else if (upperHalf) {
            // One-block replacement: only the lower spot gets it, so it is never stacked twice.
            result = Blocks.AIR.getDefaultState();
        } else {
            result = copyFacing(waystone, replacement);
        }
        // Null NBT: the waystone's block entity data is dropped.
        return new StructureTemplate.StructureBlockInfo(currentBlockInfo.pos(), result, null);
    }

    /** Reads the waystone's "half" property; anything that is not "upper" counts as the lower half. */
    private static boolean isUpperHalf(BlockState state) {
        if (state.contains(Properties.DOUBLE_BLOCK_HALF)) {
            return state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
        }
        Property<?> half = state.getBlock().getStateManager().getProperty("half");
        return half != null && "upper".equals(valueName(state, half));
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.name(state.get(property));
    }

    /** Copies the waystone's facing onto the replacement when the replacement can face that way. */
    @SuppressWarnings("unchecked")
    private static BlockState copyFacing(BlockState from, BlockState to) {
        Property<?> fromFacing = from.getBlock().getStateManager().getProperty("facing");
        Property<?> toFacing = to.getBlock().getStateManager().getProperty("facing");
        if (fromFacing != null && toFacing != null
                && fromFacing.getType() == Direction.class && toFacing.getType() == Direction.class) {
            Direction direction = from.get((Property<Direction>) fromFacing);
            try {
                return to.with((Property<Direction>) toFacing, direction);
            } catch (IllegalArgumentException e) {
                return to; // the replacement cannot face that way (e.g. horizontal-only)
            }
        }
        return to;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TYPE;
    }
}
