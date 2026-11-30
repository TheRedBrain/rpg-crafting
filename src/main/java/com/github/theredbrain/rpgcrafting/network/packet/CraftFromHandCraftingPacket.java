package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

public record CraftFromHandCraftingPacket(ResourceKey<Recipe<?>> recipeIdentifier) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<CraftFromHandCraftingPacket> PACKET_ID = new CustomPacketPayload.Type<>(RPGCrafting.identifier("craft_from_hand_crafting"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CraftFromHandCraftingPacket> PACKET_CODEC = StreamCodec.ofMember(CraftFromHandCraftingPacket::write, CraftFromHandCraftingPacket::new);

	public CraftFromHandCraftingPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(ResourceKey.streamCodec(Registries.RECIPE).decode(registryByteBuf));
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		ResourceKey.streamCodec(Registries.RECIPE).encode(registryByteBuf, this.recipeIdentifier);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
