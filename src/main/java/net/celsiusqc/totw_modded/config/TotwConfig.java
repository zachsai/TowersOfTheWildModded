package net.celsiusqc.totw_modded.config;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Common config, saved as config/totw_modded-common.toml.
 */
public final class TotwConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DEFAULT_REPLACEMENT = "minecraft:air";

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue WAYSTONES;
    private static final ForgeConfigSpec.ConfigValue<String> REPLACEMENT_BLOCK;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        WAYSTONES = builder
                .comment(
                        "Should towers keep their waystone at the top?",
                        "true  = towers keep their waystone (default, same as before).",
                        "false = the waystone is not placed. It is replaced by replacementBlock.",
                        "Only affects towers generated after the change. Restart the game or server after editing.")
                .define("waystones", true);

        REPLACEMENT_BLOCK = builder
                .comment(
                        "Block placed instead of the waystone when waystones = false.",
                        "Use a block id such as \"minecraft:air\", \"minecraft:lodestone\" or a block from another mod",
                        "(for example a bonfire or an obelisk).",
                        "The waystone is two blocks tall:",
                        "  - a normal one-block block goes in the lower spot and the upper spot becomes air;",
                        "  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,",
                        "    facing the same way as the waystone did when it can.",
                        "Waystone data is never copied to the new block.",
                        "If the id is unknown or not a block, minecraft:air is used and one warning is logged.")
                .define("replacementBlock", DEFAULT_REPLACEMENT, o -> o instanceof String);

        SPEC = builder.build();
    }

    private static volatile BlockState cachedReplacement;
    private static volatile String cachedReplacementId;

    private TotwConfig() {
    }

    /** True when towers should keep their waystone. Defaults to true if the config is not loaded. */
    public static boolean keepWaystones() {
        try {
            return !SPEC.isLoaded() || WAYSTONES.get();
        } catch (RuntimeException e) {
            return true;
        }
    }

    /** The replacementBlock text as configured, not checked. Defaults to air if the config is not loaded. */
    public static String replacementBlock() {
        try {
            return SPEC.isLoaded() ? REPLACEMENT_BLOCK.get() : DEFAULT_REPLACEMENT;
        } catch (RuntimeException e) {
            return DEFAULT_REPLACEMENT;
        }
    }

    /** Writes both settings to the config file. The config must be loaded. */
    public static void save(boolean waystones, String replacementBlock) {
        WAYSTONES.set(waystones);
        REPLACEMENT_BLOCK.set(replacementBlock);
        SPEC.save();
        clearCache();
    }

    /** The block that replaces the waystone. Never null; falls back to air. */
    public static BlockState replacementState() {
        String id = replacementBlock();
        BlockState state = cachedReplacement;
        if (state != null && id.equals(cachedReplacementId)) {
            return state;
        }
        synchronized (TotwConfig.class) {
            if (cachedReplacement == null || !id.equals(cachedReplacementId)) {
                cachedReplacement = resolve(id);
                cachedReplacementId = id;
            }
            return cachedReplacement;
        }
    }

    /** Forget the resolved block so the next use reads the config again (and may warn again). */
    public static void clearCache() {
        synchronized (TotwConfig.class) {
            cachedReplacement = null;
            cachedReplacementId = null;
        }
    }

    private static BlockState resolve(String id) {
        Identifier key = id == null ? null : Identifier.tryParse(id.trim());
        if (key != null && ForgeRegistries.BLOCKS.containsKey(key)) {
            Block block = ForgeRegistries.BLOCKS.getValue(key);
            if (block != null) {
                return block.defaultBlockState();
            }
        }
        LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.defaultBlockState();
    }
}
