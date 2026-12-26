package net.celsiusqc;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.MissingWaystones;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TowersOfTheWildModded implements ModInitializer {
	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
    public static final Logger LOGGER = LoggerFactory.getLogger("totw_modded");

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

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