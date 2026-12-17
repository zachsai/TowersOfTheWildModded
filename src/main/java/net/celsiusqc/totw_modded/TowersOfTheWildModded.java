package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(TowersOfTheWildModded.MODID)
public class TowersOfTheWildModded
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "totw_modded";

    public TowersOfTheWildModded() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        WaystoneConfigProcessor.PROCESSORS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TotwConfig.SPEC);
        modBus.addListener(this::onConfigReloading);
        MinecraftForge.EVENT_BUS.addListener(this::onServerAboutToStart);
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
