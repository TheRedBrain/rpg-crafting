package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.component.type.OpensRPGCraftingScreenComponent;
import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.item.ItemStack;

public class ServerEventRegistry {

	public static void initializeServerEvents() {
		UseItemCallback.EVENT.register((player, world, hand) -> {
			if (!world.isClientSide()) {
				ItemStack usedItemStack = player.getItemInHand(hand);
				OpensRPGCraftingScreenComponent opensRPGCraftingScreenComponent = usedItemStack.get(DataComponentRegistry.OPENS_RPG_CRAFTING_SCREEN_COMPONENT);
				if (opensRPGCraftingScreenComponent != null) {
					player.openMenu(RPGCraftingHelper.supplyRPGCraftingScreenHandlerFactoryFromItem(world, player, opensRPGCraftingScreenComponent.crafting_tab()));
					return TypedActionResult.success(usedItemStack, true);
				}
			}
			return TypedActionResult.pass(ItemStack.EMPTY);
		});
	}
}
