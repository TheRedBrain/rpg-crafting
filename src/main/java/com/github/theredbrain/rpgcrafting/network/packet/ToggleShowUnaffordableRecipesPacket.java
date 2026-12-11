package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleShowUnaffordableRecipesPacket(boolean showUnaffordableRecipes) implements CustomPacketPayload {
	public static final Type<ToggleShowUnaffordableRecipesPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("toggle_show_unaffordable_recipes"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleShowUnaffordableRecipesPacket> PACKET_CODEC = StreamCodec.ofMember(ToggleShowUnaffordableRecipesPacket::write, ToggleShowUnaffordableRecipesPacket::new);

	public ToggleShowUnaffordableRecipesPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readBoolean());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeBoolean(showUnaffordableRecipes);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
