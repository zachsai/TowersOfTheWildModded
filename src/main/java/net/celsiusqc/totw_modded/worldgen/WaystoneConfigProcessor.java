package net.celsiusqc.totw_modded.worldgen;

import com.mojang.serialization.MapCodec;
import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Applies totw_modded-common.toml to tower waystones.
 * Keeps, swaps or replaces them depending on the config and on which waystone mods are installed.
 */
public class WaystoneConfigProcessor extends StructureProcessor {
    public static final TagKey<Block> TOWER_WAYSTONES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(TowersOfTheWildModded.MODID, "tower_waystones"));

    public static final WaystoneConfigProcessor INSTANCE = new WaystoneConfigProcessor();
    public static final MapCodec<WaystoneConfigProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    public static StructureProcessorType<WaystoneConfigProcessor> TYPE;

    /** Registers totw_modded:waystone_config in the vanilla structure processor registry. Call once from onInitialize. */
    public static void register() {
        TYPE = Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR,
                Identifier.fromNamespaceAndPath(TowersOfTheWildModded.MODID, "waystone_config"),
                (StructureProcessorType<WaystoneConfigProcessor>) () -> CODEC);
    }

    private WaystoneConfigProcessor() {
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
                                                             StructureTemplate.StructureBlockInfo blockInfo,
                                                             StructureTemplate.StructureBlockInfo relativeBlockInfo,
                                                             StructurePlaceSettings settings) {
        if (relativeBlockInfo == null) {
            return null;
        }
        BlockState waystone = relativeBlockInfo.state();
        TotwConfig.WaystoneChoice choice = TotwConfig.waystoneChoice();
        if (choice == TotwConfig.WaystoneChoice.KEEP) {
            return relativeBlockInfo;
        }
        boolean upperHalf;
        Direction facing;
        if (waystone.is(TOWER_WAYSTONES)) {
            upperHalf = isUpperHalf(waystone);
            facing = facingOf(waystone);
        } else {
            // Without the Waystones mod the game has already turned its blocks into air.
            MissingWaystones.Half missing = MissingWaystones.find(blockInfo);
            if (missing == null) {
                return relativeBlockInfo;
            }
            upperHalf = missing.upper();
            facing = missing.facing();
        }

        BlockState replacement = choice == TotwConfig.WaystoneChoice.FWAYSTONES
                ? markGenerated(TotwConfig.fwaystonesState()) : TotwConfig.replacementState();
        BlockState result;
        if (replacement.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            // Two-tall replacement: lower half where the waystone's lower half was, upper where the upper was.
            result = withFacing(replacement, facing)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, upperHalf ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
        } else if (upperHalf) {
            // One-block replacement: only the lower spot gets it, so it is never stacked twice.
            result = Blocks.AIR.defaultBlockState();
        } else {
            result = withFacing(replacement, facing);
        }
        if (choice == TotwConfig.WaystoneChoice.FWAYSTONES) {
            result = turnWithTower(result, facing, settings);
        }
        // Null NBT: the waystone's block entity data is dropped.
        return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), result, null);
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

    /** Marks a Wraith Waystones block as world-generated, like that mod's own structures do. */
    private static BlockState markGenerated(BlockState state) {
        return state.getBlock().getStateDefinition().getProperty("generated") instanceof BooleanProperty generated
                ? state.setValue(generated, true) : state;
    }

    /** The direction the waystone faces, or null when it has none. */
    @SuppressWarnings("unchecked")
    private static Direction facingOf(BlockState state) {
        Property<?> facing = state.getBlock().getStateDefinition().getProperty("facing");
        return facing != null && facing.getValueClass() == Direction.class ? state.getValue((Property<Direction>) facing) : null;
    }

    /** Turns the replacement to the waystone's facing when the replacement can face that way. */
    @SuppressWarnings("unchecked")
    private static BlockState withFacing(BlockState to, Direction direction) {
        Property<?> facing = to.getBlock().getStateDefinition().getProperty("facing");
        if (direction != null && facing != null && facing.getValueClass() == Direction.class) {
            try {
                return to.setValue((Property<Direction>) facing, direction);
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
    private static BlockState turnWithTower(BlockState state, Direction facing, StructurePlaceSettings settings) {
        if (facing == null) {
            return state;
        }
        Direction wanted = settings.getRotation().rotate(settings.getMirror().mirror(facing));
        BlockState placed = state.mirror(settings.getMirror()).rotate(settings.getRotation());
        return placed == state ? withFacing(state, wanted) : state;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TYPE;
    }
}
