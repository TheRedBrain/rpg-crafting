package com.github.theredbrain.rpgcrafting.block;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface TabProvider {
	default boolean isActive(Level world, BlockState blockState) {
		return true;
	}
}
