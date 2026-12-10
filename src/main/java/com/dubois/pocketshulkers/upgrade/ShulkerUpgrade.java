package com.dubois.pocketshulkers.upgrade;

import com.dubois.pocketshulkers.PocketShulkersMod;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum ShulkerUpgrade implements StringRepresentable {
	VACUUM(0, "vacuum", ChatFormatting.DARK_PURPLE),
	FILTERED_VACUUM(1, "filtered_vacuum", ChatFormatting.LIGHT_PURPLE),
	DISPENSER(2, "dispenser", ChatFormatting.GRAY);

	public static final Codec<ShulkerUpgrade> CODEC = StringRepresentable.fromEnum(ShulkerUpgrade::values);
	private static final IntFunction<ShulkerUpgrade> BY_ID = ByIdMap.continuous(
			ShulkerUpgrade::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
	);
	public static final StreamCodec<ByteBuf, ShulkerUpgrade> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ShulkerUpgrade::id);

	private final int id;
	private final String name;
	private final ChatFormatting color;
	private final Identifier trimTextureId;

	ShulkerUpgrade(int id, String name, ChatFormatting color) {
		this.id = id;
		this.name = name;
		this.color = color;
		this.trimTextureId = Identifier.fromNamespaceAndPath(PocketShulkersMod.MOD_ID, "entity/shulker/trim_" + name);
	}

	public int id() {
		return this.id;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}

	public ChatFormatting color() {
		return this.color;
	}

	public Identifier trimTextureId() {
		return this.trimTextureId;
	}

	public Component displayName() {
		return Component.translatable("upgrade.pocket-shulkers." + this.name).withStyle(this.color);
	}

	public Component description() {
		return Component.translatable("upgrade.pocket-shulkers." + this.name + ".desc").withStyle(ChatFormatting.GRAY);
	}

	public static ShulkerUpgrade byName(String name) {
		for (ShulkerUpgrade value : values()) {
			if (value.name.equals(name)) {
				return value;
			}
		}
		return null;
	}
}
