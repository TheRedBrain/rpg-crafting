package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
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

public class CraftFromCraftingBenchPacketReceiver implements ServerPlayNetworking.PlayPayloadHandler<CraftFromCraftingBenchPacket> {
	@Override
	public void receive(CraftFromCraftingBenchPacket payload, ServerPlayNetworking.Context context) {

		ResourceKey<Recipe<?>> recipeResourceKey = payload.recipeIdentifier();

		ServerPlayer player = context.player();

		boolean useStorageInventory = RPGCraftingDataAttachments.getUseStashForCraftingDataAttachment(player);

		AbstractContainerMenu screenHandler = player.containerMenu;

		Optional<RecipeHolder<?>> rpgCraftingRecipeEntryOptional = player.level().recipeAccess().byKey(recipeResourceKey);

		if (rpgCraftingRecipeEntryOptional.isPresent() && screenHandler instanceof CraftingBenchBlockScreenHandler craftingBenchBlockScreenHandler) {
			if (rpgCraftingRecipeEntryOptional.get().value() instanceof RPGCraftingRecipe rpgCraftingRecipe) {
				if (rpgCraftingRecipe.matches(craftingBenchBlockScreenHandler.getCraftingInputInventory(), context.player().level())) {

					int playerHotbarSize = RPGCrafting.getActiveHotbarSize(player);

					int playerInventorySize = RPGCrafting.getActiveInventorySize(player);

//					int stash0InventorySize = useStorageInventory && craftingBenchBlockScreenHandler.isStorageArea0ProviderInReach() ? 6 : 0;
//
//					int stash1InventorySize = useStorageInventory && craftingBenchBlockScreenHandler.isStorageArea1ProviderInReach() ? 8 : 0;
//
//					int stash2InventorySize = useStorageInventory && craftingBenchBlockScreenHandler.isStorageArea2ProviderInReach() ? 12 : 0;
//
//					int stash3InventorySize = useStorageInventory && craftingBenchBlockScreenHandler.isStorageArea3ProviderInReach() ? 14 : 0;
//
//					int stash4InventorySize = useStorageInventory && craftingBenchBlockScreenHandler.isStorageArea4ProviderInReach() ? 21 : 0;

					boolean bl = true;

					ItemStack craftingResult = rpgCraftingRecipe.result.create().copy();

					Optional<RPGCraftingRecipe.RPGUpgradedItemStack> optionalRPGUpgradedItemStack = rpgCraftingRecipe.upgradedItemStack;
					if (optionalRPGUpgradedItemStack.isPresent() && RPGCraftingRecipe.checkItemStackIngredient(optionalRPGUpgradedItemStack.get().rpgItemStackIngredient(), craftingBenchBlockScreenHandler.getUpgradedItemInventory().getItem(0))) {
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

						// TODO play test which inventory normally contains the most crafting ingredients and should be checked first

						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
								craftingBenchBlockScreenHandler.getPlayerInventory(),
								craftingBenchBlockScreenHandler.getPlayerInventory(),
								playerHotbarSize,
								0,
								itemStackIngredient,
								itemStackIngredientCount
						);
						if (itemStackIngredientCount <= 0) {
							continue;
						}

						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
								craftingBenchBlockScreenHandler.getPlayerInventory(),
								craftingBenchBlockScreenHandler.getPlayerInventory(),
								playerInventorySize,
								9,
								itemStackIngredient,
								itemStackIngredientCount
						);
						if (itemStackIngredientCount <= 0) {
							continue;
						}

//						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
//								craftingBenchBlockScreenHandler.getPlayerInventory(),
//								craftingBenchBlockScreenHandler.getEnderChestInventory(),
//								stash0InventorySize,
//								0,
//								itemStackIngredient,
//								itemStackIngredientCount
//						);
//						if (itemStackIngredientCount <= 0) {
//							continue;
//						}
//
//						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
//								craftingBenchBlockScreenHandler.getPlayerInventory(),
//								craftingBenchBlockScreenHandler.getStashInventory(),
//								stash1InventorySize,
//								0,
//								itemStackIngredient,
//								itemStackIngredientCount
//						);
//						if (itemStackIngredientCount <= 0) {
//							continue;
//						}
//
//						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
//								craftingBenchBlockScreenHandler.getPlayerInventory(),
//								craftingBenchBlockScreenHandler.getStashInventory(),
//								stash2InventorySize,
//								8,
//								itemStackIngredient,
//								itemStackIngredientCount
//						);
//						if (itemStackIngredientCount <= 0) {
//							continue;
//						}
//
//						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
//								craftingBenchBlockScreenHandler.getPlayerInventory(),
//								craftingBenchBlockScreenHandler.getStashInventory(),
//								stash3InventorySize,
//								20,
//								itemStackIngredient,
//								itemStackIngredientCount
//						);
//						if (itemStackIngredientCount <= 0) {
//							continue;
//						}
//
//						itemStackIngredientCount = RPGCraftingHelper.removeItemStackIngredientFromInventory(
//								craftingBenchBlockScreenHandler.getPlayerInventory(),
//								craftingBenchBlockScreenHandler.getEnderChestInventory(),
//								stash4InventorySize,
//								6,
//								itemStackIngredient,
//								itemStackIngredientCount
//						);
//						if (itemStackIngredientCount <= 0) {
						if (itemStackIngredientCount > 0) {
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

							// TODO play test which inventory normally contains the most crafting ingredients and should be checked first

							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
									craftingBenchBlockScreenHandler.getPlayerInventory(),
									craftingBenchBlockScreenHandler.getPlayerInventory(),
									playerHotbarSize,
									0,
									rpgIngredient
							);
							if (bl1) {
								continue;
							}

							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
									craftingBenchBlockScreenHandler.getPlayerInventory(),
									craftingBenchBlockScreenHandler.getPlayerInventory(),
									playerInventorySize,
									9,
									rpgIngredient
							);
							if (bl1) {
								continue;
							}

//							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
//									craftingBenchBlockScreenHandler.getPlayerInventory(),
//									craftingBenchBlockScreenHandler.getEnderChestInventory(),
//									stash0InventorySize,
//									0,
//									rpgIngredient
//							);
//							if (bl1) {
//								continue;
//							}
//
//							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
//									craftingBenchBlockScreenHandler.getPlayerInventory(),
//									craftingBenchBlockScreenHandler.getStashInventory(),
//									stash1InventorySize,
//									0,
//									rpgIngredient
//							);
//							if (bl1) {
//								continue;
//							}
//
//							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
//									craftingBenchBlockScreenHandler.getPlayerInventory(),
//									craftingBenchBlockScreenHandler.getStashInventory(),
//									stash2InventorySize,
//									8,
//									rpgIngredient
//							);
//							if (bl1) {
//								continue;
//							}
//
//							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
//									craftingBenchBlockScreenHandler.getPlayerInventory(),
//									craftingBenchBlockScreenHandler.getStashInventory(),
//									stash3InventorySize,
//									20,
//									rpgIngredient
//							);
//							if (bl1) {
//								continue;
//							}
//
//							bl1 = RPGCraftingHelper.removeRPGIngredientFromInventory(
//									craftingBenchBlockScreenHandler.getPlayerInventory(),
//									craftingBenchBlockScreenHandler.getEnderChestInventory(),
//									stash4InventorySize,
//									6,
//									rpgIngredient
//							);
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
//				craftingBenchBlockScreenHandler.populateRecipeLists();
				craftingBenchBlockScreenHandler.setShouldScreenCalculateCraftingStatus(1);
			}
		}
	}
}