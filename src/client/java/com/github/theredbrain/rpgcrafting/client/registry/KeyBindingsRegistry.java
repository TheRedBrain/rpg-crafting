package com.github.theredbrain.rpgcrafting.client.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.client.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class KeyBindingsRegistry {

	public static KeyMapping.Category RPG_CRAFTING;
	public static KeyMapping openHandCraftingScreen;
	public static KeyMapping openCraftingListScreen;
	public static boolean openHandCraftingScreenBoolean;
	public static boolean openCraftingListScreenBoolean;

	public static void registerKeyBindings() {
		RPG_CRAFTING = KeyMapping.Category.register(RPGCrafting.identifier("rpg_crafting"));

		KeyBindingsRegistry.openCraftingListScreen = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.rpgcrafting.craftingListScreen",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_J,
				RPG_CRAFTING
		));
		KeyBindingsRegistry.openHandCraftingScreen = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.rpgcrafting.handCraftingScreen",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_C,
				RPG_CRAFTING
		));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (KeyBindingsRegistry.openCraftingListScreen.consumeClick()) {
				if (!openCraftingListScreenBoolean) {
					if (RPGCraftingConfigs.SERVER_CONFIG.is_rpg_recipe_list_screen_hotkey_enabled.get()) {
						RPGCraftingClient.openCraftingListScreen(client);
					} else if (client.player != null) {
						client.player.sendSystemMessage(Component.translatable("gui.rpg_recipe_list.hotkey_disabled_by_server"));
					}
				}
				openCraftingListScreenBoolean = true;
			} else if (openCraftingListScreenBoolean) {
				openCraftingListScreenBoolean = false;
			}
			if (KeyBindingsRegistry.openHandCraftingScreen.consumeClick()) {
				if (!openHandCraftingScreenBoolean) {
					if (RPGCraftingConfigs.SERVER_CONFIG.is_hand_crafting_screen_hotkey_enabled.get()) {
						RPGCraftingClient.openHandCraftingScreen(client);
					} else if (client.player != null) {
						client.player.sendSystemMessage(Component.translatable("gui.hand_crafting.hotkey_disabled_by_server"));
					}
				}
				openHandCraftingScreenBoolean = true;
			} else if (openHandCraftingScreenBoolean) {
				openHandCraftingScreenBoolean = false;
			}
		});
	}
}
