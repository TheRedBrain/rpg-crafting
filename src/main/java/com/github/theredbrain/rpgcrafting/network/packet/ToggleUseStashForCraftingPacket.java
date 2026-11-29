package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleUseStashForCraftingPacket(boolean useStashForCrafting) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ToggleUseStashForCraftingPacket> PACKET_ID = new CustomPacketPayload.Type<>(RPGCrafting.identifier("toggle_stash_for_crafting"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleUseStashForCraftingPacket> PACKET_CODEC = StreamCodec.ofMember(ToggleUseStashForCraftingPacket::write, ToggleUseStashForCraftingPacket::new);

	public ToggleUseStashForCraftingPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readBoolean());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeBoolean(useStashForCrafting);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
