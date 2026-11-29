package com.github.theredbrain.rpgcrafting.component.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OpensRPGCraftingScreenComponent(
		int crafting_tab
) {
	public static final Codec<OpensRPGCraftingScreenComponent> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
							Codec.INT.fieldOf("crafting_tab").forGetter(OpensRPGCraftingScreenComponent::crafting_tab)
					)
					.apply(instance, OpensRPGCraftingScreenComponent::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, OpensRPGCraftingScreenComponent> PACKET_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT,
			OpensRPGCraftingScreenComponent::crafting_tab,
			OpensRPGCraftingScreenComponent::new
	);

	public OpensRPGCraftingScreenComponent(
			int crafting_tab
	) {
		this.crafting_tab = crafting_tab;
	}
}
