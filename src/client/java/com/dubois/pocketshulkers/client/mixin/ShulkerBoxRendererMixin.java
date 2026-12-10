package com.dubois.pocketshulkers.client.mixin;

import com.dubois.pocketshulkers.client.render.ShulkerTrimSpecialRenderer;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.upgrade.UpgradedShulkerAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxRenderer.class)
public abstract class ShulkerBoxRendererMixin {
	@Shadow
	protected abstract void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
	                               Direction direction, float progress, ModelFeatureRenderer.CrumblingOverlay crumbling,
	                               SpriteId sprite, int outlineColor);

	@Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/ShulkerBoxBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ShulkerBoxRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
			at = @At("TAIL"))
	private void pocketshulkers$extractUpgradeState(ShulkerBoxBlockEntity blockEntity, ShulkerBoxRenderState state,
	                                                float tickDelta, Vec3 cameraPos,
	                                                ModelFeatureRenderer.CrumblingOverlay crumbling, CallbackInfo ci) {
		ShulkerUpgrade upgrade = ((UpgradedShulkerAccess) blockEntity).pocketshulkers$getUpgrade();
		((UpgradedShulkerAccess) state).pocketshulkers$setUpgrade(upgrade);
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/ShulkerBoxRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
			at = @At("TAIL"))
	private void pocketshulkers$renderPlacedShulkerTrim(ShulkerBoxRenderState state, PoseStack poseStack,
	                                                    SubmitNodeCollector collector, CameraRenderState cameraState,
	                                                    CallbackInfo ci) {
		ShulkerUpgrade upgrade = ((UpgradedShulkerAccess) state).pocketshulkers$getUpgrade();
		if (upgrade == null) {
			return;
		}
		int effectiveLight = (upgrade == ShulkerUpgrade.FILTERED_VACUUM) ? 0x00F000F0 : state.lightCoords;
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.scale(1.018f, 1.018f, 1.018f);
		poseStack.translate(-0.5f, -0.5f, -0.5f);
		this.submit(poseStack, collector, effectiveLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
				state.direction, state.progress, null, ShulkerTrimSpecialRenderer.getTrimSprite(upgrade), 0);
		poseStack.popPose();
	}
}
