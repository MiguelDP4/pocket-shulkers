package com.dubois.pocketshulkers.recipe;

import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;

import java.util.List;
import java.util.Optional;

public class ShulkerUpgradeSmithingRecipe extends SimpleSmithingRecipe {
	public static final MapCodec<ShulkerUpgradeSmithingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
			Ingredient.CODEC.fieldOf("template").forGetter(r -> r.template),
			Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
			Ingredient.CODEC.fieldOf("addition").forGetter(r -> r.addition),
			ShulkerUpgrade.CODEC.fieldOf("upgrade").forGetter(r -> r.upgrade)
	).apply(instance, ShulkerUpgradeSmithingRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ShulkerUpgradeSmithingRecipe> STREAM_CODEC = StreamCodec.composite(
			CommonInfo.STREAM_CODEC, r -> r.commonInfo,
			Ingredient.CONTENTS_STREAM_CODEC, r -> r.template,
			Ingredient.CONTENTS_STREAM_CODEC, r -> r.base,
			Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
			ShulkerUpgrade.STREAM_CODEC, r -> r.upgrade,
			ShulkerUpgradeSmithingRecipe::new
	);

	public static final RecipeSerializer<ShulkerUpgradeSmithingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient template;
	private final Ingredient base;
	private final Ingredient addition;
	private final ShulkerUpgrade upgrade;

	public ShulkerUpgradeSmithingRecipe(CommonInfo commonInfo, Ingredient template, Ingredient base, Ingredient addition, ShulkerUpgrade upgrade) {
		super(commonInfo);
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.upgrade = upgrade;
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput input) {
		ItemStack baseStack = input.base();
		if (baseStack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		// Prevent redundant re-applying the exact same upgrade
		if (baseStack.get(PocketShulkersComponents.SHULKER_UPGRADE) == this.upgrade) {
			return ItemStack.EMPTY;
		}
		ItemStack result = baseStack.copyWithCount(1);
		result.set(PocketShulkersComponents.SHULKER_UPGRADE, this.upgrade);
		return result;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return Optional.of(this.template);
	}

	@Override
	public Ingredient baseIngredient() {
		return this.base;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return Optional.of(this.addition);
	}

	@Override
	public RecipeSerializer<ShulkerUpgradeSmithingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	protected PlacementInfo createPlacementInfo() {
		return PlacementInfo.createFromOptionals(List.of(
				Optional.of(this.template),
				Optional.of(this.base),
				Optional.of(this.addition)
		));
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new SmithingRecipeDisplay(
				this.template.display(),
				this.base.display(),
				this.addition.display(),
				this.base.display(),
				SlotDisplay.Empty.INSTANCE
		));
	}
}
