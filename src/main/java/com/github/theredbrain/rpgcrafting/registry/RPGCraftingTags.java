package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class RPGCraftingTags {

	public static final TagKey<Block> OPENS_RPG_CRAFTING_SCREEN_ON_INTERACTION = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("opens_rpg_crafting_screen_on_interaction"));
	public static final TagKey<Block> STASH_TAB_PROVIDER_BLOCKS_ENDER_CHEST = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("stash_tab_provider_blocks/ender_chest"));
	public static final TagKey<Block> STASH_TAB_PROVIDER_BLOCKS_REGULAR = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("stash_tab_provider_blocks/regular"));
	public static final TagKey<Block> FAKE_CAMPFIRE_SMOKE_SOURCES = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_campfire_smoke_sources"));
	public static final TagKey<Block> FAKE_SOUL_CAMPFIRE_SMOKE_SOURCES = TagKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_soul_campfire_smoke_sources"));

	public static void bootstrap() {
	}
}
