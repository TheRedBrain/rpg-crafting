package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class RPGCraftingTags {

	public static TagKey<Block> OPENS_RPG_CRAFTING_SCREEN_ON_INTERACTION = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("opens_rpg_crafting_screen_on_interaction"));

	public static void bootstrap() {}
}
