package net.celsiusqc.totw_modded.config;

import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Common config, saved as config/totw_modded-common.toml (same file as Forge/NeoForge, plus preferredWaystoneMod).
 * Fabric has no config system, so this reads the few lines it needs by hand. Read once at startup.
 */
public final class TotwConfig {
    public static final String FILE_NAME = "totw_modded-common.toml";
    private static final String DEFAULT_REPLACEMENT = "minecraft:air";
    private static final String WAYSTONES = "waystones";
    private static final String FWAYSTONES = "fwaystones";
    private static final String NONE = "none";
    private static final Identifier FWAYSTONES_BLOCK = Identifier.fromNamespaceAndPath(FWAYSTONES, "waystone");

    /** What happens to a tower waystone. */
    public enum WaystoneChoice {
        /** Leave the block from the structure file alone. */
        KEEP,
        /** Place Wraith Waystones' waystone. */
        FWAYSTONES,
        /** Place replacementBlock. */
        REPLACE
    }

    static final String DEFAULT_TEXT = String.join("\n",
            "#Should towers keep their waystone at the top?",
            "#true  = towers keep their waystone (default, same as before).",
            "#false = the waystone is not placed. It is replaced by replacementBlock.",
            "#Only affects towers generated after the change. Restart the game or server after editing.",
            "waystones = true",
            "#Block placed instead of the waystone when waystones = false.",
            "#Use a block id such as \"minecraft:air\", \"minecraft:lodestone\" or a block from another mod",
            "#(for example a bonfire or an obelisk).",
            "#The waystone is two blocks tall:",
            "#  - a normal one-block block goes in the lower spot and the upper spot becomes air;",
            "#  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,",
            "#    facing the same way as the waystone did when it can.",
            "#Waystone data is never copied to the new block.",
            "#If the id is unknown or not a block, minecraft:air is used and one warning is logged.",
            "replacementBlock = \"minecraft:air\"",
            "#Which waystone mod towers use when both Waystones and Wraith Waystones (fwaystones) are installed.",
            "#\"waystones\"  = BlayTheNinth's Waystones (default, same as before).",
            "#\"fwaystones\" = Wraith Waystones by LordDeatHunter.",
            "#\"none\"       = no waystone; replacementBlock is used instead.",
            "#If only one of the two mods is installed, that one is used, unless this is \"none\".",
            "#If neither is installed, towers stay as they are today.",
            "#Only affects towers generated after the change. Restart the game or server after editing.",
            "preferredWaystoneMod = \"waystones\"",
            "");

    private static volatile boolean waystones = true;
    private static volatile String replacementId = DEFAULT_REPLACEMENT;
    private static volatile String preferredMod = WAYSTONES;
    private static volatile BlockState cachedReplacement;
    private static volatile WaystoneChoice cachedChoice;

    private TotwConfig() {
    }

