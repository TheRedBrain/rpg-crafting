package com.github.theredbrain.rpgcrafting.entity.player;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingAttributes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
import com.google.common.collect.HashMultimap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class PlayerHelper {

	public static HashMultimap<Holder<Attribute>, AttributeModifier> getNaturalAttributeModifiers() {
		HashMultimap<Holder<Attribute>, AttributeModifier> hashMultimap = HashMultimap.create();
		hashMultimap.put(RPGCraftingAttributes.HAND_CRAFTING_LEVEL, new AttributeModifier(RPGCrafting.identifier("natural_hand_crafting_level_modifier"), RPGCraftingConfigs.SERVER_CONFIG.naturalPlayerAttributeValues.natural_hand_crafting_level, AttributeModifier.Operation.ADD_VALUE));
		hashMultimap.put(RPGCraftingAttributes.CRAFTING_TAB_1_LEVEL, new AttributeModifier(RPGCrafting.identifier("natural_crafting_tab_1_level_modifier"), RPGCraftingConfigs.SERVER_CONFIG.naturalPlayerAttributeValues.natural_crafting_tab_1_level, AttributeModifier.Operation.ADD_VALUE));
		hashMultimap.put(RPGCraftingAttributes.CRAFTING_TAB_2_LEVEL, new AttributeModifier(RPGCrafting.identifier("natural_crafting_tab_2_level_modifier"), RPGCraftingConfigs.SERVER_CONFIG.naturalPlayerAttributeValues.natural_crafting_tab_2_level, AttributeModifier.Operation.ADD_VALUE));
		hashMultimap.put(RPGCraftingAttributes.CRAFTING_TAB_3_LEVEL, new AttributeModifier(RPGCrafting.identifier("natural_crafting_tab_3_level_modifier"), RPGCraftingConfigs.SERVER_CONFIG.naturalPlayerAttributeValues.natural_crafting_tab_3_level, AttributeModifier.Operation.ADD_VALUE));
		hashMultimap.put(RPGCraftingAttributes.CRAFTING_TAB_4_LEVEL, new AttributeModifier(RPGCrafting.identifier("natural_crafting_tab_4_level_modifier"), RPGCraftingConfigs.SERVER_CONFIG.naturalPlayerAttributeValues.natural_crafting_tab_4_level, AttributeModifier.Operation.ADD_VALUE));
		return hashMultimap;
	}
}
