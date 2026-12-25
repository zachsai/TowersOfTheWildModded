package net.celsiusqc.totw_modded.config;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Common config, read once at start-up from config/totw_modded-common.toml.
 * Same file as the Forge/NeoForge builds, plus preferredWaystoneMod; read by a tiny built-in reader.
 */
public final class TotwConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");
    private static final String FILE_NAME = "totw_modded-common.toml";
    private static final String DEFAULT_REPLACEMENT = "minecraft:air";
    private static final String WAYSTONES = "waystones";
    private static final String FWAYSTONES = "fwaystones";
    private static final String NONE = "none";
    private static final Identifier FWAYSTONES_BLOCK = new Identifier(FWAYSTONES, "waystone");

    /** What happens to a tower waystone. */
    public enum WaystoneChoice {
        /** Leave the block from the structure file alone. */
        KEEP,
        /** Place Wraith Waystones' waystone. */
        FWAYSTONES,
        /** Place replacementBlock. */
        REPLACE
    }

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
            #Which waystone mod towers use when both Waystones and Wraith Waystones (fwaystones) are installed.
            #"waystones"  = BlayTheNinth's Waystones (default, same as before).
            #"fwaystones" = Wraith Waystones by LordDeatHunter.
            #"none"       = no waystone; replacementBlock is used instead.
            #If only one of the two mods is installed, that one is used, unless this is "none".
            #If neither is installed, towers stay as they are today.
            #Only affects towers generated after the change. Restart the game or server after editing.
            preferredWaystoneMod = "waystones"

            """;

    private static volatile boolean waystones = true;
    private static volatile String replacementId = DEFAULT_REPLACEMENT;
    private static volatile String preferredMod = WAYSTONES;
    private static volatile BlockState cachedReplacement;
    private static volatile WaystoneChoice cachedChoice;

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
            } else if (key.equals("preferredWaystoneMod")) {
                String mod = unquote(value).map(String::trim).orElse(null);
                if (WAYSTONES.equals(mod) || FWAYSTONES.equals(mod) || NONE.equals(mod)) {
                    preferredMod = mod;
                } else {
                    warnBadValue(key, "\"" + WAYSTONES + "\"");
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
        LOGGER.info("[totw_modded] Waystone mod used for towers: {}.", reason);
        return choice;
    }

    /** True when Wraith Waystones is installed and its waystone block really exists. */
    public static boolean hasFwaystones() {
        return FabricLoader.getInstance().isModLoaded(FWAYSTONES) && Registries.BLOCK.containsId(FWAYSTONES_BLOCK);
    }

    /** Wraith Waystones' waystone. Only call when waystoneChoice() is FWAYSTONES. */
    public static BlockState fwaystonesState() {
        return Registries.BLOCK.get(FWAYSTONES_BLOCK).getDefaultState();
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
        Optional<Block> block = key == null ? Optional.empty() : Registries.BLOCK.getOrEmpty(key);
        if (block.isPresent()) {
            return block.get().getDefaultState();
        }
        LOGGER.warn("[totw_modded] replacementBlock \"{}\" in totw_modded-common.toml is not a known block id; using minecraft:air instead.", id);
        return Blocks.AIR.getDefaultState();
    }
}