    /** Reads the file, or creates it with the defaults when it is missing. Never throws. */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        List<String> lines;
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_TEXT, StandardCharsets.UTF_8);
                return;
            }
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            TowersOfTheWildModded.LOGGER.warn("[totw_modded] Could not read or create config/{} ({}); using the default settings.", FILE_NAME, e.toString());
            return;
        }
        for (String raw : lines) {
            String line = raw.strip();
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("[") || eq < 0) {
                continue;
            }
            String key = unquote(line.substring(0, eq).strip());
            String value = stripComment(line.substring(eq + 1)).strip();
            if ("waystones".equals(key)) {
                if (value.equals("true") || value.equals("false")) {
                    waystones = Boolean.parseBoolean(value);
                } else {
                    warnBadValue(key, value);
                }
            } else if ("replacementBlock".equals(key)) {
                String id = isQuoted(value) ? unquote(value) : null;
                if (id != null) {
                    replacementId = id;
                } else {
                    warnBadValue(key, value);
                }
            } else if ("preferredWaystoneMod".equals(key)) {
                String mod = isQuoted(value) ? unquote(value).strip() : null;
                if (WAYSTONES.equals(mod) || FWAYSTONES.equals(mod) || NONE.equals(mod)) {
                    preferredMod = mod;
                } else {
                    warnBadValue(key, value);
                }
            }
        }
    }

    /** What to do with tower waystones. Decided and logged once, after every mod has registered its blocks. */
    public static WaystoneChoice waystoneChoice() {
        WaystoneChoice choice = cachedChoice;
        if (choice != null) {
            return choice;
        }
        synchronized (TotwConfig.class) {
            if (cachedChoice == null) {
                cachedChoice = choose();
            }
            return cachedChoice;
        }
    }

    private static WaystoneChoice choose() {
        boolean hasWaystones = FabricLoader.getInstance().isModLoaded(WAYSTONES);
        boolean hasFwaystones = hasFwaystones();
        WaystoneChoice choice;
        String reason;
        if (!waystones) {
            choice = WaystoneChoice.REPLACE;
            reason = "none (waystones = false)";
        } else if (NONE.equals(preferredMod)) {
            choice = WaystoneChoice.REPLACE;
            reason = "none (preferredWaystoneMod = \"none\")";
        } else if (hasWaystones && hasFwaystones) {
            choice = FWAYSTONES.equals(preferredMod) ? WaystoneChoice.FWAYSTONES : WaystoneChoice.KEEP;
            reason = preferredMod + " (both waystone mods are installed, preferredWaystoneMod = \"" + preferredMod + "\")";
        } else if (hasFwaystones) {
            choice = WaystoneChoice.FWAYSTONES;
            reason = "fwaystones (the only waystone mod installed)";
        } else {
            choice = WaystoneChoice.KEEP;
            reason = hasWaystones ? "waystones (the only waystone mod installed)" : "none (no waystone mod is installed)";
        }
        TowersOfTheWildModded.LOGGER.info("[totw_modded] Waystone mod used for towers: {}.", reason);
        return choice;
    }

    /** True when Wraith Waystones is installed and its waystone block really exists. */
    public static boolean hasFwaystones() {
        return FabricLoader.getInstance().isModLoaded(FWAYSTONES) && BuiltInRegistries.BLOCK.containsKey(FWAYSTONES_BLOCK);
    }

    /** Wraith Waystones' waystone. Only call when waystoneChoice() is FWAYSTONES. */
    public static BlockState fwaystonesState() {
        return BuiltInRegistries.BLOCK.getValue(FWAYSTONES_BLOCK).defaultBlockState();
    }

    /** The block that replaces the waystone. Never null; falls back to air. Resolved on first use. */
    public static BlockState replacementState() {
        BlockState state = cachedReplacement;
        if (state == null) {
            synchronized (TotwConfig.class) {
                if (cachedReplacement == null) {
                    cachedReplacement = resolve(replacementId);
                }
                state = cachedReplacement;
            }
        }
        return state;
    }

    /** Forget the resolved block so the next use resolves it again (and may warn again). */
    public static void clearCache() {
        synchronized (TotwConfig.class) {
            cachedReplacement = null;
        }
    }

    private static BlockState resolve(String id) {
        Identifier key = Identifier.tryParse(id.strip());
        if (key != null && BuiltInRegistries.BLOCK.containsKey(key)) {
            return BuiltInRegistries.BLOCK.getValue(key).defaultBlockState();
        }
        TowersOfTheWildModded.LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.defaultBlockState();
    }

    private static void warnBadValue(String key, String value) {
        TowersOfTheWildModded.LOGGER.warn("[totw_modded] {} = {} in {} is not a valid value; using the default instead.", key, value, FILE_NAME);
    }

    /** Cuts a trailing # comment that is outside quotes. */
    private static String stripComment(String s) {
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote == 0 && (c == '"' || c == '\'')) {
                quote = c;
            } else if (quote != 0 && c == quote) {
                quote = 0;
            } else if (quote == 0 && c == '#') {
                return s.substring(0, i);
            }
        }
        return s;
    }

    private static boolean isQuoted(String s) {
        return s.length() >= 2 && (s.charAt(0) == '"' || s.charAt(0) == '\'') && s.charAt(s.length() - 1) == s.charAt(0);
    }

    /** "text" or 'text' -> text; a bare key stays as it is; anything else -> null. */
    private static String unquote(String s) {
        if (isQuoted(s)) {
            return s.substring(1, s.length() - 1);
        }
        return s.isEmpty() || s.indexOf('"') >= 0 || s.indexOf('\'') >= 0 || s.indexOf(' ') >= 0 ? null : s;
    }
}
