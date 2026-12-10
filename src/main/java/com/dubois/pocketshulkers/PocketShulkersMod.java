package com.dubois.pocketshulkers;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.registry.PocketShulkersItems;
import com.dubois.pocketshulkers.registry.PocketShulkersLoot;
import com.dubois.pocketshulkers.registry.PocketShulkersRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PocketShulkersMod implements ModInitializer {
	public static final String MOD_ID = "pocket-shulkers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PocketShulkersConfig.load();
		PocketShulkersComponents.register();
		PocketShulkersItems.register();
		PocketShulkersRecipes.register();
		PocketShulkersLoot.register();

		// Reload config when server runs /reload so End City loot chances & toggles update live
		ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resourceManager) ->
				PocketShulkersConfig.load()
		);

		LOGGER.info("Pocket Shulkers initialized!");
	}
}
