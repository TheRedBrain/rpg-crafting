package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenHandCraftingScreenPacket() implements CustomPacketPayload {
	public static final Type<OpenHandCraftingScreenPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("open_hand_crafting_screen"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenHandCraftingScreenPacket> PACKET_CODEC = StreamCodec.ofMember(OpenHandCraftingScreenPacket::write, OpenHandCraftingScreenPacket::new);

	public OpenHandCraftingScreenPacket(FriendlyByteBuf buf) {
		this();
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
