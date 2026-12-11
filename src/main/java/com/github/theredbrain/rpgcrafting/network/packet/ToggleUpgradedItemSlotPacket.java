package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;

public record ToggleUpgradedItemSlotPacket(
		boolean enableSlot
) implements CustomPacketPayload {
	public static final Type<ToggleUpgradedItemSlotPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("toggle_upgraded_item_slot"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleUpgradedItemSlotPacket> PACKET_CODEC = StreamCodec.ofMember(ToggleUpgradedItemSlotPacket::write, ToggleUpgradedItemSlotPacket::new);

	public ToggleUpgradedItemSlotPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(
				ByteBufCodecs.BOOL.decode(registryByteBuf));
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		ByteBufCodecs.BOOL.encode(registryByteBuf, this.enableSlot);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
