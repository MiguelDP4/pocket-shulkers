package com.dubois.pocketshulkers.registry;

import com.dubois.pocketshulkers.PocketShulkersMod;
import com.dubois.pocketshulkers.recipe.ShulkerUpgradeSmithingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class PocketShulkersRecipes {
	private PocketShulkersRecipes() {
	}

	public static void register() {
		Registry.register(
				BuiltInRegistries.RECIPE_SERIALIZER,
				Identifier.fromNamespaceAndPath(PocketShulkersMod.MOD_ID, "shulker_upgrade_smithing"),
				ShulkerUpgradeSmithingRecipe.SERIALIZER
		);
	}
}
