package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.RPGCraftingMenu;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class UpdateCraftingBenchScreenHandlerPropertyPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<UpdateCraftingBenchScreenHandlerPropertyPacket> {
	@Override
	public void receive(UpdateCraftingBenchScreenHandlerPropertyPacket payload, ServerPlayNetworking.Context context) {
		if (context.player().containerMenu instanceof RPGCraftingMenu rpgCraftingMenu) {
			rpgCraftingMenu.setShouldScreenCalculateCraftingStatus(payload.shouldScreenCalculateCraftingStatus());
		}
	}
}
