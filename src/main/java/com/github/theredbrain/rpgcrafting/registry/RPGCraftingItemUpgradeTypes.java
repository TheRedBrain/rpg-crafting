package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.ApplyComponentsType;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.ChangeBaseItemType;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.ConsumeType;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.LootItemFunctionsType;
import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.NoChangesType;
import net.minecraft.core.Registry;

public class RPGCraftingItemUpgradeTypes {

	public static void init() {
		Registry.register(RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY, RPGCrafting.identifier("apply_components"), ApplyComponentsType.MAP_CODEC);
		Registry.register(RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY, RPGCrafting.identifier("change_base_item"), ChangeBaseItemType.MAP_CODEC);
		Registry.register(RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY, RPGCrafting.identifier("consume"), ConsumeType.MAP_CODEC);
		Registry.register(RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY, RPGCrafting.identifier("loot_item_functions"), LootItemFunctionsType.MAP_CODEC);
		Registry.register(RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY, RPGCrafting.identifier("no_changes"), NoChangesType.MAP_CODEC);
	}

}
