package com.github.theredbrain.rpgcrafting;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingAdvancementCriteria;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingBlocks;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataComponents;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingItemGroups;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingItemUpgradeTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingServerEvents;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingServerPackets;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingStashTabs;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingTags;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RPGCrafting implements ModInitializer {
	public static final String MOD_ID = "rpgcrafting";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Crafting was RPG-ified!");

		// Registry
		RPGCraftingRegistries.init();
		RPGCraftingStashTabs.init();
		RPGCraftingAdvancementCriteria.init();
		RPGCraftingBlocks.init();
		RPGCraftingDataAttachments.bootstrap();
		RPGCraftingDataComponents.init();
		RPGCraftingItemGroups.init();
		RPGCraftingItemUpgradeTypes.init();
		RPGCraftingRecipeTypes.init();
		RPGCraftingMenuTypes.registerAll();
		RPGCraftingServerEvents.initializeServerEvents();
		RPGCraftingServerPackets.init();

		RPGCraftingConfigs.bootstrap();
		RPGCraftingTags.bootstrap();
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static void info(String message) {
		LOGGER.info("[" + MOD_ID + "] [info]: " + message);
	}

}