package net.celsiusqc.totw_modded;

import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.GroundedJigsawStructure;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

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
		// Waystone config: config/totw_modded-common.toml, same file and keys as the Forge/NeoForge builds.
		// Read once here; restart after editing.
		TotwConfig.load(FabricLoader.getInstance().getConfigDir().resolve(TotwConfig.FILE_NAME));
		WaystoneConfigProcessor.register();
		GroundedJigsawStructure.register();
		// The replacement block is resolved again on first use after each server start,
		// so a bad id is reported once per start, never once per tower.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> TotwConfig.clearCache());

		LOGGER.info("Hello Fabric world!");
	}
}
