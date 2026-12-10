package com.dubois.pocketshulkers.menu;

import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PocketShulkerContainer implements Container {
	private final Player player;
	private final int lockedInventorySlot;
	private final NonNullList<ItemStack> items;

	public PocketShulkerContainer(Player player, int lockedInventorySlot) {
		this.player = player;
		this.lockedInventorySlot = lockedInventorySlot;
		ItemStack shulker = getShulkerStack();
		this.items = ShulkerHelper.isShulkerBox(shulker)
				? ShulkerHelper.loadContents(shulker)
				: NonNullList.withSize(ShulkerHelper.SHULKER_SLOTS, ItemStack.EMPTY);
	}

	public int getLockedInventorySlot() {
		return this.lockedInventorySlot;
	}

	public ItemStack getShulkerStack() {
		if (this.lockedInventorySlot < 0 || this.lockedInventorySlot >= this.player.getInventory().getContainerSize()) {
			return ItemStack.EMPTY;
		}
		return this.player.getInventory().getItem(this.lockedInventorySlot);
	}

	private void persistToShulker() {
		ItemStack shulker = getShulkerStack();
		if (ShulkerHelper.isShulkerBox(shulker)) {
			ShulkerHelper.saveContents(shulker, this.items);
			ShulkerHelper.syncPlayerSlot(this.player, this.lockedInventorySlot, shulker);
		}
	}

	@Override
	public int getContainerSize() {
		return ShulkerHelper.SHULKER_SLOTS;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : this.items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
		if (!result.isEmpty()) {
			this.setChanged();
		}
		return result;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack result = ContainerHelper.takeItem(this.items, slot);
		this.persistToShulker();
		return result;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.items.set(slot, stack);
		stack.limitSize(this.getMaxStackSize(stack));
		this.setChanged();
	}

	@Override
	public void setChanged() {
		this.persistToShulker();
		this.player.getInventory().setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return player == this.player && ShulkerHelper.isShulkerBox(getShulkerStack());
	}

	@Override
	public void startOpen(ContainerUser user) {
		if (!this.player.level().isClientSide()) {
			this.player.level().playSound(
					null,
					this.player.blockPosition(),
					SoundEvents.SHULKER_BOX_OPEN,
					SoundSource.BLOCKS,
					0.5f,
					this.player.level().getRandom().nextFloat() * 0.1f + 0.9f
			);
		}
	}

	@Override
	public void stopOpen(ContainerUser user) {
		this.persistToShulker();
		if (!this.player.level().isClientSide()) {
			this.player.level().playSound(
					null,
					this.player.blockPosition(),
					SoundEvents.SHULKER_BOX_CLOSE,
					SoundSource.BLOCKS,
					0.5f,
					this.player.level().getRandom().nextFloat() * 0.1f + 0.9f
			);
		}
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return ShulkerHelper.canFitInsideShulker(stack);
	}

	@Override
	public void clearContent() {
		this.items.clear();
		this.setChanged();
	}
}
