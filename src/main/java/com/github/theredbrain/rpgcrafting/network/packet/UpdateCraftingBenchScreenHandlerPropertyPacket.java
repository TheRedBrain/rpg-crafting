package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateCraftingBenchScreenHandlerPropertyPacket(
		int shouldScreenCalculateCraftingStatus) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<UpdateCraftingBenchScreenHandlerPropertyPacket> PACKET_ID = new CustomPacketPayload.Type<>(RPGCrafting.identifier("update_crafting_bench_screen_handler_property"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateCraftingBenchScreenHandlerPropertyPacket> PACKET_CODEC = StreamCodec.ofMember(UpdateCraftingBenchScreenHandlerPropertyPacket::write, UpdateCraftingBenchScreenHandlerPropertyPacket::new);

	public UpdateCraftingBenchScreenHandlerPropertyPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readInt());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeInt(shouldScreenCalculateCraftingStatus);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
