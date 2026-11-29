package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenCraftingListScreenPacket() implements CustomPacketPayload {
	public static final Type<OpenCraftingListScreenPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("open_crafting_list_screen"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenCraftingListScreenPacket> PACKET_CODEC = StreamCodec.ofMember(OpenCraftingListScreenPacket::write, OpenCraftingListScreenPacket::new);

	public OpenCraftingListScreenPacket(FriendlyByteBuf buf) {
		this();
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
