package net.celsiusqc.totw_modded.config;

import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Common config, saved as config/totw_modded-common.toml (same file, keys and comments as Forge/NeoForge).
 * Read once at startup by a small built-in reader; no config library is used.
 */
public final class TotwConfig {
    private static final Logger LOGGER = TowersOfTheWildModded.LOGGER;
    public static final String FILE_NAME = "totw_modded-common.toml";
    private static final String DEFAULT_REPLACEMENT = "minecraft:air";

    static final String DEFAULT_TEXT = """
            #Should towers keep their waystone at the top?
            #true  = towers keep their waystone (default, same as before).
            #false = the waystone is not placed. It is replaced by replacementBlock.
            #Only affects towers generated after the change. Restart the game or server after editing.
            waystones = true
            #Block placed instead of the waystone when waystones = false.
            #Use a block id such as "minecraft:air", "minecraft:lodestone" or a block from another mod
            #(for example a bonfire or an obelisk).
            #The waystone is two blocks tall:
            #  - a normal one-block block goes in the lower spot and the upper spot becomes air;
            #  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,
            #    facing the same way as the waystone did when it can.
            #Waystone data is never copied to the new block.
            #If the id is unknown or not a block, minecraft:air is used and one warning is logged.
            replacementBlock = "minecraft:air"
            """;

    private static volatile boolean waystones = true;
    private static volatile String replacementBlock = DEFAULT_REPLACEMENT;
    private static volatile BlockState cachedReplacement;

    private TotwConfig() {
    }

    /** Reads the file once (creating it with the defaults if it is missing). Never throws. */
    public static void load(Path file) {
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_TEXT, StandardCharsets.UTF_8);
            }
            parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("[totw_modded] Could not read or create {} ({}); using the default settings.", file, e.toString());
        }
    }

    static void parse(List<String> lines) {
        for (String raw : lines) {
            String line = raw.strip();
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("[") || eq <= 0) {
                continue;
            }
            String key = unquote(line.substring(0, eq).strip());
            String value = stripComment(line.substring(eq + 1)).strip();
            if (key.equals("waystones")) {
                if (value.equals("true") || value.equals("false")) {
                    waystones = Boolean.parseBoolean(value);
                } else {
                    LOGGER.warn("[totw_modded] waystones in {} must be true or false; using the default (true).", FILE_NAME);
                }
            } else if (key.equals("replacementBlock")) {
                if (isQuoted(value)) {
                    replacementBlock = value.substring(1, value.length() - 1);
                } else {
                    LOGGER.warn("[totw_modded] replacementBlock in {} must be a quoted block id; using the default ({}).", FILE_NAME, DEFAULT_REPLACEMENT);
                }
            }
        }
    }

    /** Removes a trailing # comment that is outside quotes. */
    private static String stripComment(String s) {
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '#') {
                return s.substring(0, i);
            }
        }
        return s;
    }

    private static boolean isQuoted(String s) {
        return s.length() >= 2 && (s.charAt(0) == '"' || s.charAt(0) == '\'') && s.charAt(s.length() - 1) == s.charAt(0);
    }

    private static String unquote(String s) {
        return isQuoted(s) ? s.substring(1, s.length() - 1) : s;
    }

    /** True when towers should keep their waystone. */
    public static boolean keepWaystones() {
        return waystones;
    }

    /** The block that replaces the waystone. Never null; falls back to air. Resolved on first use. */
    public static BlockState replacementState() {
        BlockState state = cachedReplacement;
        if (state != null) {
            return state;
        }
        synchronized (TotwConfig.class) {
            if (cachedReplacement == null) {
                cachedReplacement = resolve(replacementBlock);
            }
            return cachedReplacement;
        }
    }

    /** Forget the resolved block so the next use resolves it again (and may warn again). */
    public static void clearCache() {
        synchronized (TotwConfig.class) {
            cachedReplacement = null;
        }
    }

    private static BlockState resolve(String id) {
        Identifier key = id == null ? null : Identifier.tryParse(id.trim());
        if (key != null && BuiltInRegistries.BLOCK.containsKey(key)) {
            Block block = BuiltInRegistries.BLOCK.getValue(key);
            if (block != null) {
                return block.defaultBlockState();
            }
        }
        LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.defaultBlockState();
    }
}
