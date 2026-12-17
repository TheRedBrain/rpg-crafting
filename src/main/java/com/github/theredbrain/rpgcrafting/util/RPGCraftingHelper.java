package com.github.theredbrain.rpgcrafting.util;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.block.TabProvider;
import com.github.theredbrain.rpgcrafting.config.ServerConfig;
import com.github.theredbrain.rpgcrafting.data.ActiveRPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipeListEntry;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockMenu;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.RecipeListScreenHandler;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class RPGCraftingHelper {

	public static boolean isTabProviderBlockActive(Level world, BlockState blockState) {
		if (blockState.getBlock() instanceof TabProvider tabProvider) {
			return tabProvider.isActive(world, blockState);
		}
		return true;
	}

	public static InteractionResult tryOpenRPGCraftingScreenMenuFromItem(ServerLevel serverLevel, ServerPlayer serverPlayer, Identifier craftingTab, int baseLevel) {
		Map<Identifier, Integer> craftingTabBaseLevels = new HashMap<>();
		craftingTabBaseLevels.put(craftingTab, baseLevel);
		MenuProvider menuProvider = supplyRPGCraftingMenuProvider(serverLevel, serverPlayer, craftingTab, craftingTabBaseLevels, new HashSet<>(), true);
		if (menuProvider != null) {
			serverPlayer.openMenu(menuProvider);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	public static InteractionResult tryOpenRPGCraftingScreenMenuFromBlockPos(BlockState state, ServerLevel serverLevel, BlockPos pos, ServerPlayer serverPlayer) {

		ServerConfig serverConfig = RPGCrafting.SERVER_CONFIG;
		boolean isolated = serverConfig.isolate_crafting_tabs_from_blocks.get();
		int crafting_root_block_reach_radius = serverConfig.crafting_bench_block_reach_radius.get();

		Identifier initialTab = null;

		Set<Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab>> rpgCraftingBenchTabEntrySet = RPGCraftingBenchTab.getRPGCraftingBenchTabEntrySet(serverLevel.registryAccess());

		for (Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab> entry : rpgCraftingBenchTabEntrySet) {
			if (state.is(entry.getValue().tabProviderBlocks())) {
				initialTab = entry.getKey().identifier();
				break;
			}
		}

		Set<Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab>> rpgStashTabEntrySet = RPGStashTab.getRPGStashTabEntrySet(serverLevel.registryAccess());

		for (Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab> entry : rpgStashTabEntrySet) {
			if (state.is(entry.getValue().getTabProviderBlocks())) {
				initialTab = RPGCraftingBenchTab.STASH_TAB_IDENTIFIER;
				break;
			}
		}

		if (initialTab == null) {
			return InteractionResult.PASS;
		}

		Map<Identifier, Integer> craftingTabBaseLevels = new HashMap<>();
		Set<Identifier> detectedCraftingTabs = new HashSet<>();
		Set<Identifier> detectedStashTabs = new HashSet<>();
		Map<Identifier, Set<String>> detectedCraftingTabLevelProviders = new HashMap<>();

		int posX = pos.getX();
		int posY = pos.getY();
		int posZ = pos.getZ();
		BlockState blockState;

		for (int i = -crafting_root_block_reach_radius; i <= crafting_root_block_reach_radius; i++) {
			for (int j = -crafting_root_block_reach_radius; j <= crafting_root_block_reach_radius; j++) {
				for (int k = -crafting_root_block_reach_radius; k <= crafting_root_block_reach_radius; k++) {
					blockState = serverLevel.getBlockState(new BlockPos(posX + i, posY + j, posZ + k));
					if (blockState.isAir()) {
						continue;
					}
					if (!isTabProviderBlockActive(serverLevel, blockState)) {
						continue;
					}

					for (Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab> entry : rpgCraftingBenchTabEntrySet) {
						Identifier identifier = entry.getKey().identifier();
						if (isolated && !initialTab.equals(identifier)) {
							continue;
						}

						if (blockState.is(entry.getValue().tabProviderBlocks())) {
							detectedCraftingTabs.add(identifier);
						}

						if (blockState.is(entry.getValue().levelProviderBlocks())) {
							Set<String> set = new HashSet<>(detectedCraftingTabLevelProviders.getOrDefault(entry.getKey().identifier(), new HashSet<>()));
							set.add(blockState.getBlock().getDescriptionId());
							detectedCraftingTabLevelProviders.put(identifier, set);
						}
					}

					for (Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab> entry : rpgStashTabEntrySet) {
						Identifier identifier = entry.getKey().identifier();
						if (isolated && !initialTab.equals(RPGCraftingBenchTab.STASH_TAB_IDENTIFIER)) {
							continue;
						}
						if (blockState.is(entry.getValue().getTabProviderBlocks())) {
							detectedStashTabs.add(identifier);
						}
					}
				}
			}
		}

		detectedCraftingTabs.forEach((identifier -> {
			craftingTabBaseLevels.put(identifier, detectedCraftingTabLevelProviders.getOrDefault(identifier, new HashSet<>()).size());
		}));

		MenuProvider menuProvider = supplyRPGCraftingMenuProvider(serverLevel, serverPlayer, initialTab, craftingTabBaseLevels, detectedStashTabs, isolated);
		if (menuProvider != null) {
			serverPlayer.openMenu(menuProvider);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Nullable
	public static MenuProvider supplyRPGCraftingMenuProvider(ServerLevel serverLevel, ServerPlayer serverPlayer, Identifier craftingTab, Map<Identifier, Integer> craftingTabBaseLevels, Set<Identifier> detectedStashTabs, boolean isolated) {

		if (!craftingTab.equals(RPGCraftingBenchTab.STASH_TAB_IDENTIFIER)) {
			RPGCraftingBenchTab currentRPGCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), craftingTab);
			if (currentRPGCraftingBenchTab == null) {
				return null;
			}
		}

		Map<Identifier, CraftingBenchBlockMenu.ActiveCraftingTabData> activeCraftingTabDataMap = new HashMap<>();
		Map<Identifier, CraftingBenchBlockMenu.ActiveStashTabData> activeStashTabDataMap = new HashMap<>();
		Map<Identifier, ArrayList<VisibleRPGCraftingRecipe>> standardVisibleRPGCraftingRecipeLists = new HashMap<>();
		Map<Identifier, ArrayList<VisibleRPGCraftingRecipe>> specialVisibleRPGCraftingRecipeLists = new HashMap<>();

		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = serverLevel.recipeAccess().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();

		for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newRecipeEntryList) {
			Optional<RPGCraftingRecipe.RPGRecipeCategory> optionalRPGRecipeCategory = recipeEntry.value().recipeCategory;
			if (optionalRPGRecipeCategory.isEmpty()) {
				continue;
			}

			RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), optionalRPGRecipeCategory.get().identifier());
			if (rpgCraftingBenchTab == null) {
				continue;
			}

			if (!craftingTabBaseLevels.containsKey(optionalRPGRecipeCategory.get().identifier())) {
				continue;
			}

			if (serverPlayer.getRecipeBook().contains(recipeEntry.id()) || !recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_crafting_screens.get()) {

				if (optionalRPGRecipeCategory.get().isSpecial()) {
					ArrayList<VisibleRPGCraftingRecipe> list = new ArrayList<>(specialVisibleRPGCraftingRecipeLists.getOrDefault(optionalRPGRecipeCategory.get().identifier(), new ArrayList<>()));
					list.add(new VisibleRPGCraftingRecipe(
							recipeEntry.id(),
							recipeEntry.value().result,
							recipeEntry.value().upgradedItemStack,
							new ArrayList<>(recipeEntry.value().rpgItemStackIngredients),
							new ArrayList<>(recipeEntry.value().rpgIngredients),
							recipeEntry.value().level
					));
					specialVisibleRPGCraftingRecipeLists.put(optionalRPGRecipeCategory.get().identifier(), list);
				} else {
					ArrayList<VisibleRPGCraftingRecipe> list = new ArrayList<>(standardVisibleRPGCraftingRecipeLists.getOrDefault(optionalRPGRecipeCategory.get().identifier(), new ArrayList<>()));
					list.add(new VisibleRPGCraftingRecipe(
							recipeEntry.id(),
							recipeEntry.value().result,
							recipeEntry.value().upgradedItemStack,
							new ArrayList<>(recipeEntry.value().rpgItemStackIngredients),
							new ArrayList<>(recipeEntry.value().rpgIngredients),
							recipeEntry.value().level
					));
					standardVisibleRPGCraftingRecipeLists.put(optionalRPGRecipeCategory.get().identifier(), list);
				}
			}
		}

		craftingTabBaseLevels.forEach(((identifier, integer) -> {

			RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), identifier);
			if (rpgCraftingBenchTab != null) {

				double attributeValue = 0.0;
				if (rpgCraftingBenchTab.tabLevelAttribute().isPresent()) {
					Optional<Holder.Reference<Attribute>> optionalAttributeHolder = BuiltInRegistries.ATTRIBUTE.get(rpgCraftingBenchTab.tabLevelAttribute().get());
					if (optionalAttributeHolder.isPresent()) {
						attributeValue = serverPlayer.getAttributeValue(optionalAttributeHolder.get());
					}
				}
				// TODO Crafting Level Calculation Types
				int actualTabLevel = (int) (integer + Math.floor(attributeValue));

//				int craftingTab1AttributeLevel = ((DuckPlayerEntityMixin) player).rpgcrafting$getCraftingTab1Level();
//				int craftingTab2AttributeLevel = ((DuckPlayerEntityMixin) player).rpgcrafting$getCraftingTab2Level();
//				int craftingTab3AttributeLevel = ((DuckPlayerEntityMixin) player).rpgcrafting$getCraftingTab3Level();
//				int craftingTab4AttributeLevel = ((DuckPlayerEntityMixin) player).rpgcrafting$getCraftingTab4Level();
//
//				if (serverConfig.crafting_bench_level_calculation.get() == RPGCrafting.CraftingLevelCalculation.ADDITION) {
//					tabLevels[0] = !isolated || initialTab == 1 ? craftingTab1LevelProviders.size() + craftingTab1AttributeLevel : 0;
//					tabLevels[1] = !isolated || initialTab == 2 ? craftingTab2LevelProviders.size() + craftingTab2AttributeLevel : 0;
//					tabLevels[2] = !isolated || initialTab == 3 ? craftingTab3LevelProviders.size() + craftingTab3AttributeLevel : 0;
//					tabLevels[3] = !isolated || initialTab == 4 ? craftingTab4LevelProviders.size() + craftingTab4AttributeLevel : 0;
//				} else if (serverConfig.crafting_bench_level_calculation.get() == RPGCrafting.CraftingLevelCalculation.BLOCKS_REQUIRED) {
//					tabLevels[0] = !isolated || initialTab == 1 ? (int) Math.clamp(craftingTab1AttributeLevel, 0.0, craftingTab1LevelProviders.size()) : 0;
//					tabLevels[1] = !isolated || initialTab == 2 ? (int) Math.clamp(craftingTab2AttributeLevel, 0.0, craftingTab2LevelProviders.size()) : 0;
//					tabLevels[2] = !isolated || initialTab == 3 ? (int) Math.clamp(craftingTab3AttributeLevel, 0.0, craftingTab3LevelProviders.size()) : 0;
//					tabLevels[3] = !isolated || initialTab == 4 ? (int) Math.clamp(craftingTab4AttributeLevel, 0.0, craftingTab4LevelProviders.size()) : 0;
//				} else if (serverConfig.crafting_bench_level_calculation.get() == RPGCrafting.CraftingLevelCalculation.HIGHER_VALUE) {
//					tabLevels[0] = !isolated || initialTab == 1 ? Math.max(craftingTab1LevelProviders.size(), craftingTab1AttributeLevel) : 0;
//					tabLevels[1] = !isolated || initialTab == 2 ? Math.max(craftingTab2LevelProviders.size(), craftingTab2AttributeLevel) : 0;
//					tabLevels[2] = !isolated || initialTab == 3 ? Math.max(craftingTab3LevelProviders.size(), craftingTab3AttributeLevel) : 0;
//					tabLevels[3] = !isolated || initialTab == 4 ? Math.max(craftingTab4LevelProviders.size(), craftingTab4AttributeLevel) : 0;
//				} else {
//					tabLevels[0] = 0;
//					tabLevels[1] = 0;
//					tabLevels[2] = 0;
//					tabLevels[3] = 0;
//				}

				Optional<RPGCraftingBenchTab.SpecialCrafting> optionalSpecialCrafting = rpgCraftingBenchTab.specialCrafting().isPresent() ? Optional.of(rpgCraftingBenchTab.specialCrafting().get().copy()) : Optional.empty();
				Optional<RPGCraftingBenchTab.UpgradedItemSlot> optionalStandardUpgradeItemSlot = rpgCraftingBenchTab.standardUpgradeItemSlot().isPresent() ? Optional.of(rpgCraftingBenchTab.standardUpgradeItemSlot().get().copy()) : Optional.empty();
				activeCraftingTabDataMap.put(identifier, new CraftingBenchBlockMenu.ActiveCraftingTabData(
						new ActiveRPGCraftingBenchTab(
								rpgCraftingBenchTab.display().copy(),
								optionalSpecialCrafting,
								actualTabLevel,
								optionalStandardUpgradeItemSlot
						),
						new ArrayList<>(standardVisibleRPGCraftingRecipeLists.getOrDefault(identifier, new ArrayList<>())),
						new ArrayList<>(specialVisibleRPGCraftingRecipeLists.getOrDefault(identifier, new ArrayList<>()))
				));

			}

		}));

		detectedStashTabs.forEach((identifier -> {

			RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(identifier);
			if (rpgStashTab != null) {

				int containerSize = Math.clamp(rpgStashTab.getContainer(serverPlayer).getContainerSize(), 0, 54);
				int attributeValue = containerSize;
				if (rpgStashTab.getStashTabSizeAttribute().isPresent()) {
					Optional<Holder.Reference<Attribute>> optionalAttributeHolder = BuiltInRegistries.ATTRIBUTE.get(rpgStashTab.getStashTabSizeAttribute().get());
					if (optionalAttributeHolder.isPresent()) {
						attributeValue = (int) serverPlayer.getAttributeValue(optionalAttributeHolder.get());
					}
				}

				activeStashTabDataMap.put(identifier, new CraftingBenchBlockMenu.ActiveStashTabData(
						rpgStashTab.getDisplay(),// TODO .copy(),
						containerSize,
						attributeValue
				));
			}
		}));

		RPGCraftingHelper.triggerAdvancementCriterion(serverPlayer, activeCraftingTabDataMap);

		return createCraftingBenchBlockMenuProvider(craftingTab, activeCraftingTabDataMap, activeStashTabDataMap, isolated);
	}

	static MenuProvider createCraftingBenchBlockMenuProvider(
			Identifier initialTab,
			Map<Identifier, CraftingBenchBlockMenu.ActiveCraftingTabData> activeCraftingTabDataMap,
			Map<Identifier, CraftingBenchBlockMenu.ActiveStashTabData> activeStashTabDataMap,
			boolean isolated
	) {

		return new ExtendedMenuProvider<>() {
			@Override
			public CraftingBenchBlockMenu.CraftingBenchBlockData getScreenOpeningData(ServerPlayer player) {
				return new CraftingBenchBlockMenu.CraftingBenchBlockData(
						initialTab, new Object2ObjectOpenHashMap<>(activeCraftingTabDataMap), new Object2ObjectOpenHashMap<>(activeStashTabDataMap), isolated
				);
			}

			@Override
			public Component getDisplayName() {
				return Component.translatable("gui.crafting_bench.default_title");
			}

			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
				return new CraftingBenchBlockMenu(syncId, playerInventory, initialTab, new HashMap<>(activeCraftingTabDataMap), new HashMap<>(activeStashTabDataMap), isolated);
			}
		};
	}

	public static InteractionResult tryOpenHandCraftingMenu(ServerLevel serverLevel, ServerPlayer serverPlayer) {
		MenuProvider menuProvider = supplyHandCraftingMenuProvider(serverLevel, serverPlayer);
		if (menuProvider != null) {
			serverPlayer.openMenu(menuProvider);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.FAIL;
	}

	@Nullable
	public static MenuProvider supplyHandCraftingMenuProvider(ServerLevel serverLevel, ServerPlayer serverPlayer) {

		int handCraftingLevel = (int) serverPlayer.getAttributeValue(RPGCrafting.HAND_CRAFTING_LEVEL);

		if (handCraftingLevel <= 0 && RPGCrafting.SERVER_CONFIG.hand_crafting_screen_requires_level_greater_zero.get()) {
			return null;
		}

		ArrayList<VisibleRPGCraftingRecipe> activeHandCraftingRecipeList = new ArrayList<>();

		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = serverLevel.recipeAccess().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();

		for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newRecipeEntryList) {

			// only recipes without a category are hand crafting recipes
			if (recipeEntry.value().recipeCategory.isPresent()) {
				continue;
			}

			if (serverPlayer.getRecipeBook().contains(recipeEntry.id()) || !recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_hand_crafting_screen.get()) {

				activeHandCraftingRecipeList.add(new VisibleRPGCraftingRecipe(
						recipeEntry.id(),
						recipeEntry.value().result,
						recipeEntry.value().upgradedItemStack,
						new ArrayList<>(recipeEntry.value().rpgItemStackIngredients),
						new ArrayList<>(recipeEntry.value().rpgIngredients),
						recipeEntry.value().level,
						""
				));
			}
		}

		return createHandCraftingMenuProvider(activeHandCraftingRecipeList, handCraftingLevel);
	}

	static MenuProvider createHandCraftingMenuProvider(
			List<VisibleRPGCraftingRecipe> activeHandCraftingRecipeList,
			int handCraftingLevel
	) {

		return new ExtendedMenuProvider<>() {
			@Override
			public HandCraftingScreenHandler.HandCraftingMenuData getScreenOpeningData(ServerPlayer player) {
				return new HandCraftingScreenHandler.HandCraftingMenuData(
						new ArrayList<>(activeHandCraftingRecipeList),
						handCraftingLevel
				);
			}

			@Override
			public Component getDisplayName() {
				return Component.translatable("gui.hand_crafting.title");
			}

			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
				return new HandCraftingScreenHandler(syncId, playerInventory, new ArrayList<>(activeHandCraftingRecipeList), handCraftingLevel);
			}
		};
	}

	public static MenuProvider supplyRPGCraftingRecipeListMenu(ServerLevel serverLevel, ServerPlayer serverPlayer) {

		List<VisibleRPGCraftingRecipeListEntry> list = new ArrayList<>();
		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = serverLevel.recipeAccess().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();

		for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newRecipeEntryList) {
			if (serverPlayer.getRecipeBook().contains(recipeEntry.id()) || !recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_recipe_list.get()) {
				Optional<RPGCraftingRecipe.RPGRecipeCategory> optionalRPGRecipeCategory = recipeEntry.value().recipeCategory;
				String craftButtonMessage = "gui.hand_crafting.title";
				if (optionalRPGRecipeCategory.isPresent()) {
					RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), optionalRPGRecipeCategory.get().identifier());
					if (rpgCraftingBenchTab != null) {
						craftButtonMessage = rpgCraftingBenchTab.display().title().labelString();
					} else {
						craftButtonMessage = "";
					}
				}
				Identifier id = recipeEntry.id().identifier();
				String craftingResultDescriptionString = "recipe." + id.getNamespace() + "." + id.getPath() + ".description";
				list.add(new VisibleRPGCraftingRecipeListEntry(
						recipeEntry.value().result,
						recipeEntry.value().rpgItemStackIngredients,
						recipeEntry.value().rpgIngredients,
						recipeEntry.value().level,
						craftButtonMessage,
						craftingResultDescriptionString
				));
			}
		}

		return createCraftingListMenuProvider(list);
	}

	static MenuProvider createCraftingListMenuProvider(
			List<VisibleRPGCraftingRecipeListEntry> list
	) {

		return new ExtendedMenuProvider<>() {
			@Override
			public RecipeListScreenHandler.RecipeListData getScreenOpeningData(ServerPlayer player) {
				return new RecipeListScreenHandler.RecipeListData(
						new ArrayList<>(list)
				);
			}

			@Override
			public Component getDisplayName() {
				return Component.translatable("gui.crafting_list.title");
			}

			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
				return new RecipeListScreenHandler(syncId, playerInventory, new ArrayList<>(list));
			}
		};
	}

	public static void triggerAdvancementCriterion(ServerPlayer serverPlayerEntity, Map<Identifier, CraftingBenchBlockMenu.ActiveCraftingTabData> activeCraftingTabDataMap) {
		activeCraftingTabDataMap.forEach(((identifier, activeCraftingTabData) -> {
			RPGCrafting.INTERACTED_WITH_RPG_CRAFTING_STATION.trigger(serverPlayerEntity, identifier, activeCraftingTabData.activeRPGCraftingBenchTab().level());
		}));
	}

	public static int removeItemStackIngredientFromInventory(Inventory playerInventory, Container inventory, int loopEndIndex, int loopIndexOffset, RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient, int itemStackIngredientCount) {

		for (int j = 0; j < loopEndIndex; j++) {
			if (RPGCraftingRecipe.checkItemStackIngredient(itemStackIngredient, inventory.getItem(loopIndexOffset + j))) {
				int oldItemStackIngredientCount = itemStackIngredientCount;
				ItemStack itemStack = inventory.getItem(loopIndexOffset + j).copy();
				int stackCount = itemStack.getCount();
				if (stackCount > itemStackIngredientCount) {
					itemStack.setCount(stackCount - itemStackIngredientCount);
					itemStackIngredientCount = 0;
					inventory.setItem(loopIndexOffset + j, itemStack);
				} else {
					itemStackIngredientCount -= stackCount;
					inventory.setItem(loopIndexOffset + j, ItemStack.EMPTY);
				}
				int itemStackIngredientCountDelta = oldItemStackIngredientCount - itemStackIngredientCount;

				ItemStackTemplate remainderStack = itemStack.getItem().getCraftingRemainder();
				if (remainderStack != null && remainderStack.create().isEmpty()) {
					playerInventory.placeItemBackInInventory(remainderStack.withCount(itemStackIngredientCountDelta).create());
				}
				if (itemStackIngredientCount <= 0) {
					break;
				}
			}
		}
		return itemStackIngredientCount;
	}

	public static boolean removeRPGIngredientFromInventory(Inventory playerInventory, Container inventory, int loopEndIndex, int loopIndexOffset, RPGCraftingRecipe.RPGIngredient rpgIngredient) {

		for (int j = 0; j < loopEndIndex; j++) {
			if (rpgIngredient.ingredient().test(inventory.getItem(loopIndexOffset + j))) {
				ItemStack itemStack = inventory.getItem(loopIndexOffset + j).copy();
				int stackCount = itemStack.getCount();
				if (stackCount >= 1) {
					itemStack.setCount(stackCount - 1);
					inventory.setItem(loopIndexOffset + j, itemStack);
				} else {
					inventory.setItem(loopIndexOffset + j, ItemStack.EMPTY);
				}
				ItemStackTemplate remainderStack = itemStack.getItem().getCraftingRemainder();
				if (remainderStack != null && remainderStack.create().isEmpty()) {
					playerInventory.placeItemBackInInventory(remainderStack.create());
				}
				return true;
			}
		}
		return false;
	}

}
