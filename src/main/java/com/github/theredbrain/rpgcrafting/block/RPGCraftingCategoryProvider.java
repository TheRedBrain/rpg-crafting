package com.github.theredbrain.rpgcrafting.block;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface RPGCraftingCategoryProvider {
	default boolean isActive(Level world, BlockState blockState) {
		return true;
	}

	default void onInteractionWhenInactive(Player player, Level world, BlockState blockState) {
	}
}
