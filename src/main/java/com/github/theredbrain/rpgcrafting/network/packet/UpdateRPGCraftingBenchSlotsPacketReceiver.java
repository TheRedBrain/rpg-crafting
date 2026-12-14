package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockMenu;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class UpdateRPGCraftingBenchSlotsPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<UpdateRPGCraftingBenchSlotsPacket> {
	@Override
	public void receive(UpdateRPGCraftingBenchSlotsPacket payload, ServerPlayNetworking.Context context) {
		if (context.player().containerMenu instanceof CraftingBenchBlockMenu craftingBenchBlockMenu) {
			craftingBenchBlockMenu.updateSlots(context.player(), payload.stashTabIndex(), payload.enableUpgradedItemSlot(), false);
		}
	}
}
