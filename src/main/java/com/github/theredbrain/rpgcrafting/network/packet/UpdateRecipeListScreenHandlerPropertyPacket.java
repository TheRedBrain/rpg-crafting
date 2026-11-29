package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateRecipeListScreenHandlerPropertyPacket(
		int shouldScreenCalculateRecipeList) implements CustomPacketPayload {
	public static final Type<UpdateRecipeListScreenHandlerPropertyPacket> PACKET_ID = new Type<>(RPGCrafting.identifier("update_recipe_list_screen_handler_property"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateRecipeListScreenHandlerPropertyPacket> PACKET_CODEC = StreamCodec.ofMember(UpdateRecipeListScreenHandlerPropertyPacket::write, UpdateRecipeListScreenHandlerPropertyPacket::new);

	public UpdateRecipeListScreenHandlerPropertyPacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readInt());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeInt(shouldScreenCalculateRecipeList);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
