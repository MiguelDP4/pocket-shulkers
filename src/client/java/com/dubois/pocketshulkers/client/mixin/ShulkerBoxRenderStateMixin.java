package com.dubois.pocketshulkers.client.mixin;

import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.upgrade.UpgradedShulkerAccess;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ShulkerBoxRenderState.class)
public abstract class ShulkerBoxRenderStateMixin implements UpgradedShulkerAccess {
	@Unique
	@Nullable
	private ShulkerUpgrade pocketshulkers$upgrade;

	@Override
	@Nullable
	public ShulkerUpgrade pocketshulkers$getUpgrade() {
		return this.pocketshulkers$upgrade;
	}

	@Override
	public void pocketshulkers$setUpgrade(@Nullable ShulkerUpgrade upgrade) {
		this.pocketshulkers$upgrade = upgrade;
	}
}
