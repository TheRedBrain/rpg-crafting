package com.github.theredbrain.rpgcrafting.entity.player;

import com.github.theredbrain.rpgcrafting.world.inventory.StashContainer;

public interface DuckPlayerEntityMixin {

	int rpgcrafting$getHandCraftingLevel();

	int rpgcrafting$getCraftingTab1Level();

	int rpgcrafting$getCraftingTab2Level();

	int rpgcrafting$getCraftingTab3Level();

	int rpgcrafting$getCraftingTab4Level();

	StashContainer rpgcrafting$getStashInventory();

	void rpgcrafting$setStashInventory(StashContainer stashContainer);
}
