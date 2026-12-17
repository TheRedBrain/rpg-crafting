package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

public class OpenHandCraftingScreenPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<OpenHandCraftingScreenPacket> {

	@Override
	public void receive(OpenHandCraftingScreenPacket payload, ServerPlayNetworking.Context context) {
		if (RPGCraftingHelper.tryOpenHandCraftingMenu(context.player().level(), context.player()) == InteractionResult.FAIL) {
			context.player().sendSystemMessage(Component.translatable("hud.message.hand_crafting_level_too_low"));
		}
	}
}
