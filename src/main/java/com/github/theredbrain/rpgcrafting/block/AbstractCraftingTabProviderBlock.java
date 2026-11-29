package com.github.theredbrain.rpgcrafting.block;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

public abstract class AbstractCraftingTabProviderBlock extends Block implements TabProvider {
	protected final int openedTab;

	public AbstractCraftingTabProviderBlock(int openedTab, Properties settings) {
		super(settings);
		this.openedTab = openedTab;
	}

	@Override
	protected abstract MapCodec<? extends AbstractCraftingTabProviderBlock> codec();

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		player.openMenu(RPGCraftingHelper.supplyCraftingTabProviderBlockScreenHandlerFactoryFromBlockPos(state, world, pos, player, this.openedTab, RPGCrafting.SERVER_CONFIG.isolate_crafting_tabs_from_blocks.get()));
//		player.sendMessage(Text.translatable("gui.crafting_bench.no_crafting_root_block_nearby"), true);
		return InteractionResult.CONSUME;
//        player.incrementStat(Stats.INTERACT_WITH_CRAFTING_TABLE); // TODO stats
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}

	public int getOpenedTab() {
		return this.openedTab;
	}

}
