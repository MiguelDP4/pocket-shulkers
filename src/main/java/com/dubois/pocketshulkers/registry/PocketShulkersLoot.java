package com.dubois.pocketshulkers.registry;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class PocketShulkersLoot {
	private PocketShulkersLoot() {
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			if (BuiltInLootTables.END_CITY_TREASURE.equals(key)) {
				// ~22% chance per End City chest to contain one of the 3 Shulker Smithing Templates
				LootPool.Builder pool = LootPool.lootPool()
						.when(LootItemRandomChanceCondition.randomChance(0.22f))
						.add(LootItem.lootTableItem(PocketShulkersItems.VACUUM_SHULKER_SMITHING_TEMPLATE).setWeight(1))
						.add(LootItem.lootTableItem(PocketShulkersItems.FILTERED_VACUUM_SHULKER_SMITHING_TEMPLATE).setWeight(1))
						.add(LootItem.lootTableItem(PocketShulkersItems.DISPENSER_SHULKER_SMITHING_TEMPLATE).setWeight(1));
				tableBuilder.withPool(pool);
			}
		});
	}
}
