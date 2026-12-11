package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ToggleShowUnaffordableRecipesPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<ToggleShowUnaffordableRecipesPacket> {
	@Override
	public void receive(ToggleShowUnaffordableRecipesPacket payload, ServerPlayNetworking.Context context) {
		RPGCraftingDataAttachments.setShowUnaffordableRecipesDataAttachment(context.player(), payload.showUnaffordableRecipes());
	}
}
