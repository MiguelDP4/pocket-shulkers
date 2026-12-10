package com.dubois.pocketshulkers.registry;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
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
				PocketShulkersConfig cfg = PocketShulkersConfig.get();
				if (cfg.endCityTemplateChance <= 0.0f) {
					return;
				}
				int totalWeight = Math.max(0, cfg.vacuumWeight)
						+ Math.max(0, cfg.filteredVacuumWeight)
						+ Math.max(0, cfg.dispenserWeight);
				if (totalWeight <= 0) {
					return;
				}

				LootPool.Builder pool = LootPool.lootPool()
						.when(LootItemRandomChanceCondition.randomChance(cfg.endCityTemplateChance));
				if (cfg.vacuumWeight > 0) {
					pool.add(LootItem.lootTableItem(PocketShulkersItems.VACUUM_SHULKER_SMITHING_TEMPLATE)
							.setWeight(cfg.vacuumWeight));
				}
				if (cfg.filteredVacuumWeight > 0) {
					pool.add(LootItem.lootTableItem(PocketShulkersItems.FILTERED_VACUUM_SHULKER_SMITHING_TEMPLATE)
							.setWeight(cfg.filteredVacuumWeight));
				}
				if (cfg.dispenserWeight > 0) {
					pool.add(LootItem.lootTableItem(PocketShulkersItems.DISPENSER_SHULKER_SMITHING_TEMPLATE)
							.setWeight(cfg.dispenserWeight));
				}
				tableBuilder.withPool(pool);
			}
		});
	}
}
