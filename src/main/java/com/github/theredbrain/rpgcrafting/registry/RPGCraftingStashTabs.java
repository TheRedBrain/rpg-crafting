package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.CommonDataStructures;
import com.github.theredbrain.rpgcrafting.data.RPGStashEnderChestTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashRegularTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;

public class RPGCraftingStashTabs {

	public static ResourceKey<RPGStashTab> ENDER_CHEST_TAB_RESOURCE_KEY = ResourceKey.create(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY, RPGCrafting.identifier("ender_chest_tab"));
	public static ResourceKey<RPGStashTab> STASH_TAB_RESOURCE_KEY = ResourceKey.create(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY, RPGCrafting.identifier("stash_tab"));

	public static void init() {
		Registry.register(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY, ENDER_CHEST_TAB_RESOURCE_KEY, new RPGStashEnderChestTab(
				new RPGStashTab.Display(
						new ItemStackTemplate(Items.ENDER_CHEST),
						new CommonDataStructures.Label(
								"Ender Chest",
								List.of(),
								true
						),
						new CommonDataStructures.Label(
								"Ender Chest",
								List.of(),
								true
						),
						RPGCrafting.identifier("textures/gui/container/rpg_crafting/default_stash_background.png")
				),
				Optional.empty(),
				RPGCraftingTags.STASH_TAB_PROVIDER_BLOCKS_ENDER_CHEST
		));
		Registry.register(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY, STASH_TAB_RESOURCE_KEY, new RPGStashRegularTab(
				new RPGStashTab.Display(
						new ItemStackTemplate(RPGCraftingBlocks.STORAGE_AREA_0_PROVIDER_BLOCK.asItem()),
						new CommonDataStructures.Label(
								"Stash",
								List.of(),
								true
						),
						new CommonDataStructures.Label(
								"Stash",
								List.of(),
								true
						),
						RPGCrafting.identifier("textures/gui/container/rpg_crafting/default_stash_background.png")
				),
				Optional.empty(),
				RPGCraftingTags.STASH_TAB_PROVIDER_BLOCKS_REGULAR
		));
	}

}
