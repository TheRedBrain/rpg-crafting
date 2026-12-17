package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingCategory;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Optional;

public record UpdateRPGCraftingBenchSlotsPacket(
		int stashTabIndex,
		Optional<RPGCraftingCategory.UpgradedItemSlot> upgradedItemSlot
) implements CustomPacketPayload {
	public static final Type<UpdateRPGCraftingBenchSlotsPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("update_rpg_crafting_bench_slots"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateRPGCraftingBenchSlotsPacket> PACKET_CODEC = StreamCodec.ofMember(UpdateRPGCraftingBenchSlotsPacket::write, UpdateRPGCraftingBenchSlotsPacket::new);

	public UpdateRPGCraftingBenchSlotsPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(
				ByteBufCodecs.INT.decode(registryByteBuf),
				ByteBufCodecs.optional(RPGCraftingCategory.UpgradedItemSlot.STREAM_CODEC).decode(registryByteBuf)
		);
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		ByteBufCodecs.INT.encode(registryByteBuf, this.stashTabIndex);
		ByteBufCodecs.optional(RPGCraftingCategory.UpgradedItemSlot.STREAM_CODEC).encode(registryByteBuf, this.upgradedItemSlot);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
