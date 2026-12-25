package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.MissingWaystones;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TowersOfTheWildModded implements ModInitializer {
	public static final String MODID = "totw_modded";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
    public static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");

	@Override
	public void onInitialize() {
		// The towers themselves are datapack-driven; the code only adds the waystone config and its processor.
		TotwConfig.load();
		WaystoneConfigProcessor.register();
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			// Resolve replacementBlock again on each server start, so a bad id is reported once per start.
			TotwConfig.clearCache();
			TotwConfig.waystoneChoice();
			MissingWaystones.load(server.getResourceManager());
		});
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) ->
				MissingWaystones.load(server.getResourceManager()));

		LOGGER.info("Hello Fabric world!");
	}
}
