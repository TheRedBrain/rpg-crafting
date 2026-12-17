package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.RPGCraftingMenu;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class UpdateRPGCraftingBenchSlotsPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<UpdateRPGCraftingBenchSlotsPacket> {
	@Override
	public void receive(UpdateRPGCraftingBenchSlotsPacket payload, ServerPlayNetworking.Context context) {
		if (context.player().containerMenu instanceof RPGCraftingMenu rpgCraftingMenu) {
			rpgCraftingMenu.updateSlots(context.player(), payload.stashTabIndex(), payload.upgradedItemSlot(), false);
		}
	}
}
