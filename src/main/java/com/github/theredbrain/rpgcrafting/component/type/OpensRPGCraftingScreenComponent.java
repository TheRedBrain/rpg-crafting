package com.github.theredbrain.rpgcrafting.component.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record OpensRPGCraftingScreenComponent(
		Identifier crafting_tab,
		int baseLevel
) {
	public static final Codec<OpensRPGCraftingScreenComponent> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
							Identifier.CODEC.fieldOf("crafting_tab").forGetter(x -> x.crafting_tab),
							Codec.INT.optionalFieldOf("baseLevel", 0).forGetter(x -> x.baseLevel)
					)
					.apply(instance, OpensRPGCraftingScreenComponent::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, OpensRPGCraftingScreenComponent> PACKET_CODEC = StreamCodec.composite(
			Identifier.STREAM_CODEC,
			OpensRPGCraftingScreenComponent::crafting_tab,
			ByteBufCodecs.INT,
			OpensRPGCraftingScreenComponent::baseLevel,
			OpensRPGCraftingScreenComponent::new
	);

}
