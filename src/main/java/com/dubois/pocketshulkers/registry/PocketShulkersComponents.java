package com.dubois.pocketshulkers.registry;

import com.dubois.pocketshulkers.PocketShulkersMod;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class PocketShulkersComponents {
	public static final DataComponentType<ShulkerUpgrade> SHULKER_UPGRADE = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Identifier.fromNamespaceAndPath(PocketShulkersMod.MOD_ID, "shulker_upgrade"),
			DataComponentType.<ShulkerUpgrade>builder()
					.persistent(ShulkerUpgrade.CODEC)
					.networkSynchronized(ShulkerUpgrade.STREAM_CODEC)
					.build()
	);

	private PocketShulkersComponents() {
	}

	public static void register() {
		// Triggers static initialization
	}
}
