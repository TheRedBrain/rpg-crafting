package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class RPGCraftingAttributes {

	public static ResourceKey<Attribute> HAND_CRAFTING_LEVEL_KEY = ResourceKey.create(Registries.ATTRIBUTE, RPGCrafting.identifier("hand_crafting_level"));
	public static Holder<Attribute> HAND_CRAFTING_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_1_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_2_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_3_LEVEL;
	public static Holder<Attribute> CRAFTING_TAB_4_LEVEL;

}
