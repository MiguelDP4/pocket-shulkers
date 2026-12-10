package com.dubois.pocketshulkers.mixin;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
	@Shadow
	@Final
	private NonNullList<ItemStack> items;

	@Shadow
	@Final
	public Player player;

	@Shadow
	public abstract void setChanged();

	@Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
	private void pocketshulkers$handleVacuumShulkerPickup(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		// Only intercept automatic inventory insertion (slot == -1) for items that can fit inside a shulker
		if (slot != -1 || !ShulkerHelper.canFitInsideShulker(stack)) {
			return;
		}

		PocketShulkersConfig cfg = PocketShulkersConfig.get();
		if (!cfg.enableVacuumUpgrade && !cfg.enableFilteredVacuumUpgrade) {
			return;
		}

		boolean anyInserted = false;
		boolean filteredAbsorbed = false;
		boolean vacuumAbsorbed = false;
		boolean hasVacuumShulker = false;
		int invSize = this.items.size();

		// 1. Filtered Vacuum Shulker Boxes:
		// If a Filtered Vacuum Shulker already contains this item type, items always go straight into it first.
		for (int i = 0; i < invSize && !stack.isEmpty(); i++) {
			ItemStack candidate = this.items.get(i);
			ShulkerUpgrade upgrade = ShulkerHelper.getUpgrade(candidate);
			if (upgrade == ShulkerUpgrade.FILTERED_VACUUM && cfg.enableFilteredVacuumUpgrade) {
				if (ShulkerHelper.containsMatchingItem(candidate, stack)) {
					if (ShulkerHelper.insertIntoShulker(candidate, stack, false)) {
						anyInserted = true;
						filteredAbsorbed = true;
						ShulkerHelper.syncPlayerSlot(this.player, i, candidate);
					}
				}
			} else if (upgrade == ShulkerUpgrade.VACUUM && cfg.enableVacuumUpgrade) {
				hasVacuumShulker = true;
			}
		}

		if (stack.isEmpty()) {
			this.setChanged();
			pocketshulkers$playAbsorbSound(filteredAbsorbed, vacuumAbsorbed);
			cir.setReturnValue(true);
			return;
		}

		// If the player has no Vacuum Shulker Boxes, let vanilla Inventory.add handle the remainder
		if (!hasVacuumShulker) {
			if (anyInserted) {
				this.setChanged();
				pocketshulkers$playAbsorbSound(filteredAbsorbed, vacuumAbsorbed);
			}
			return;
		}

		// 2. Vacuum Shulker Boxes — exact inventory slot order (0..35):
		// Pass A: Merge into existing partial stacks in slot order (both normal slots and Vacuum Shulkers)
		int maxStack = stack.getMaxStackSize();
		for (int i = 0; i < invSize && !stack.isEmpty(); i++) {
			ItemStack slotStack = this.items.get(i);
			if (slotStack.isEmpty()) {
				continue;
			}
			ShulkerUpgrade upgrade = ShulkerHelper.getUpgrade(slotStack);
			if (upgrade == ShulkerUpgrade.VACUUM) {
				if (ShulkerHelper.insertIntoShulker(slotStack, stack, true)) {
					anyInserted = true;
					vacuumAbsorbed = true;
					ShulkerHelper.syncPlayerSlot(this.player, i, slotStack);
				}
			} else if (ItemStack.isSameItemSameComponents(slotStack, stack) && slotStack.getCount() < maxStack) {
				int toMove = Math.min(stack.getCount(), maxStack - slotStack.getCount());
				if (toMove > 0) {
					slotStack.grow(toMove);
					stack.shrink(toMove);
					anyInserted = true;
				}
			}
		}

		// Pass B: Fill empty slots OR Vacuum Shulker Boxes in strict slot order (0 -> 35).
		// Empty slots before a Vacuum Shulker fill first; once the Vacuum Shulker's slot is reached, it absorbs items.
		for (int i = 0; i < invSize && !stack.isEmpty(); i++) {
			ItemStack slotStack = this.items.get(i);
			if (slotStack.isEmpty()) {
				int toMove = Math.min(stack.getCount(), maxStack);
				this.items.set(i, stack.split(toMove));
				anyInserted = true;
			} else if (ShulkerHelper.getUpgrade(slotStack) == ShulkerUpgrade.VACUUM) {
				if (ShulkerHelper.insertIntoShulker(slotStack, stack, false)) {
					anyInserted = true;
					vacuumAbsorbed = true;
					ShulkerHelper.syncPlayerSlot(this.player, i, slotStack);
				}
			}
		}

		if (anyInserted) {
			this.setChanged();
			pocketshulkers$playAbsorbSound(filteredAbsorbed, vacuumAbsorbed);
		}
		cir.setReturnValue(anyInserted || stack.isEmpty());
	}

	private void pocketshulkers$playAbsorbSound(boolean filteredAbsorbed, boolean vacuumAbsorbed) {
		if (this.player == null || this.player.level().isClientSide()) {
			return;
		}
		if (filteredAbsorbed) {
			// +25% higher pitch than Vacuum (1.45 * 1.25 = 1.8125, cleanly within Minecraft's [0.5, 2.0] clamp)
			this.player.level().playSound(
					null,
					this.player.getX(),
					this.player.getY(),
					this.player.getZ(),
					SoundEvents.ITEM_PICKUP,
					SoundSource.PLAYERS,
					0.38f,
					1.8125f
			);
		} else if (vacuumAbsorbed) {
			// +25% higher pitch than standard item pickup
			this.player.level().playSound(
					null,
					this.player.getX(),
					this.player.getY(),
					this.player.getZ(),
					SoundEvents.ITEM_PICKUP,
					SoundSource.PLAYERS,
					0.38f,
					1.45f
			);
		}
	}
}
