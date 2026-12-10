package com.dubois.pocketshulkers.registry;

import com.dubois.pocketshulkers.PocketShulkersMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public final class PocketShulkersItems {
	private static final List<Identifier> EMPTY_SHULKER_ICONS = List.of(
			Identifier.withDefaultNamespace("container/slot/ingot")
	);
	private static final List<Identifier> EMPTY_MATERIAL_ICONS = List.of(
			Identifier.withDefaultNamespace("container/slot/ingot")
	);

	public static final Item VACUUM_SHULKER_SMITHING_TEMPLATE = registerTemplate(
			"vacuum_shulker_smithing_template",
			"vacuum"
	);

	public static final Item FILTERED_VACUUM_SHULKER_SMITHING_TEMPLATE = registerTemplate(
			"filtered_vacuum_shulker_smithing_template",
			"filtered_vacuum"
	);

	public static final Item DISPENSER_SHULKER_SMITHING_TEMPLATE = registerTemplate(
			"dispenser_shulker_smithing_template",
			"dispenser"
	);

	private PocketShulkersItems() {
	}

	private static Item registerTemplate(String itemPath, String keyPrefix) {
		Identifier id = Identifier.fromNamespaceAndPath(PocketShulkersMod.MOD_ID, itemPath);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);

		Component appliesTo = Component.translatable("item.pocket-shulkers.smithing_template.applies_to")
				.withStyle(ChatFormatting.BLUE);
		Component ingredients = Component.translatable("item.pocket-shulkers." + keyPrefix + "_template.ingredients")
				.withStyle(ChatFormatting.BLUE);
		Component baseSlotDesc = Component.translatable("item.pocket-shulkers.smithing_template.base_slot_description");
		Component additionsSlotDesc = Component.translatable("item.pocket-shulkers." + keyPrefix + "_template.additions_slot_description");

		Item.Properties properties = new Item.Properties()
				.setId(key)
				.rarity(Rarity.UNCOMMON);

		SmithingTemplateItem item = new SmithingTemplateItem(
				appliesTo,
				ingredients,
				baseSlotDesc,
				additionsSlotDesc,
				EMPTY_SHULKER_ICONS,
				EMPTY_MATERIAL_ICONS,
				properties
		);

		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void register() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
			entries.accept(VACUUM_SHULKER_SMITHING_TEMPLATE);
			entries.accept(FILTERED_VACUUM_SHULKER_SMITHING_TEMPLATE);
			entries.accept(DISPENSER_SHULKER_SMITHING_TEMPLATE);
		});
	}
}
