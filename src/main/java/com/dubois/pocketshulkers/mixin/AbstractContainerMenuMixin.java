package com.dubois.pocketshulkers.mixin;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import com.dubois.pocketshulkers.menu.PocketShulkerMenu;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
	@Shadow
	@Final
	public NonNullList<Slot> slots;

	@Shadow
	public abstract ItemStack getCarried();

	@Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
	private void pocketshulkers$openShulkerOnRightClick(int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		// Right-click (button == 1) with empty cursor on a Shulker Box in the player's inventory
		if (!PocketShulkersConfig.get().allowRightClickOpen
				|| input != ContainerInput.PICKUP
				|| button != 1
				|| !this.getCarried().isEmpty()) {
			return;
		}
		if (slotId < 0 || slotId >= this.slots.size()) {
			return;
		}

		Slot slot = this.slots.get(slotId);
		if (slot.container != player.getInventory()) {
			return;
		}

		ItemStack stack = slot.getItem();
		if (!ShulkerHelper.isShulkerBox(stack)) {
			return;
		}

		int invSlot = slot.getContainerSlot();
		// If this exact Shulker Box is already open, do nothing
		if ((Object) this instanceof PocketShulkerMenu openMenu && openMenu.getLockedInventorySlot() == invSlot) {
			ci.cancel();
			return;
		}

		if (player instanceof ServerPlayer serverPlayer) {
			PocketShulkerMenu.openForSlot(serverPlayer, invSlot);
		}
		ci.cancel();
	}
}
