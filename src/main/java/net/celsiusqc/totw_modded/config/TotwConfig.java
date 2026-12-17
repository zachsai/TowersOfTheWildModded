package net.celsiusqc.totw_modded.config;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Common config, saved as config/totw_modded-common.toml (same file, keys and comments as Forge/NeoForge).
 * Read once at startup by a small built-in reader, so no config library is needed.
 */
public final class TotwConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");
    public static final String FILE_NAME = "totw_modded-common.toml";
    private static final String DEFAULT_REPLACEMENT = "minecraft:air";

    /** Written when the file is missing; identical to the file Forge/NeoForge write. */
    public static final String DEFAULT_TEXT = ""
            + "#Should towers keep their waystone at the top?\n"
            + "#true  = towers keep their waystone (default, same as before).\n"
            + "#false = the waystone is not placed. It is replaced by replacementBlock.\n"
            + "#Only affects towers generated after the change. Restart the game or server after editing.\n"
            + "waystones = true\n"
            + "#Block placed instead of the waystone when waystones = false.\n"
            + "#Use a block id such as \"minecraft:air\", \"minecraft:lodestone\" or a block from another mod\n"
            + "#(for example a bonfire or an obelisk).\n"
            + "#The waystone is two blocks tall:\n"
            + "#  - a normal one-block block goes in the lower spot and the upper spot becomes air;\n"
            + "#  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,\n"
            + "#    facing the same way as the waystone did when it can.\n"
            + "#Waystone data is never copied to the new block.\n"
            + "#If the id is unknown or not a block, minecraft:air is used and one warning is logged.\n"
            + "replacementBlock = \"minecraft:air\"\n"
            + "\n";

    private static volatile boolean waystones = true;
    private static volatile String replacementId = DEFAULT_REPLACEMENT;
    private static volatile BlockState cachedReplacement;

    private TotwConfig() {
    }

    /** Reads the file once (creating it with the defaults if it is missing). Call from onInitialize. */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        if (!Files.exists(file)) {
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_TEXT, StandardCharsets.UTF_8);
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("[totw_modded] Could not create {} ({}); using the default settings.", file, e.toString());
            }
            return;
        }
        String text;
        try {
            text = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("[totw_modded] Could not read {} ({}); using the default settings.", file, e.toString());
            return;
        }
        for (String raw : text.split("\n", -1)) {
            String line = raw.replace("\r", "").replace("\uFEFF", "").trim();
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("[") || eq < 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String value = parseValue(line.substring(eq + 1).trim());
            if (key.equals("waystones")) {
                if ("true".equals(value) || "false".equals(value)) {
                    waystones = Boolean.parseBoolean(value);
                } else {
                    LOGGER.warn("[totw_modded] waystones in {} is not true or false; using the default (true).", FILE_NAME);
                }
            } else if (key.equals("replacementBlock")) {
                if (value != null && value.startsWith("\u0000")) {
                    replacementId = value.substring(1);
                } else {
                    LOGGER.warn("[totw_modded] replacementBlock in {} is not a quoted string; using the default ({}).", FILE_NAME, DEFAULT_REPLACEMENT);
                }
            }
        }
    }

    /**
     * Returns a bare value (true/false/number) as written, a quoted string prefixed with \0,
     * or null when the value cannot be read. A trailing # comment outside quotes is ignored.
     */
    private static String parseValue(String v) {
        if (v.startsWith("\"") || v.startsWith("'")) {
            char q = v.charAt(0);
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i < v.length(); i++) {
                char c = v.charAt(i);
                if (c == '\\' && q == '"' && i + 1 < v.length()) {
                    sb.append(v.charAt(++i));
                } else if (c == q) {
                    String rest = v.substring(i + 1).trim();
                    return rest.isEmpty() || rest.startsWith("#") ? "\u0000" + sb : null;
                } else {
                    sb.append(c);
                }
            }
            return null;
        }
        int hash = v.indexOf('#');
        return (hash >= 0 ? v.substring(0, hash) : v).trim();
    }

    /** True when towers should keep their waystone. Defaults to true. */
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
        if (key != null && Registries.BLOCK.containsId(key)) {
            BlockState state = Registries.BLOCK.getOrEmpty(key).map(b -> b.getDefaultState()).orElse(null);
            if (state != null) {
                return state;
            }
        }
        LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.getDefaultState();
    }
}
