package com.dubois.pocketshulkers.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class PocketShulkerMenu extends ShulkerBoxMenu {
	private final int lockedInventorySlot;

	public PocketShulkerMenu(int containerId, Inventory playerInventory, PocketShulkerContainer container) {
		super(containerId, playerInventory, container);
		this.lockedInventorySlot = container.getLockedInventorySlot();
	}

	public int getLockedInventorySlot() {
		return this.lockedInventorySlot;
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		// Prevent moving, dropping, or swapping the currently open Shulker Box itself
		if (input == ContainerInput.SWAP && button == this.lockedInventorySlot) {
			return;
		}
		if (slotId >= 0 && slotId < this.slots.size()) {
			Slot slot = this.slots.get(slotId);
			if (slot.container == player.getInventory() && slot.getContainerSlot() == this.lockedInventorySlot) {
				return;
			}
		}
		super.clicked(slotId, button, input, player);
	}

	public static void openForSlot(ServerPlayer player, int inventorySlot) {
		ItemStack shulkerStack = player.getInventory().getItem(inventorySlot);
		Component title = shulkerStack.getHoverName();
		player.openMenu(new SimpleMenuProvider(
				(syncId, inv, p) -> new PocketShulkerMenu(syncId, inv, new PocketShulkerContainer(p, inventorySlot)),
				title
		));
	}
}
