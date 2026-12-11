package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ToggleUseStashForCraftingPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<ToggleUseStashForCraftingPacket> {
	@Override
	public void receive(ToggleUseStashForCraftingPacket payload, ServerPlayNetworking.Context context) {
		RPGCraftingDataAttachments.setUseStashForCraftingDataAttachment(context.player(), payload.useStashForCrafting());
	}
}
