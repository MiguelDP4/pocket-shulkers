package com.dubois.pocketshulkers.client.mixin;

import com.dubois.pocketshulkers.client.render.ShulkerTrimSpecialRenderer;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.util.ShulkerHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(SpecialModelWrapper.class)
public abstract class SpecialModelWrapperMixin<T> {
	@Shadow
	@Final
	private SpecialModelRenderer<T> specialRenderer;

	@Shadow
	@Final
	private ModelRenderProperties properties;

	@Shadow
	@Final
	private Supplier<Vector3fc[]> extents;

	@Shadow
	@Final
	private Matrix4fc transformation;

	@Inject(method = "update", at = @At("TAIL"))
	private void pocketshulkers$addShulkerTrimLayer(ItemStackRenderState output, ItemStack stack,
	                                                ItemModelResolver resolver, ItemDisplayContext displayContext,
	                                                ClientLevel level, ItemOwner owner, int seed, CallbackInfo ci) {
		if (!(this.specialRenderer instanceof ShulkerBoxSpecialRenderer shulkerSpecial)) {
			return;
		}
		ShulkerUpgrade upgrade = ShulkerHelper.getUpgrade(stack);
		if (upgrade == null) {
			return;
		}

		output.appendModelIdentityElement(upgrade);
		ItemStackRenderState.LayerRenderState trimLayer = output.newLayer();
		trimLayer.setExtents(this.extents);
		trimLayer.setLocalTransform(this.transformation);
		trimLayer.setupSpecialModel(ShulkerTrimSpecialRenderer.forUpgrade(shulkerSpecial, upgrade), null);
		this.properties.applyToLayer(trimLayer, displayContext);
	}
}
