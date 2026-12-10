package com.dubois.pocketshulkers.client.mixin;

import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ShulkerBoxSpecialRenderer.class)
public interface ShulkerBoxSpecialRendererAccessor {
	@Accessor("shulkerBoxRenderer")
	ShulkerBoxRenderer pocketshulkers$getShulkerBoxRenderer();

	@Accessor("openness")
	float pocketshulkers$getOpenness();
}
