package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.GroundedJigsawStructure;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file.
// Tower generation is datapack-driven; the code only adds the waystone config
// (config/totw_modded-common.toml) and the processor that applies it.
@Mod(TowersOfTheWildModded.MODID)
public final class TowersOfTheWildModded {
    public static final String MODID = "totw_modded";

    public TowersOfTheWildModded(IEventBus modBus, ModContainer modContainer) {
        WaystoneConfigProcessor.PROCESSORS.register(modBus);
        GroundedJigsawStructure.STRUCTURE_TYPES.register(modBus);
        // NeoForge 26.3 renamed the COMMON config type to LOCAL (same behaviour: loaded from the
        // config folder at startup, not synced). Keep the file name totw_modded-common.toml.
        modContainer.registerConfig(ModConfig.Type.LOCAL, TotwConfig.SPEC, MODID + "-common.toml");
        modBus.addListener(this::onConfigReloading);
        NeoForge.EVENT_BUS.addListener(this::onServerAboutToStart);
    }

    private void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == TotwConfig.SPEC) {
            TotwConfig.clearCache();
        }
    }

    // Re-check replacementBlock once per server start so a bad id is reported once, at startup.
    private void onServerAboutToStart(ServerAboutToStartEvent event) {
        TotwConfig.clearCache();
        TotwConfig.replacementState();
    }
}
