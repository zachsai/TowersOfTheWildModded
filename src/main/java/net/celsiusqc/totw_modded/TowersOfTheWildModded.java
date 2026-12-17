package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file.
// The towers themselves are datapack-driven (worldgen structures); the code here only
// registers the waystone config and its structure processor.
@Mod(TowersOfTheWildModded.MODID)
public final class TowersOfTheWildModded {
    public static final String MODID = "totw_modded";

    public TowersOfTheWildModded(IEventBus modBus, ModContainer modContainer) {
        WaystoneConfigProcessor.PROCESSORS.register(modBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, TotwConfig.SPEC);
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
