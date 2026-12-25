package net.celsiusqc.totw_modded.worldgen;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds tower waystones when the Waystones mod is not installed.
 * The game then loads its blocks as air and forgets their half and facing; only their position and
 * block entity data survive. This reads both properties back from the tower structure files.
 *
 * NBT values are read through get() and toString() because the typed getters changed in 1.21.5
 * and this jar also runs there.
 */
public final class MissingWaystones {
    private static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");
    private static final String BLOCK_ENTITY_ID = "waystones:waystone";

    /** One half of a waystone as written in the structure file. */
    public record Half(boolean upper, Direction facing) {
    }

    /** Position inside the structure plus the waystone's UUID (null when it has none). */
    private record Key(BlockPos pos, NbtElement uuid) {
    }

    private static volatile Map<Key, Half> halves = Map.of();

    private MissingWaystones() {
    }

    /** Reads the tower structures. Only needed with Wraith Waystones and without Waystones. */
    public static void load(ResourceManager resources) {
        if (FabricLoader.getInstance().isModLoaded("waystones") || !TotwConfig.hasFwaystones()) {
            halves = Map.of();
            return;
        }
        Map<Key, Half> found = new HashMap<>();
        Map<Identifier, Resource> files = resources.findResources("structure",
                id -> id.getNamespace().equals("totw_modded") && id.getPath().endsWith(".nbt"));
        files.forEach((id, resource) -> {
            try (InputStream in = resource.getInputStream()) {
                read(NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes()), found);
            } catch (Exception e) {
                LOGGER.warn("[totw_modded] Could not read {} ({}); it may generate without a waystone.", id, e.toString());
            }
        });
        halves = Map.copyOf(found);
    }

    /** The waystone half that belongs at this spot of the structure, or null when there is none. */
    public static Half find(StructureTemplate.StructureBlockInfo original) {
        if (halves.isEmpty() || !original.state().isAir() || !isWaystone(original.nbt())) {
            return null;
        }
        return halves.get(new Key(original.pos(), original.nbt().get("UUID")));
    }

    private static void read(NbtCompound structure, Map<Key, Half> found) {
        if (!(structure.get("palette") instanceof List<?> palette) || !(structure.get("blocks") instanceof List<?> blocks)) {
            return;
        }
        for (Object entry : blocks) {
            NbtCompound block = (NbtCompound) entry;
            if (!(block.get("nbt") instanceof NbtCompound nbt) || !isWaystone(nbt)) {
                continue;
            }
            NbtCompound state = (NbtCompound) palette.get(Integer.parseInt(text(block.get("state"))));
            if (!text(state.get("Name")).startsWith("waystones:") || !(state.get("Properties") instanceof NbtCompound properties)) {
                continue;
            }
            List<?> pos = (List<?>) block.get("pos");
            BlockPos at = new BlockPos(coordinate(pos, 0), coordinate(pos, 1), coordinate(pos, 2));
            found.put(new Key(at, nbt.get("UUID")),
                    new Half(text(properties.get("half")).equals("upper"), Direction.byName(text(properties.get("facing")))));
        }
    }

    private static boolean isWaystone(NbtCompound nbt) {
        return nbt != null && text(nbt.get("id")).equals(BLOCK_ENTITY_ID);
    }

    private static int coordinate(List<?> pos, int axis) {
        return Integer.parseInt(pos.get(axis).toString());
    }

    /** The value as plain text, without the quotes strings are printed with. */
    private static String text(NbtElement value) {
        String text = String.valueOf(value);
        boolean quoted = text.length() >= 2 && (text.charAt(0) == '"' || text.charAt(0) == '\'');
        return quoted ? text.substring(1, text.length() - 1) : text;
    }
}
