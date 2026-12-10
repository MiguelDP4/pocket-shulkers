package com.dubois.pocketshulkers.client;

import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class PocketShulkersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
			if (!ShulkerHelper.isShulkerBox(stack)) {
				return;
			}
			ShulkerUpgrade upgrade = ShulkerHelper.getUpgrade(stack);
			if (upgrade != null) {
				lines.add(upgrade.displayName());
				lines.add(upgrade.description());
			}
			lines.add(Component.translatable("tooltip.pocket-shulkers.right_click_open")
					.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		});
	}
}
