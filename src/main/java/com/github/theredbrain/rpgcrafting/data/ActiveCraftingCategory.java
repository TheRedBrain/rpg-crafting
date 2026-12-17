package com.github.theredbrain.rpgcrafting.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record ActiveCraftingCategory(
		RPGCraftingCategory.Display display,
		Optional<RPGCraftingCategory.SpecialCrafting> specialCrafting,
		int level,
		Optional<RPGCraftingCategory.UpgradedItemSlot> standardUpgradeItemSlot
) {
	public static final Codec<ActiveCraftingCategory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			RPGCraftingCategory.Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			RPGCraftingCategory.SpecialCrafting.CODEC.optionalFieldOf("special_crafting").forGetter(x -> x.specialCrafting),
			Codec.INT.fieldOf("level").forGetter(x -> x.level),
			RPGCraftingCategory.UpgradedItemSlot.CODEC.optionalFieldOf("standard_upgrade_item_slot").forGetter(x -> x.standardUpgradeItemSlot)
	).apply(instance, ActiveCraftingCategory::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ActiveCraftingCategory> STREAM_CODEC = StreamCodec.ofMember(ActiveCraftingCategory::write, ActiveCraftingCategory::new);

	public ActiveCraftingCategory(final FriendlyByteBuf friendlyByteBuf) {
		this(
				RPGCraftingCategory.Display.STREAM_CODEC.decode((RegistryFriendlyByteBuf) friendlyByteBuf),
				ByteBufCodecs.optional(RPGCraftingCategory.SpecialCrafting.STREAM_CODEC).decode((RegistryFriendlyByteBuf) friendlyByteBuf),
				ByteBufCodecs.INT.decode(friendlyByteBuf),
				ByteBufCodecs.optional(RPGCraftingCategory.UpgradedItemSlot.STREAM_CODEC).decode((RegistryFriendlyByteBuf) friendlyByteBuf)
		);
	}

	private void write(final FriendlyByteBuf friendlyByteBuf) {
		RPGCraftingCategory.Display.STREAM_CODEC.encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.display);
		ByteBufCodecs.optional(RPGCraftingCategory.SpecialCrafting.STREAM_CODEC).encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.specialCrafting);
		ByteBufCodecs.INT.encode(friendlyByteBuf, this.level);
		ByteBufCodecs.optional(RPGCraftingCategory.UpgradedItemSlot.STREAM_CODEC).encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.standardUpgradeItemSlot);
	}

}
