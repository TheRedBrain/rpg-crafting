package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashEnderChestTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;

public class RPGCraftingStashTabs {

	public static ResourceKey<RPGStashTab> ENDER_CHEST_TAB_RESOURCE_KEY = ResourceKey.create(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY, RPGCrafting.identifier("ender_chest_tab"));

	public static void init() {
		Registry.register(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY, ENDER_CHEST_TAB_RESOURCE_KEY, new RPGStashEnderChestTab(
				new RPGStashTab.Display(
						new ItemStackTemplate(Items.ENDER_CHEST),
						new RPGCraftingBenchTab.Display.Label(
								"Ender Chest",
								List.of(),
								true
						),
						new RPGCraftingBenchTab.Display.Label(
								"Ender Chest",
								List.of(),
								true
						),
						RPGCrafting.identifier(""),
						RPGCrafting.identifier("")
				),
				Optional.of(RPGCrafting.HAND_CRAFTING_LEVEL_KEY),
				TagKey.create(Registries.BLOCK, RPGCrafting.identifier("stash_tab_provider_blocks/ender_chest"))
		));
	}

}
