package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.data.RPGCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class RPGCraftingRegistries {

	public static final ResourceKey<Registry<RPGStashTab>> RPG_STASH_TAB_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("rogue_loot_table_entry_component_type"));
	public static final ResourceKey<Registry<RPGCraftingCategory>> RPG_CRAFTING_CATEGORY_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("rpg_crafting_category"));

	public static Registry<RPGStashTab> RPG_STASH_TAB_REGISTRY = FabricRegistryBuilder.create(RPG_STASH_TAB_REGISTRY_KEY).buildAndRegister();

	public static void init() {
		DynamicRegistries.registerSynced(RPG_CRAFTING_CATEGORY_REGISTRY_KEY, RPGCraftingCategory.CODEC);
	}
}
