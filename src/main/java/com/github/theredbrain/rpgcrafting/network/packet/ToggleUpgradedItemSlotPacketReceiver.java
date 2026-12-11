package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ToggleUpgradedItemSlotPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<ToggleUpgradedItemSlotPacket> {
	@Override
	public void receive(ToggleUpgradedItemSlotPacket payload, ServerPlayNetworking.Context context) {
		if (context.player().containerMenu instanceof CraftingBenchBlockScreenHandler craftingBenchBlockScreenHandler) {
			craftingBenchBlockScreenHandler.toggleUpgradedItemContainer(context.player(), payload.enableSlot());
		}
	}
}
