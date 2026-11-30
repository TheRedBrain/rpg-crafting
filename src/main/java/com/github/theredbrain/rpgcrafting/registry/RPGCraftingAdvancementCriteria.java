package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.advancement.criterion.InteractWithRPGCraftingStationCriterion;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class RPGCraftingAdvancementCriteria {

	static {
		RPGCrafting.INTERACTED_WITH_RPG_CRAFTING_STATION = Registry.register(BuiltInRegistries.TRIGGER_TYPES, "rpgcrafting:interacted_with_rpg_crafting_station", new InteractWithRPGCraftingStationCriterion());
	}

	public static void init() {
	}
}
