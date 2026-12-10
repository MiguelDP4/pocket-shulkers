package com.dubois.pocketshulkers.client.render;

import com.dubois.pocketshulkers.client.mixin.ShulkerBoxSpecialRendererAccessor;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.joml.Vector3fc;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public final class ShulkerTrimSpecialRenderer implements NoDataSpecialModelRenderer {
	private static final Map<ShulkerUpgrade, SpriteId> TRIM_SPRITES = new EnumMap<>(ShulkerUpgrade.class);

	private final ShulkerBoxRenderer shulkerBoxRenderer;
	private final float openness;
	private final SpriteId trimSprite;
	private final boolean emissive;

	private ShulkerTrimSpecialRenderer(ShulkerBoxRenderer shulkerBoxRenderer, float openness, SpriteId trimSprite, boolean emissive) {
		this.shulkerBoxRenderer = shulkerBoxRenderer;
		this.openness = openness;
		this.trimSprite = trimSprite;
		this.emissive = emissive;
	}

	public static SpriteId getTrimSprite(ShulkerUpgrade upgrade) {
		return TRIM_SPRITES.computeIfAbsent(upgrade,
				u -> new SpriteId(Sheets.SHULKER_SHEET, u.trimTextureId()));
	}

	public static ShulkerTrimSpecialRenderer forUpgrade(ShulkerBoxSpecialRenderer base, ShulkerUpgrade upgrade) {
		ShulkerBoxSpecialRendererAccessor accessor = (ShulkerBoxSpecialRendererAccessor) base;
		return new ShulkerTrimSpecialRenderer(
				accessor.pocketshulkers$getShulkerBoxRenderer(),
				accessor.pocketshulkers$getOpenness(),
				getTrimSprite(upgrade),
				upgrade == ShulkerUpgrade.FILTERED_VACUUM
		);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
		// In ShulkerBoxModel local space (after modelTransform), X/Z span [-0.5, 0.5] and Y spans [0.5, 1.5].
		// Scaling around the true cube center (0.0, 1.0, 0.0) offsets all 6 faces symmetrically outward.
		int effectiveLight = this.emissive ? 0x00F000F0 : light;
		poseStack.pushPose();
		poseStack.translate(0.0f, 1.0f, 0.0f);
		poseStack.scale(1.018f, 1.018f, 1.018f);
		poseStack.translate(0.0f, -1.0f, 0.0f);
		this.shulkerBoxRenderer.submit(poseStack, collector, effectiveLight, overlay, this.openness, null, this.trimSprite, outlineColor);
		poseStack.popPose();
	}

	@Override
	public void getExtents(Consumer<Vector3fc> consumer) {
		this.shulkerBoxRenderer.getExtents(this.openness, consumer);
	}
}
