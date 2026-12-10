package com.dubois.pocketshulkers.util;

import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public final class ShulkerHelper {
	public static final int SHULKER_SLOTS = 27;

	private ShulkerHelper() {
	}

	public static boolean isShulkerBox(ItemStack stack) {
		return !stack.isEmpty()
				&& stack.getItem() instanceof BlockItem blockItem
				&& blockItem.getBlock() instanceof ShulkerBoxBlock;
	}

	public static boolean canFitInsideShulker(ItemStack stack) {
		return !stack.isEmpty()
				&& !isShulkerBox(stack)
				&& stack.getItem().canFitInsideContainerItems();
	}

	public static ShulkerUpgrade getUpgrade(ItemStack shulkerStack) {
		if (!isShulkerBox(shulkerStack)) {
			return null;
		}
		return shulkerStack.get(PocketShulkersComponents.SHULKER_UPGRADE);
	}

	public static NonNullList<ItemStack> loadContents(ItemStack shulkerStack) {
		NonNullList<ItemStack> items = NonNullList.withSize(SHULKER_SLOTS, ItemStack.EMPTY);
		ItemContainerContents contents = shulkerStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		contents.copyInto(items);
		return items;
	}

	public static void saveContents(ItemStack shulkerStack, NonNullList<ItemStack> items) {
		shulkerStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
	}

	public static void syncPlayerSlot(Player player, int inventorySlot, ItemStack stack) {
		if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null) {
			serverPlayer.connection.send(new ClientboundSetPlayerInventoryPacket(inventorySlot, stack.copy()));
		}
	}

	public static boolean containsMatchingItem(ItemStack shulkerStack, ItemStack target) {
		if (!isShulkerBox(shulkerStack) || target.isEmpty()) {
			return false;
		}
		ItemContainerContents contents = shulkerStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		for (ItemStack existing : contents.itemCopies().toList()) {
			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, target)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Attempts to insert {@code incoming} into {@code shulkerStack}.
	 * If {@code onlyMergeExisting} is true, only merges into existing non-full matching stacks.
	 * Otherwise merges into matching stacks first, then fills empty slots in order.
	 *
	 * @return true if at least 1 item was moved into the shulker box
	 */
	public static boolean insertIntoShulker(ItemStack shulkerStack, ItemStack incoming, boolean onlyMergeExisting) {
		if (!isShulkerBox(shulkerStack) || !canFitInsideShulker(incoming)) {
			return false;
		}

		NonNullList<ItemStack> items = loadContents(shulkerStack);
		int maxStack = incoming.getMaxStackSize();
		boolean changed = false;

		// Pass 1: Merge into existing matching partial stacks
		for (int i = 0; i < SHULKER_SLOTS && !incoming.isEmpty(); i++) {
			ItemStack slotStack = items.get(i);
			if (!slotStack.isEmpty()
					&& ItemStack.isSameItemSameComponents(slotStack, incoming)
					&& slotStack.getCount() < maxStack) {
				int toMove = Math.min(incoming.getCount(), maxStack - slotStack.getCount());
				if (toMove > 0) {
					slotStack.grow(toMove);
					incoming.shrink(toMove);
					changed = true;
				}
			}
		}

		// Pass 2: Place into empty slots in order (unless onlyMergeExisting)
		if (!onlyMergeExisting && !incoming.isEmpty()) {
			for (int i = 0; i < SHULKER_SLOTS && !incoming.isEmpty(); i++) {
				if (items.get(i).isEmpty()) {
					int toMove = Math.min(incoming.getCount(), maxStack);
					items.set(i, incoming.split(toMove));
					changed = true;
				}
			}
		}

		if (changed) {
			saveContents(shulkerStack, items);
		}
		return changed;
	}

	/**
	 * Extracts up to one full stack of items matching {@code template} from {@code shulkerStack}.
	 * Used by the Dispenser Shulker Box upgrade.
	 */
	public static ItemStack extractOneStackFromShulker(ItemStack shulkerStack, ItemStack template) {
		if (!isShulkerBox(shulkerStack) || template.isEmpty()) {
			return ItemStack.EMPTY;
		}

		NonNullList<ItemStack> items = loadContents(shulkerStack);
		int targetMax = template.getMaxStackSize();
		ItemStack extracted = ItemStack.EMPTY;
		boolean changed = false;

		for (int i = 0; i < SHULKER_SLOTS; i++) {
			ItemStack slotStack = items.get(i);
			if (slotStack.isEmpty() || !ItemStack.isSameItemSameComponents(slotStack, template)) {
				continue;
			}
			int needed = extracted.isEmpty() ? targetMax : (targetMax - extracted.getCount());
			if (needed <= 0) {
				break;
			}
			int take = Math.min(needed, slotStack.getCount());
			if (extracted.isEmpty()) {
				extracted = slotStack.copyWithCount(take);
			} else {
				extracted.grow(take);
			}
			slotStack.shrink(take);
			if (slotStack.isEmpty()) {
				items.set(i, ItemStack.EMPTY);
			}
			changed = true;
			if (extracted.getCount() >= targetMax) {
				break;
			}
		}

		if (changed) {
			saveContents(shulkerStack, items);
		}
		return extracted;
	}
}
