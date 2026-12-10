package com.dubois.pocketshulkers.mixin;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	@Unique
	private static final ThreadLocal<ItemStack> PLACED_TEMPLATE = new ThreadLocal<>();

	@Inject(method = "place", at = @At("HEAD"))
	private void pocketshulkers$capturePlacedBlock(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
		Player player = context.getPlayer();
		if (player != null && !player.level().isClientSide() && !player.hasInfiniteMaterials()) {
			ItemStack inHand = context.getItemInHand();
			if (!inHand.isEmpty() && !ShulkerHelper.isShulkerBox(inHand)) {
				PLACED_TEMPLATE.set(inHand.copyWithCount(1));
				return;
			}
		}
		PLACED_TEMPLATE.remove();
	}

	@Inject(method = "place", at = @At("RETURN"))
	private void pocketshulkers$refillFromDispenserShulker(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack template = PLACED_TEMPLATE.get();
		PLACED_TEMPLATE.remove();

		if (!PocketShulkersConfig.get().enableDispenserUpgrade
				|| template == null
				|| template.isEmpty()
				|| !cir.getReturnValue().consumesAction()) {
			return;
		}

		Player player = context.getPlayer();
		if (player == null || player.level().isClientSide() || player.hasInfiniteMaterials()) {
			return;
		}

		InteractionHand hand = context.getHand();
		if (!player.getItemInHand(hand).isEmpty()) {
			return;
		}

		Inventory inv = player.getInventory();
		int size = inv.getContainerSize();
		for (int i = 0; i < size; i++) {
			ItemStack candidate = inv.getItem(i);
			if (ShulkerHelper.getUpgrade(candidate) != ShulkerUpgrade.DISPENSER) {
				continue;
			}
			ItemStack refilled = ShulkerHelper.extractOneStackFromShulker(candidate, template);
			if (!refilled.isEmpty()) {
				player.setItemInHand(hand, refilled);
				inv.setChanged();
				int handSlot = (hand == InteractionHand.MAIN_HAND) ? inv.getSelectedSlot() : Inventory.SLOT_OFFHAND;
				ShulkerHelper.syncPlayerSlot(player, i, candidate);
				ShulkerHelper.syncPlayerSlot(player, handSlot, refilled);
				if (player instanceof ServerPlayer serverPlayer) {
					serverPlayer.inventoryMenu.broadcastChanges();
				}
				player.level().playSound(
						null,
						player.blockPosition(),
						SoundEvents.DISPENSER_DISPENSE,
						SoundSource.PLAYERS,
						0.35f,
						1.4f
				);
				return;
			}
		}
	}
}
