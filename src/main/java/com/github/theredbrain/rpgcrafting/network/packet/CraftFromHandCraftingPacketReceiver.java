package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import com.github.theredbrain.rpgcrafting.util.RPGCraftingHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;

public class CraftFromHandCraftingPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<CraftFromHandCraftingPacket> {
	@Override
	public void receive(CraftFromHandCraftingPacket payload, ServerPlayNetworking.Context context) {

		ResourceKey<Recipe<?>> recipeResourceKey = payload.recipeIdentifier();

		ServerPlayer player = context.player();

		AbstractContainerMenu screenHandler = player.containerMenu;

		Optional<RecipeHolder<?>> rpgCraftingRecipeEntryOptional = player.level().recipeAccess().byKey(recipeResourceKey);

		if (rpgCraftingRecipeEntryOptional.isPresent() && screenHandler instanceof HandCraftingScreenHandler handCraftingScreenHandler) {
			if (rpgCraftingRecipeEntryOptional.get().value() instanceof RPGCraftingRecipe rpgCraftingRecipe) {
				if (handCraftingScreenHandler.getHandCraftingLevel() < rpgCraftingRecipe.level) {
					player.sendSystemMessage(Component.translatable("hud.message.hand_crafting_level_too_low"));
				}
				if (rpgCraftingRecipe.matches(handCraftingScreenHandler.getCraftingInputInventory(), context.player().level())) {

					int playerHotbarSize = RPGCrafting.getActiveHotbarSize(player);

					int playerInventorySize = RPGCrafting.getActiveInventorySize(player);

					boolean bl = true;

					ItemStack craftingResult = rpgCraftingRecipe.result.create().copy();

					Optional<RPGCraftingRecipe.RPGUpgradedItemStack> optionalRPGUpgradedItemStack = rpgCraftingRecipe.upgradedItemStack;
					if (optionalRPGUpgradedItemStack.isPresent() && RPGCraftingRecipe.checkItemStackIngredient(optionalRPGUpgradedItemStack.get().rpgItemStackIngredient(), handCraftingScreenHandler.getUpgradedItemInventory().getItem(0))) {
						if (optionalRPGUpgradedItemStack.get().upgradeType().isPresent() && optionalRPGUpgradedItemStack.get().upgradeType().get() == RPGCraftingRecipe.UpgradeType.COPY_COMPONENTS) {
							ItemStack itemStack = optionalRPGUpgradedItemStack.get().rpgItemStackIngredient().itemStack().create().transmuteCopy(craftingResult.getItem(), craftingResult.getCount());
							itemStack.applyComponents(rpgCraftingRecipe.result.create().getComponentsPatch());
							craftingResult = itemStack;
						}
					}

					for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : rpgCraftingRecipe.rpgItemStackIngredients) {

						if (!itemStackIngredient.isConsumed()) {
							continue;
						}

						int itemStackIngredientCount = itemStackIngredient.itemStack().create().getCount();

						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
								handCraftingScreenHandler.getPlayerInventory(),
								handCraftingScreenHandler.getPlayerInventory(),
								playerHotbarSize,
								0,
								itemStackIngredient,
								itemStackIngredientCount
						);
						if (itemStackIngredientCount <= 0) {
							continue;
						}

						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
								handCraftingScreenHandler.getPlayerInventory(),
								handCraftingScreenHandler.getPlayerInventory(),
								playerInventorySize,
								9,
								itemStackIngredient,
								itemStackIngredientCount
						);
						if (itemStackIngredientCount <= 0) {
							bl = false;
							break;
						}
					}
					if (bl) {

						for (RPGCraftingRecipe.RPGIngredient rpgIngredient : rpgCraftingRecipe.rpgIngredients) {

							if (!rpgIngredient.isConsumed()) {
								continue;
							}

							boolean bl1;

							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
									handCraftingScreenHandler.getPlayerInventory(),
									handCraftingScreenHandler.getPlayerInventory(),
									playerHotbarSize,
									0,
									rpgIngredient
							);
							if (bl1) {
								continue;
							}

							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
									handCraftingScreenHandler.getPlayerInventory(),
									handCraftingScreenHandler.getPlayerInventory(),
									playerInventorySize,
									9,
									rpgIngredient
							);
							if (!bl1) {
								bl = false;
								break;
							}
						}
					}
					if (bl) {
						player.getInventory().placeItemBackInInventory(craftingResult);
					}
				} else {
					player.sendSystemMessage(Component.translatable("hud.message.not_all_crafting_ingredients_were_found"));
				}
//				handCraftingScreenHandler.populateRecipeLists();
				handCraftingScreenHandler.setShouldScreenCalculateCraftingStatus(1);
			}
		}
	}
}