package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateRecipeListScreenHandlerSelectedRecipePacket(int newSelectedRecipe) implements CustomPacketPayload {
	public static final Type<UpdateRecipeListScreenHandlerSelectedRecipePacket> PACKET_ID = new Type<>(RPGCrafting.identifier("update_recipe_list_screen_handler_selected_recipe"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateRecipeListScreenHandlerSelectedRecipePacket> PACKET_CODEC = StreamCodec.ofMember(UpdateRecipeListScreenHandlerSelectedRecipePacket::write, UpdateRecipeListScreenHandlerSelectedRecipePacket::new);

	public UpdateRecipeListScreenHandlerSelectedRecipePacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readInt());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeInt(newSelectedRecipe);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
