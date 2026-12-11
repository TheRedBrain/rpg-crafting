package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ToggleReverseRecipeListSortingPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<ToggleReverseRecipeListSortingPacket> {
	@Override
	public void receive(ToggleReverseRecipeListSortingPacket payload, ServerPlayNetworking.Context context) {
		RPGCraftingDataAttachments.setReverseRecipeListSortingDataAttachment(context.player(), payload.reverseRecipeListSorting());
	}
}
