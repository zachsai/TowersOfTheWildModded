package net.celsiusqc.totw_modded.client;

import net.celsiusqc.totw_modded.TowersOfTheWildModded;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Client-only entry point: a dedicated server never loads this class.
@Mod(value = TowersOfTheWildModded.MODID, dist = Dist.CLIENT)
public final class TowersOfTheWildModdedClient {
    public TowersOfTheWildModdedClient(ModContainer modContainer) {
        // Enables the Config button in the Mods menu, using NeoForge's built-in screen.
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
