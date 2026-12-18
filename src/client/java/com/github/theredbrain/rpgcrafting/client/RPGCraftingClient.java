package com.github.theredbrain.rpgcrafting.client;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.client.compat.InventorySizeAttributesClientCompat;
import com.github.theredbrain.rpgcrafting.client.gui.screen.ingame.HandCraftingScreen;
import com.github.theredbrain.rpgcrafting.client.gui.screen.ingame.RPGCraftingScreen;
import com.github.theredbrain.rpgcrafting.client.gui.screen.ingame.RecipeListScreen;
import com.github.theredbrain.rpgcrafting.network.packet.OpenCraftingListScreenPacket;
import com.github.theredbrain.rpgcrafting.network.packet.OpenHandCraftingScreenPacket;
import com.github.theredbrain.rpgcrafting.client.registry.KeyBindingsRegistry;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;

public class RPGCraftingClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		KeyBindingsRegistry.registerKeyBindings();
		MenuScreens.register(RPGCraftingMenuTypes.CRAFTING_BENCH_BLOCK_SCREEN_HANDLER, RPGCraftingScreen::new);
		MenuScreens.register(RPGCraftingMenuTypes.CRAFTING_LIST_SCREEN_HANDLER, RecipeListScreen::new);
		MenuScreens.register(RPGCraftingMenuTypes.HAND_CRAFTING_SCREEN_HANDLER, HandCraftingScreen::new);
	}

	public static boolean showInactiveInventorySlots() {
		return RPGCrafting.isInventorySizeAttributesLoaded ? InventorySizeAttributesClientCompat.showInactiveInventorySlots() : true;
	}

	public static void openCraftingListScreen(Minecraft client) {
		if (client.player != null) {
			ClientPlayNetworking.send(new OpenCraftingListScreenPacket());
		}
	}

	public static void openHandCraftingScreen(Minecraft client) {
		if (client.player != null) {
			ClientPlayNetworking.send(new OpenHandCraftingScreenPacket());
		}
	}
}