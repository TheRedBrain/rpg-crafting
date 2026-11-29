package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;

public class OpenHandCraftingScreenPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<OpenHandCraftingScreenPacket> {

	@Override
	public void receive(OpenHandCraftingScreenPacket payload, ServerPlayNetworking.Context context) {
		context.player().openMenu(new SimpleMenuProvider((syncId, inventory, player) -> new HandCraftingScreenHandler(syncId, inventory), Component.translatable("gui.hand_crafting.title")));
	}
}
