package com.github.theredbrain.rpgcrafting.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record ActiveRPGCraftingBenchTab(
		RPGCraftingBenchTab.Display display,
		Optional<RPGCraftingBenchTab.SpecialCrafting> specialCrafting,
		int level,
		Optional<RPGCraftingBenchTab.UpgradedItemSlot> standardUpgradeItemSlot
) {
	public static final Codec<ActiveRPGCraftingBenchTab> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			RPGCraftingBenchTab.Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			RPGCraftingBenchTab.SpecialCrafting.CODEC.optionalFieldOf("special_crafting").forGetter(x -> x.specialCrafting),
			Codec.INT.fieldOf("level").forGetter(x -> x.level),
			RPGCraftingBenchTab.UpgradedItemSlot.CODEC.optionalFieldOf("standard_upgrade_item_slot").forGetter(x -> x.standardUpgradeItemSlot)
	).apply(instance, ActiveRPGCraftingBenchTab::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ActiveRPGCraftingBenchTab> STREAM_CODEC = StreamCodec.ofMember(ActiveRPGCraftingBenchTab::write, ActiveRPGCraftingBenchTab::new);

	public ActiveRPGCraftingBenchTab(final FriendlyByteBuf friendlyByteBuf) {
		this(
				RPGCraftingBenchTab.Display.STREAM_CODEC.decode((RegistryFriendlyByteBuf) friendlyByteBuf),
				ByteBufCodecs.optional(RPGCraftingBenchTab.SpecialCrafting.STREAM_CODEC).decode((RegistryFriendlyByteBuf) friendlyByteBuf),
				ByteBufCodecs.INT.decode(friendlyByteBuf),
				ByteBufCodecs.optional(RPGCraftingBenchTab.UpgradedItemSlot.STREAM_CODEC).decode((RegistryFriendlyByteBuf) friendlyByteBuf)
		);
	}

	private void write(final FriendlyByteBuf friendlyByteBuf) {
		RPGCraftingBenchTab.Display.STREAM_CODEC.encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.display);
		ByteBufCodecs.optional(RPGCraftingBenchTab.SpecialCrafting.STREAM_CODEC).encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.specialCrafting);
		ByteBufCodecs.INT.encode(friendlyByteBuf, this.level);
		ByteBufCodecs.optional(RPGCraftingBenchTab.UpgradedItemSlot.STREAM_CODEC).encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.standardUpgradeItemSlot);
	}

}
