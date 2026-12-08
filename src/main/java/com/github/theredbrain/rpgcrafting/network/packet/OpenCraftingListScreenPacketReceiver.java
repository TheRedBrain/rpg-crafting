package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class OpenCraftingListScreenPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<OpenCraftingListScreenPacket> {
	@Override
	public void receive(OpenCraftingListScreenPacket payload, ServerPlayNetworking.Context context) {
		context.player().openMenu(RPGCraftingHelper.supplyRPGCraftingRecipeListMenu(context.player().level(), context.player()));
	}
}
