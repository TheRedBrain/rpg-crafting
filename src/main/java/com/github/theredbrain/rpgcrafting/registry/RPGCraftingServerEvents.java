package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.component.type.OpensRPGCraftingScreenComponent;
import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

public class RPGCraftingServerEvents {

	public static void initializeServerEvents() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (!player.isSpectator()) {
				ItemStack usedItemStack = player.getItemInHand(hand);
				OpensRPGCraftingScreenComponent opensRPGCraftingScreenComponent = usedItemStack.get(RPGCraftingDataComponents.OPENS_RPG_CRAFTING_SCREEN_COMPONENT);
				if (opensRPGCraftingScreenComponent != null) {
					player.openMenu(RPGCraftingHelper.supplyRPGCraftingScreenHandlerFactoryFromItem(level, player, opensRPGCraftingScreenComponent.crafting_tab()));
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.PASS;
		});
	}
}
