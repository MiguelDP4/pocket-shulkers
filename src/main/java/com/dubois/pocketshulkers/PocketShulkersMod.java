package com.dubois.pocketshulkers;

import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.registry.PocketShulkersItems;
import com.dubois.pocketshulkers.registry.PocketShulkersLoot;
import com.dubois.pocketshulkers.registry.PocketShulkersRecipes;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PocketShulkersMod implements ModInitializer {
	public static final String MOD_ID = "pocket-shulkers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PocketShulkersComponents.register();
		PocketShulkersItems.register();
		PocketShulkersRecipes.register();
		PocketShulkersLoot.register();
		LOGGER.info("Pocket Shulkers initialized!");
	}
}
