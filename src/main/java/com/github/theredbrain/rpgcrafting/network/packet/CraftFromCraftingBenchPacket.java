package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CraftFromCraftingBenchPacket(String recipeIdentifier,
										   boolean useStorageInventory) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<CraftFromCraftingBenchPacket> PACKET_ID = new CustomPacketPayload.Type<>(RPGCrafting.identifier("craft_from_crafting_bench"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CraftFromCraftingBenchPacket> PACKET_CODEC = StreamCodec.ofMember(CraftFromCraftingBenchPacket::write, CraftFromCraftingBenchPacket::new);

	public CraftFromCraftingBenchPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readUtf(), registryByteBuf.readBoolean());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeUtf(recipeIdentifier);
		registryByteBuf.writeBoolean(useStorageInventory);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
