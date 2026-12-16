package com.github.theredbrain.rpgcrafting.entity.player;

import com.github.theredbrain.rpgcrafting.world.inventory.StashContainer;

public interface DuckPlayerMixin {

	int rpgcrafting$getHandCraftingLevel();

	StashContainer rpgcrafting$getStashContainer();

	void rpgcrafting$setStashContainer(StashContainer stashContainer);
}
