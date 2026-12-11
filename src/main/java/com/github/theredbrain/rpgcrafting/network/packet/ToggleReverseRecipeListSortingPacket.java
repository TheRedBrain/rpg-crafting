package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleReverseRecipeListSortingPacket(boolean reverseRecipeListSorting) implements CustomPacketPayload {
	public static final Type<ToggleReverseRecipeListSortingPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("toggle_reverse_recipe_list_sorting"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleReverseRecipeListSortingPacket> PACKET_CODEC = StreamCodec.ofMember(ToggleReverseRecipeListSortingPacket::write, ToggleReverseRecipeListSortingPacket::new);

	public ToggleReverseRecipeListSortingPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readBoolean());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeBoolean(reverseRecipeListSorting);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
