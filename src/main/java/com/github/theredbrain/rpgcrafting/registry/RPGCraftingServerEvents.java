package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.component.type.OpensRPGCraftingScreenComponent;
import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class RPGCraftingServerEvents {

	public static void initializeServerEvents() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (!player.isSpectator()) {
				ItemStack usedItemStack = player.getItemInHand(hand);
				OpensRPGCraftingScreenComponent opensRPGCraftingScreenComponent = usedItemStack.get(RPGCraftingDataComponents.OPENS_RPG_CRAFTING_SCREEN_COMPONENT);
				if (opensRPGCraftingScreenComponent != null && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
					return RPGCraftingHelper.tryOpenRPGCraftingScreenMenuFromItem(serverLevel, serverPlayer, opensRPGCraftingScreenComponent.crafting_tab(), opensRPGCraftingScreenComponent.baseLevel());
				}
			}
			return InteractionResult.PASS;
		});
		UseBlockCallback.EVENT.register(((player, level, hand, hitResult) -> {
			if (!player.isSpectator() && !player.isSecondaryUseActive()) {
				BlockState blockState = level.getBlockState(hitResult.getBlockPos());
				if (blockState.is(RPGCraftingTags.OPENS_RPG_CRAFTING_SCREEN_ON_INTERACTION)) {
					if (RPGCraftingHelper.isRPGCraftingCategoryProviderBlockActive(level, blockState)) {
						if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
							return RPGCraftingHelper.tryOpenRPGCraftingScreenMenuFromBlockPos(blockState, serverLevel, hitResult.getBlockPos(), serverPlayer);
						}
						return InteractionResult.SUCCESS;
					} else {
						RPGCraftingHelper.onInteractionWithInactiveRPGCraftingCategoryProviderBlock(player, level, blockState);
						return InteractionResult.SUCCESS;
					}
				}
			}
			return InteractionResult.PASS;
		}));
	}
}
