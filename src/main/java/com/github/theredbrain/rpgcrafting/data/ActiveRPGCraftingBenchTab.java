package com.github.theredbrain.rpgcrafting.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ActiveRPGCraftingBenchTab(
		RPGCraftingBenchTab.Display display,
		boolean specialCraftingEnabled,
		int level,
		boolean enableUpgradeItemSlot
) {
	public static final Codec<ActiveRPGCraftingBenchTab> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			RPGCraftingBenchTab.Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			Codec.BOOL.optionalFieldOf("special_crafting_enabled", true).forGetter(x -> x.specialCraftingEnabled),
			Codec.INT.fieldOf("level").forGetter(x -> x.level),
			Codec.BOOL.optionalFieldOf("enable_upgrade_item_slot", false).forGetter(x -> x.enableUpgradeItemSlot)
	).apply(instance, ActiveRPGCraftingBenchTab::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ActiveRPGCraftingBenchTab> STREAM_CODEC = StreamCodec.ofMember(ActiveRPGCraftingBenchTab::write, ActiveRPGCraftingBenchTab::new);

	public ActiveRPGCraftingBenchTab(final RegistryFriendlyByteBuf registryByteBuf) {
		this(
				RPGCraftingBenchTab.Display.STREAM_CODEC.decode(registryByteBuf),
				ByteBufCodecs.BOOL.decode(registryByteBuf),
				ByteBufCodecs.INT.decode(registryByteBuf),
				ByteBufCodecs.BOOL.decode(registryByteBuf)
		);
	}

	private void write(final FriendlyByteBuf registryByteBuf) {
		RPGCraftingBenchTab.Display.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.display);
		ByteBufCodecs.BOOL.encode(registryByteBuf, this.specialCraftingEnabled);
		ByteBufCodecs.INT.encode(registryByteBuf, this.level);
		ByteBufCodecs.BOOL.encode(registryByteBuf, this.enableUpgradeItemSlot);
	}

}
