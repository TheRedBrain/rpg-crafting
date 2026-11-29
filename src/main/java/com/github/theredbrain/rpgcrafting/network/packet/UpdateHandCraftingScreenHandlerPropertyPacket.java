package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateHandCraftingScreenHandlerPropertyPacket(
		int shouldScreenCalculateCraftingStatus) implements CustomPacketPayload {
	public static final Type<UpdateHandCraftingScreenHandlerPropertyPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("update_hand_crafting_screen_handler_property"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateHandCraftingScreenHandlerPropertyPacket> PACKET_CODEC = StreamCodec.ofMember(UpdateHandCraftingScreenHandlerPropertyPacket::write, UpdateHandCraftingScreenHandlerPropertyPacket::new);

	public UpdateHandCraftingScreenHandlerPropertyPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readInt());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeInt(shouldScreenCalculateCraftingStatus);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
