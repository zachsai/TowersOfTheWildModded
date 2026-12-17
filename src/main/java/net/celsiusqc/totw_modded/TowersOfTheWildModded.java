package net.celsiusqc.totw_modded;

import com.sun.jna.WString;
import net.celsiusqc.totw_modded.config.TotwConfig;
import net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TowersOfTheWildModded implements ModInitializer {
	public static final String MOD_ID = "totw_modded";
    public static final Logger LOGGER = LoggerFactory.getLogger("MOD_ID");

	@Override
	public void onInitialize() {
		TotwConfig.load();
		WaystoneConfigProcessor.register();
		// Resolve replacementBlock again on each server start, so a bad id warns once per start.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> TotwConfig.clearCache());

		LOGGER.info("Hello Fabric world!");
	}
}