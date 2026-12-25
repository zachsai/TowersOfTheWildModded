package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.MissingWaystones;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Very important comment
public class TowersOfTheWildModded implements ModInitializer {
	public static final String MOD_ID = "totw_modded";
	public static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");

		TotwConfig.load();
		WaystoneConfigProcessor.register();
		// Re-check replacementBlock once per server start so a bad id is reported once, at startup.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			TotwConfig.clearCache();
			TotwConfig.replacementState();
			TotwConfig.waystoneChoice();
			MissingWaystones.load(server.getResourceManager());
		});
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) ->
				MissingWaystones.load(server.getResourceManager()));
	}
}