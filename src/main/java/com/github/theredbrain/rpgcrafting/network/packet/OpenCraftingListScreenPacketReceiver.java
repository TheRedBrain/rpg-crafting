package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.screen.RecipeListScreenHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;

public class OpenCraftingListScreenPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<OpenCraftingListScreenPacket> {

	@Override
	public void receive(OpenCraftingListScreenPacket payload, ServerPlayNetworking.Context context) {
		context.player().openMenu(new SimpleMenuProvider((syncId, inventory, player) -> new RecipeListScreenHandler(syncId, inventory), Component.translatable("gui.crafting_list.title")));
	}
}
