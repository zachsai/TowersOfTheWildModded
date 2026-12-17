package net.celsiusqc.totw_modded.config;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Common config, read once at start-up from config/totw_modded-common.toml.
 * Same file, keys, defaults and comments as the Forge/NeoForge builds; read by a tiny built-in reader.
 */
public final class TotwConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");
    private static final String FILE_NAME = "totw_modded-common.toml";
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
    private static volatile String replacementId = DEFAULT_REPLACEMENT;
    private static volatile BlockState cachedReplacement;

    private TotwConfig() {
    }

    /** Reads the config file once; creates it with the defaults when it is missing. */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        String text;
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_TEXT, StandardCharsets.UTF_8);
            }
            text = Files.readString(file, StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.warn("[totw_modded] Could not read or create {} ({}); using the default settings.", file, e.toString());
            return;
        }
        for (String rawLine : text.split("\n")) {
            String line = rawLine.replace("\uFEFF", "").trim();
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("[") || eq < 0) {
                continue;
            }
            String key = line.substring(0, eq).trim().replace("\"", "").replace("'", "");
            String value = line.substring(eq + 1).trim();
            if (key.equals("waystones")) {
                String word = value.contains("#") ? value.substring(0, value.indexOf('#')).trim() : value;
                if (word.equals("true") || word.equals("false")) {
                    waystones = word.equals("true");
                } else {
                    waystones = true;
                    warnBadValue(key, "true");
                }
            } else if (key.equals("replacementBlock")) {
                Optional<String> parsed = unquote(value);
                replacementId = parsed.orElse(DEFAULT_REPLACEMENT);
                if (parsed.isEmpty()) {
                    warnBadValue(key, "\"" + DEFAULT_REPLACEMENT + "\"");
                }
            }
        }
    }

    /** Text in "double" or 'single' quotes, optionally followed by a # comment; empty if it is not that. */
    private static Optional<String> unquote(String value) {
        if (value.length() < 2 || (value.charAt(0) != '"' && value.charAt(0) != '\'')) {
            return Optional.empty();
        }
        char quote = value.charAt(0);
        int end = value.indexOf(quote, 1);
        if (end < 0) {
            return Optional.empty();
        }
        String rest = value.substring(end + 1).trim();
        return rest.isEmpty() || rest.startsWith("#") ? Optional.of(value.substring(1, end)) : Optional.empty();
    }

    private static void warnBadValue(String key, String fallback) {
        LOGGER.warn("[totw_modded] {} in {} has a value that cannot be read; using the default {} instead.", key, FILE_NAME, fallback);
    }

    /** True when towers should keep their waystone. */
    public static boolean keepWaystones() {
        return waystones;
    }

    /** The block that replaces the waystone. Never null; falls back to air. */
    public static BlockState replacementState() {
        BlockState state = cachedReplacement;
        if (state != null) {
            return state;
        }
        synchronized (TotwConfig.class) {
            if (cachedReplacement == null) {
                cachedReplacement = resolve(replacementId);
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
        Optional<Block> block = key == null ? Optional.empty() : Registry.BLOCK.getOrEmpty(key);
        if (block.isPresent()) {
            return block.get().getDefaultState();
        }
        LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.getDefaultState();
    }
}
