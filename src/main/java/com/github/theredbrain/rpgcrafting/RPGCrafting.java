package com.github.theredbrain.rpgcrafting;

import com.github.theredbrain.rpgcrafting.advancement.criterion.InteractWithRPGCraftingStationCriterion;
import com.github.theredbrain.rpgcrafting.compatibility.InventorySizeAttributesCompat;
import com.github.theredbrain.rpgcrafting.config.ServerConfig;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingAdvancementCriteria;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingBlocks;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataComponents;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingItemGroups;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingServerEvents;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingServerPackets;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingStashTabs;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingTags;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RPGCrafting implements ModInitializer {
	public static final String MOD_ID = "rpgcrafting";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ServerConfig SERVER_CONFIG;

	public static ResourceKey<Attribute> HAND_CRAFTING_LEVEL_KEY = ResourceKey.create(Registries.ATTRIBUTE, identifier("hand_crafting_level"));
	public static Holder<Attribute> HAND_CRAFTING_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_1_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_2_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_3_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_4_LEVEL;

	public static InteractWithRPGCraftingStationCriterion INTERACTED_WITH_RPG_CRAFTING_STATION;

	public static final boolean isInventorySizeAttributesLoaded = FabricLoader.getInstance().isModLoaded("inventorysizeattributes");

	public static int getActiveInventorySize(Player player) {
		return isInventorySizeAttributesLoaded ? InventorySizeAttributesCompat.getActiveInventorySize(player) : 27;
	}

	public static int getActiveHotbarSize(Player player) {
		return isInventorySizeAttributesLoaded ? InventorySizeAttributesCompat.getActiveHotbarSize(player) : 9;
	}

	public enum CraftingLevelCalculation {
		ADDITION,
		BLOCKS_REQUIRED,
		HIGHER_VALUE;

		CraftingLevelCalculation() {
		}
	}

	@Override
	public void onInitialize() {
		LOGGER.info("Crafting was RPG-ified!");
		SERVER_CONFIG = ConfigApiJava.registerAndLoadConfig(ServerConfig::new, RegisterType.BOTH);

		// Registry
		RPGCraftingRegistries.init();
		RPGCraftingStashTabs.init();
		RPGCraftingAdvancementCriteria.init();
		RPGCraftingBlocks.init();
		RPGCraftingDataAttachments.bootstrap();
		RPGCraftingDataComponents.init();
		RPGCraftingItemGroups.init();
		RPGCraftingRecipeTypes.init();
		RPGCraftingMenuTypes.registerAll();
		RPGCraftingServerEvents.initializeServerEvents();
		RPGCraftingServerPackets.init();

		RPGCraftingTags.bootstrap();
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static void info(String message) {
		LOGGER.info("[" + MOD_ID + "] [info]: " + message);
	}

}