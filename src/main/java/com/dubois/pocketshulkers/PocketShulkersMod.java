package com.dubois.pocketshulkers;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import com.dubois.pocketshulkers.menu.PocketShulkerMenu;
import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.registry.PocketShulkersItems;
import com.dubois.pocketshulkers.registry.PocketShulkersLoot;
import com.dubois.pocketshulkers.registry.PocketShulkersRecipes;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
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

		// Right-clicking a Shulker Box in your hand/hotbar while not targeting a block opens it directly
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (!PocketShulkersConfig.get().allowRightClickOpen) {
				return InteractionResult.PASS;
			}
			ItemStack held = player.getItemInHand(hand);
			if (!ShulkerHelper.isShulkerBox(held)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
				int handSlot = (hand == InteractionHand.MAIN_HAND)
						? player.getInventory().getSelectedSlot()
						: Inventory.SLOT_OFFHAND;
				PocketShulkerMenu.openForSlot(serverPlayer, handSlot);
			}
			return InteractionResult.SUCCESS;
		});

		// Reload config when server runs /reload so End City loot chances & toggles update live
		ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resourceManager) ->
				PocketShulkersConfig.load()
		);

		LOGGER.info("Pocket Shulkers initialized!");
	}
}
