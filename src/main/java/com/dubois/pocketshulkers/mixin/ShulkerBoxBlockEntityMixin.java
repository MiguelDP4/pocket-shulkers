package com.dubois.pocketshulkers.mixin;

import com.dubois.pocketshulkers.registry.PocketShulkersComponents;
import com.dubois.pocketshulkers.upgrade.ShulkerUpgrade;
import com.dubois.pocketshulkers.upgrade.UpgradedShulkerAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxBlockEntityMixin extends BlockEntity implements UpgradedShulkerAccess {
	@Unique
	private static final String UPGRADE_NBT_KEY = "PocketShulkerUpgrade";

	@Unique
	@Nullable
	private ShulkerUpgrade pocketshulkers$upgrade;

	protected ShulkerBoxBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	@Nullable
	public ShulkerUpgrade pocketshulkers$getUpgrade() {
		return this.pocketshulkers$upgrade;
	}

	@Override
	public void pocketshulkers$setUpgrade(@Nullable ShulkerUpgrade upgrade) {
		this.pocketshulkers$upgrade = upgrade;
	}

	@Inject(method = "loadAdditional", at = @At("TAIL"))
	private void pocketshulkers$loadUpgrade(ValueInput input, CallbackInfo ci) {
		this.pocketshulkers$upgrade = input.read(UPGRADE_NBT_KEY, ShulkerUpgrade.CODEC).orElse(null);
	}

	@Inject(method = "saveAdditional", at = @At("TAIL"))
	private void pocketshulkers$saveUpgrade(ValueOutput output, CallbackInfo ci) {
		output.storeNullable(UPGRADE_NBT_KEY, ShulkerUpgrade.CODEC, this.pocketshulkers$upgrade);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		this.pocketshulkers$upgrade = components.get(PocketShulkersComponents.SHULKER_UPGRADE);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (this.pocketshulkers$upgrade != null) {
			builder.set(PocketShulkersComponents.SHULKER_UPGRADE, this.pocketshulkers$upgrade);
		}
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);
		if (this.pocketshulkers$upgrade != null) {
			tag.putString(UPGRADE_NBT_KEY, this.pocketshulkers$upgrade.getSerializedName());
		}
		return tag;
	}

	@Override
	@Nullable
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
