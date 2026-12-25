package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.Codec;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.processor.StructureProcessor;
import net.minecraft.structure.processor.StructureProcessorType;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

/**
 * Applies totw_modded-common.toml to tower waystones.
 * Keeps, swaps or replaces them depending on the config and on which waystone mods are installed.
 */
public class WaystoneConfigProcessor extends StructureProcessor {
    public static final String MOD_ID = "totw_modded";
    public static final TagKey<Block> TOWER_WAYSTONES =
            TagKey.of(RegistryKeys.BLOCK, new Identifier(MOD_ID, "tower_waystones"));

    public static final WaystoneConfigProcessor INSTANCE = new WaystoneConfigProcessor();
    public static final Codec<WaystoneConfigProcessor> CODEC = Codec.unit(() -> INSTANCE);
    public static StructureProcessorType<WaystoneConfigProcessor> TYPE;

    private WaystoneConfigProcessor() {
    }

    /** Registers totw_modded:waystone_config in the vanilla structure processor registry. */
    public static void register() {
        TYPE = Registry.register(Registries.STRUCTURE_PROCESSOR, new Identifier(MOD_ID, "waystone_config"), () -> CODEC);
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo process(WorldView world, BlockPos pos, BlockPos pivot,
                                                        StructureTemplate.StructureBlockInfo originalBlockInfo,
                                                        StructureTemplate.StructureBlockInfo currentBlockInfo,
                                                        StructurePlacementData data) {
        if (currentBlockInfo == null) {
            return null;
        }
        BlockState waystone = currentBlockInfo.state;
        TotwConfig.WaystoneChoice choice = TotwConfig.waystoneChoice();
        if (choice == TotwConfig.WaystoneChoice.KEEP) {
            return currentBlockInfo;
        }
        boolean upperHalf;
        Direction facing;
        if (waystone.isIn(TOWER_WAYSTONES)) {
            upperHalf = isUpperHalf(waystone);
            facing = facingOf(waystone);
        } else {
            // Without the Waystones mod the game has already turned its blocks into air.
            MissingWaystones.Half missing = MissingWaystones.find(originalBlockInfo);
            if (missing == null) {
                return currentBlockInfo;
            }
            upperHalf = missing.upper();
            facing = missing.facing();
        }

        BlockState replacement = choice == TotwConfig.WaystoneChoice.FWAYSTONES
                ? markGenerated(TotwConfig.fwaystonesState()) : TotwConfig.replacementState();
        BlockState result;
        if (replacement.contains(Properties.DOUBLE_BLOCK_HALF)) {
            // Two-tall replacement: lower half where the waystone's lower half was, upper where the upper was.
            result = withFacing(replacement, facing)
                    .with(Properties.DOUBLE_BLOCK_HALF, upperHalf ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
        } else if (upperHalf) {
            // One-block replacement: only the lower spot gets it, so it is never stacked twice.
            result = Blocks.AIR.getDefaultState();
        } else {
            result = withFacing(replacement, facing);
        }
        if (choice == TotwConfig.WaystoneChoice.FWAYSTONES) {
            result = turnWithTower(result, facing, data);
        }
        // Null NBT: the waystone's block entity data is dropped.
        return new StructureTemplate.StructureBlockInfo(currentBlockInfo.pos, result, null);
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

    /** Marks a Wraith Waystones block as world-generated, like that mod's own structures do. */
    private static BlockState markGenerated(BlockState state) {
        return state.getBlock().getStateManager().getProperty("generated") instanceof BooleanProperty generated
                ? state.with(generated, true) : state;
    }

    /** The direction the waystone faces, or null when it has none. */
    @SuppressWarnings("unchecked")
    private static Direction facingOf(BlockState state) {
        Property<?> facing = state.getBlock().getStateManager().getProperty("facing");
        return facing != null && facing.getType() == Direction.class ? state.get((Property<Direction>) facing) : null;
    }

    /** Turns the replacement to the waystone's facing when the replacement can face that way. */
    @SuppressWarnings("unchecked")
    private static BlockState withFacing(BlockState to, Direction direction) {
        Property<?> facing = to.getBlock().getStateManager().getProperty("facing");
        if (direction != null && facing != null && facing.getType() == Direction.class) {
            try {
                return to.with((Property<Direction>) facing, direction);
            } catch (IllegalArgumentException e) {
                return to; // the replacement cannot face that way (e.g. horizontal-only)
            }
        }
        return to;
    }

    /**
     * The game turns placed blocks with the tower, but Wraith Waystones' block ignores that.
     * When it does, set the final direction here instead.
     */
    private static BlockState turnWithTower(BlockState state, Direction facing, StructurePlacementData data) {
        if (facing == null) {
            return state;
        }
        Direction wanted = data.getRotation().rotate(data.getMirror().apply(facing));
        BlockState placed = state.mirror(data.getMirror()).rotate(data.getRotation());
        return placed == state ? withFacing(state, wanted) : state;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TYPE;
    }
}
