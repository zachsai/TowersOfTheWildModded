package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.client.TotwConfigScreen;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.GroundedJigsawStructure;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

// The value here should match an entry in the META-INF/mods.toml file.
// Tower generation is datapack-driven; the code only adds the waystone config
// (config/totw_modded-common.toml) and the structure processor that applies it.
@Mod(TowersOfTheWildModded.MODID)
public final class TowersOfTheWildModded {
    public static final String MODID = "totw_modded";

    public TowersOfTheWildModded(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();
        WaystoneConfigProcessor.PROCESSORS.register(modBusGroup);
        GroundedJigsawStructure.STRUCTURE_TYPES.register(modBusGroup);
        context.registerConfig(ModConfig.Type.COMMON, TotwConfig.SPEC);
        // Only reached on a client, so a dedicated server never loads the screen class.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TotwConfigScreen.register(context);
        }
        ModConfigEvent.Reloading.getBus(modBusGroup).addListener(TowersOfTheWildModded::onConfigReloading);
        ServerAboutToStartEvent.BUS.addListener(TowersOfTheWildModded::onServerAboutToStart);
    }

    private static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == TotwConfig.SPEC) {
            TotwConfig.clearCache();
        }
    }

    // Re-check replacementBlock once per server start so a bad id is reported once, at startup.
    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        TotwConfig.clearCache();
        TotwConfig.replacementState();
    }
}
