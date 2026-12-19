package com.github.theredbrain.rpgcrafting.entity.player;

import com.github.theredbrain.rpgcrafting.world.inventory.StashContainer;

public interface DuckPlayerMixin {

	StashContainer rpgcrafting$getStashContainer();

	void rpgcrafting$setStashContainer(StashContainer stashContainer);
}
