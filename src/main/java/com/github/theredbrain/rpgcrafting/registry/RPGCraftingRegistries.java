package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.data.RPGCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.ItemUpgradeType;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class RPGCraftingRegistries {

	public static final ResourceKey<Registry<MapCodec<? extends ItemUpgradeType>>> RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("rpg_crafting_item_upgrade_type"));
	public static final ResourceKey<Registry<RPGStashTab>> RPG_STASH_TAB_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("rpg_stash_tab"));
	public static final ResourceKey<Registry<RPGCraftingCategory>> RPG_CRAFTING_CATEGORY_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("rpg_crafting_category"));

	public static Registry<RPGStashTab> RPG_STASH_TAB_REGISTRY = FabricRegistryBuilder.create(RPG_STASH_TAB_REGISTRY_KEY).buildAndRegister();
	public static Registry<MapCodec<? extends ItemUpgradeType>> RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY = FabricRegistryBuilder.create(RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY_KEY).buildAndRegister();

	public static void init() {
		DynamicRegistries.registerSynced(RPG_CRAFTING_CATEGORY_REGISTRY_KEY, RPGCraftingCategory.CODEC);
	}
}
