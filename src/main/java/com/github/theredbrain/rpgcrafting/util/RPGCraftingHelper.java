package com.github.theredbrain.rpgcrafting.util;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.block.TabProvider;
import com.github.theredbrain.rpgcrafting.config.ServerConfig;
import com.github.theredbrain.rpgcrafting.data.ActiveRPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipeListEntry;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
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
	public static final int CRAFTING_TAB_AMOUNT = 4;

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

	@Nullable
	public static MenuProvider supplyRPGCraftingMenuProvider(ServerLevel serverLevel, ServerPlayer serverPlayer, Identifier craftingTab, Map<Identifier, Integer> craftingTabBaseLevels, Set<Identifier> detectedStashTabs, boolean isolated) {

		if (!craftingTab.equals(RPGCraftingBenchTab.STASH_TAB_IDENTIFIER)) {
			RPGCraftingBenchTab currentRPGCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), craftingTab);
			if (currentRPGCraftingBenchTab == null) {
				return null;
			}
		}

		Map<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> activeCraftingTabDataMap = new HashMap<>();
		Map<Identifier, ArrayList<VisibleRPGCraftingRecipe>> standardVisibleRPGCraftingRecipeLists = new HashMap<>();
		Map<Identifier, ArrayList<VisibleRPGCraftingRecipe>> specialVisibleRPGCraftingRecipeLists = new HashMap<>();

		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = serverLevel.recipeAccess().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();
//
		for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newRecipeEntryList) {
			Optional<RPGCraftingRecipe.RPGRecipeCategory> optionalRPGRecipeCategory = recipeEntry.value().recipeCategory;
			if (optionalRPGRecipeCategory.isEmpty()) {
				continue;
			}

			RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), optionalRPGRecipeCategory.get().tabIdentifier());
			if (rpgCraftingBenchTab == null) {
				continue;
			}

			if (!craftingTabBaseLevels.containsKey(optionalRPGRecipeCategory.get().tabIdentifier())) {
				continue;
			}

			if (serverPlayer.getRecipeBook().contains(recipeEntry.id()) || !recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_crafting_screens.get()) {

				if (optionalRPGRecipeCategory.get().rpgRecipeType() == CraftingBenchBlockScreenHandler.RecipeType.SPECIAL) {
					ArrayList<VisibleRPGCraftingRecipe> list = new ArrayList<>(specialVisibleRPGCraftingRecipeLists.getOrDefault(optionalRPGRecipeCategory.get().tabIdentifier(), new ArrayList<>()));
					list.add(new VisibleRPGCraftingRecipe(
							recipeEntry.id(),
							recipeEntry.value().result,
							recipeEntry.value().upgradedItemStack,
							new ArrayList<>(recipeEntry.value().rpgItemStackIngredients),
							new ArrayList<>(recipeEntry.value().rpgIngredients),
							recipeEntry.value().level,
							"",
							""
					));
					specialVisibleRPGCraftingRecipeLists.put(optionalRPGRecipeCategory.get().tabIdentifier(), list);
				} else {
					ArrayList<VisibleRPGCraftingRecipe> list = new ArrayList<>(standardVisibleRPGCraftingRecipeLists.getOrDefault(optionalRPGRecipeCategory.get().tabIdentifier(), new ArrayList<>()));
					list.add(new VisibleRPGCraftingRecipe(
							recipeEntry.id(),
							recipeEntry.value().result,
							recipeEntry.value().upgradedItemStack,
							new ArrayList<>(recipeEntry.value().rpgItemStackIngredients),
							new ArrayList<>(recipeEntry.value().rpgIngredients),
							recipeEntry.value().level,
							"",
							""
					));
					standardVisibleRPGCraftingRecipeLists.put(optionalRPGRecipeCategory.get().tabIdentifier(), list);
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

				activeCraftingTabDataMap.put(identifier, new CraftingBenchBlockScreenHandler.ActiveCraftingTabData(
						new ActiveRPGCraftingBenchTab(
								rpgCraftingBenchTab.display().copy(),
								rpgCraftingBenchTab.specialCraftingEnabled(),
								actualTabLevel,
								rpgCraftingBenchTab.enableUpgradeItemSlot()
						),
						new ArrayList<>(standardVisibleRPGCraftingRecipeLists.getOrDefault(identifier, new ArrayList<>())),
						new ArrayList<>(specialVisibleRPGCraftingRecipeLists.getOrDefault(identifier, new ArrayList<>()))
				));

			}

		}));

		RPGCraftingHelper.triggerAdvancementCriterion(serverPlayer, activeCraftingTabDataMap);

		return createCraftingBenchBlockMenuProvider(craftingTab, activeCraftingTabDataMap, detectedStashTabs, isolated);
	}

	public static InteractionResult tryOpenRPGCraftingScreenMenuFromBlockPos(BlockState state, ServerLevel serverLevel, BlockPos pos, ServerPlayer serverPlayer) {
		int posX = pos.getX();
		int posY = pos.getY();
		int posZ = pos.getZ();
		Identifier initialTab = null;
		boolean isolated = RPGCrafting.SERVER_CONFIG.isolate_crafting_tabs_from_blocks.get();

		Map<Identifier, Integer> craftingTabBaseLevels = new HashMap<>();
		Set<Identifier> detectedCraftingTabs = new HashSet<>();
		Set<Identifier> detectedStashTabs = new HashSet<>();
		Map<Identifier, Set<String>> detectedCraftingTabLevelProviders = new HashMap<>();

//		RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), optionalRPGRecipeCategory.get().tabIdentifier());
//		if (rpgCraftingBenchTab == null) {
//			continue;
//		}
//
//		// using sets so two blocks of the same type only count as one level
//		Set<String> craftingTab1LevelProviders = new HashSet<>();
//		Set<String> craftingTab2LevelProviders = new HashSet<>();
//		Set<String> craftingTab3LevelProviders = new HashSet<>();
//		Set<String> craftingTab4LevelProviders = new HashSet<>();
//
//		boolean isStorageTabProviderInReach = false;
//		boolean isCraftingTab1ProviderInReach = false;
//		boolean isCraftingTab2ProviderInReach = false;
//		boolean isCraftingTab3ProviderInReach = false;
//		boolean isCraftingTab4ProviderInReach = false;
//		boolean isStorageArea0ProviderInReach = false;
//		boolean isStorageArea1ProviderInReach = false;
//		boolean isStorageArea2ProviderInReach = false;
//		boolean isStorageArea3ProviderInReach = false;
//		boolean isStorageArea4ProviderInReach = false;
//		int[] tabLevels = new int[CRAFTING_TAB_AMOUNT];
//		byte tabProvidersInReach = 0;
//		byte storageProvidersInReach = 0;
		ServerConfig serverConfig = RPGCrafting.SERVER_CONFIG;
		int crafting_root_block_reach_radius = serverConfig.crafting_bench_block_reach_radius.get();

		Set<Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab>> rpgCraftingBenchTabEntrySet = RPGCraftingBenchTab.getRPGCraftingBenchTabEntrySet(serverLevel.registryAccess());

		Set<Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab>> rpgStashTabEntrySet = RPGStashTab.getRPGStashTabEntrySet(serverLevel.registryAccess());

		for (Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab> entry : rpgCraftingBenchTabEntrySet) {
			if (entry.getValue().tabProviderBlocks().contains(state.typeHolder())) {
				initialTab = entry.getKey().identifier();
				break;
			}
		}

		for (Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab> entry : rpgStashTabEntrySet) {
			if (state.is(entry.getValue().getTabProviderBlocks())) {
				initialTab = RPGCraftingBenchTab.STASH_TAB_IDENTIFIER;
				break;
			}
		}

		if (initialTab == null) {
			return InteractionResult.PASS;
		}

//		boolean stateIsActiveTabProvider = isTabProviderBlockActive(serverLevel, state);

		BlockState blockState;
//		if (serverLevel != null) {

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

//
//						if (!isolated) {
//
//							if (blockState.getBlock() instanceof AbstractCraftingTabProviderBlock abstractCraftingTabProviderBlock && abstractCraftingTabProviderBlock.getOpenedTab() == 1 && blockStateIsActiveTabProvider) {
//								isCraftingTab1ProviderInReach = true;
//							}
//							if (blockState.getBlock() instanceof AbstractCraftingTabProviderBlock abstractCraftingTabProviderBlock && abstractCraftingTabProviderBlock.getOpenedTab() == 2 && blockStateIsActiveTabProvider) {
//								isCraftingTab2ProviderInReach = true;
//							}
//							if (blockState.getBlock() instanceof AbstractCraftingTabProviderBlock abstractCraftingTabProviderBlock && abstractCraftingTabProviderBlock.getOpenedTab() == 3 && blockStateIsActiveTabProvider) {
//								isCraftingTab3ProviderInReach = true;
//							}
//							if (blockState.getBlock() instanceof AbstractCraftingTabProviderBlock abstractCraftingTabProviderBlock && abstractCraftingTabProviderBlock.getOpenedTab() == 4 && blockStateIsActiveTabProvider) {
//								isCraftingTab4ProviderInReach = true;
//							}
//						}
//
//						if (!isolated || initialTab == -1) {
//
//							if (blockState.is(Tags.PROVIDES_STORAGE_AREA_0) && blockStateIsActiveTabProvider) {
//								isStorageArea0ProviderInReach = true;
//							}
//							if (blockState.is(Tags.PROVIDES_STORAGE_AREA_1) && blockStateIsActiveTabProvider) {
//								isStorageArea1ProviderInReach = true;
//							}
//							if (blockState.is(Tags.PROVIDES_STORAGE_AREA_2) && blockStateIsActiveTabProvider) {
//								isStorageArea2ProviderInReach = true;
//							}
//							if (blockState.is(Tags.PROVIDES_STORAGE_AREA_3) && blockStateIsActiveTabProvider) {
//								isStorageArea3ProviderInReach = true;
//							}
//							if (blockState.is(Tags.PROVIDES_STORAGE_AREA_4) && blockStateIsActiveTabProvider) {
//								isStorageArea4ProviderInReach = true;
//							}
//						}
//
//						if (!isolated || initialTab == 1) {
//
//							if (blockState.is(Tags.PROVIDES_CRAFTING_TAB_1_LEVEL) && blockStateIsActiveTabProvider) {
//								craftingTab1LevelProviders.add(blockState.getBlock().getDescriptionId());
//							}
//						}
//
//						if (!isolated || initialTab == 2) {
//
//							if (blockState.is(Tags.PROVIDES_CRAFTING_TAB_2_LEVEL) && blockStateIsActiveTabProvider) {
//								craftingTab2LevelProviders.add(blockState.getBlock().getDescriptionId());
//							}
//						}
//
//						if (!isolated || initialTab == 3) {
//
//							if (blockState.is(Tags.PROVIDES_CRAFTING_TAB_3_LEVEL) && blockStateIsActiveTabProvider) {
//								craftingTab3LevelProviders.add(blockState.getBlock().getDescriptionId());
//							}
//						}
//
//						if (!isolated || initialTab == 4) {
//
//							if (blockState.is(Tags.PROVIDES_CRAFTING_TAB_4_LEVEL) && blockStateIsActiveTabProvider) {
//								craftingTab4LevelProviders.add(blockState.getBlock().getDescriptionId());
//							}
//						}
				}
			}
		}

		RPGCrafting.info("detectedCraftingTabs: " + detectedCraftingTabs);

		detectedCraftingTabs.forEach((identifier -> {
			craftingTabBaseLevels.put(identifier, detectedCraftingTabLevelProviders.getOrDefault(identifier, new HashSet<>()).size());
		}));
//
		RPGCrafting.info("craftingTabBaseLevels: " + craftingTabBaseLevels);

//			if (!isolated || initialTab == 1) {
//
//				if (state.is(Tags.PROVIDES_CRAFTING_TAB_1_LEVEL) && stateIsActiveTabProvider) {
//					craftingTab1LevelProviders.add(state.getBlock().getDescriptionId());
//				}
//			}
//
//			if (!isolated || initialTab == 2) {
//
//				if (state.is(Tags.PROVIDES_CRAFTING_TAB_2_LEVEL) && stateIsActiveTabProvider) {
//					craftingTab2LevelProviders.add(state.getBlock().getDescriptionId());
//				}
//			}
//
//			if (!isolated || initialTab == 3) {
//
//				if (state.is(Tags.PROVIDES_CRAFTING_TAB_3_LEVEL) && stateIsActiveTabProvider) {
//					craftingTab3LevelProviders.add(state.getBlock().getDescriptionId());
//				}
//			}
//
//			if (!isolated || initialTab == 4) {
//
//				if (state.is(Tags.PROVIDES_CRAFTING_TAB_4_LEVEL) && stateIsActiveTabProvider) {
//					craftingTab4LevelProviders.add(state.getBlock().getDescriptionId());
//				}
//			}
//
//			if (!isolated || initialTab == -1) {
//
//				if (state.is(Tags.PROVIDES_STORAGE_AREA_0) && stateIsActiveTabProvider) {
//					isStorageArea0ProviderInReach = true;
//				}
//				if (state.is(Tags.PROVIDES_STORAGE_AREA_1) && stateIsActiveTabProvider) {
//					isStorageArea1ProviderInReach = true;
//				}
//				if (state.is(Tags.PROVIDES_STORAGE_AREA_2) && stateIsActiveTabProvider) {
//					isStorageArea2ProviderInReach = true;
//				}
//				if (state.is(Tags.PROVIDES_STORAGE_AREA_3) && stateIsActiveTabProvider) {
//					isStorageArea3ProviderInReach = true;
//				}
//				if (state.is(Tags.PROVIDES_STORAGE_AREA_4) && stateIsActiveTabProvider) {
//					isStorageArea4ProviderInReach = true;
//				}
//
//				isStorageTabProviderInReach = isStorageArea0ProviderInReach || isStorageArea1ProviderInReach || isStorageArea2ProviderInReach || isStorageArea3ProviderInReach || isStorageArea4ProviderInReach;
//			}
//
//			if (initialTab == 1 && stateIsActiveTabProvider) {
//				isCraftingTab1ProviderInReach = true;
//			}
//			if (initialTab == 2 && stateIsActiveTabProvider) {
//				isCraftingTab2ProviderInReach = true;
//			}
//			if (initialTab == 3 && stateIsActiveTabProvider) {
//				isCraftingTab3ProviderInReach = true;
//			}
//			if (initialTab == 4 && stateIsActiveTabProvider) {
//				isCraftingTab4ProviderInReach = true;
//			}
//		}
//
//		tabProvidersInReach = (byte) (isStorageTabProviderInReach ? tabProvidersInReach | 1 << 0 : tabProvidersInReach & ~(1 << 0));
//		tabProvidersInReach = (byte) (isCraftingTab1ProviderInReach ? tabProvidersInReach | 1 << 1 : tabProvidersInReach & ~(1 << 1));
//		tabProvidersInReach = (byte) (isCraftingTab2ProviderInReach ? tabProvidersInReach | 1 << 2 : tabProvidersInReach & ~(1 << 2));
//		tabProvidersInReach = (byte) (isCraftingTab3ProviderInReach ? tabProvidersInReach | 1 << 3 : tabProvidersInReach & ~(1 << 3));
//		tabProvidersInReach = (byte) (isCraftingTab4ProviderInReach ? tabProvidersInReach | 1 << 4 : tabProvidersInReach & ~(1 << 4));
//
//		storageProvidersInReach = (byte) (isStorageArea0ProviderInReach ? storageProvidersInReach | 1 << 0 : storageProvidersInReach & ~(1 << 0));
//		storageProvidersInReach = (byte) (isStorageArea1ProviderInReach ? storageProvidersInReach | 1 << 1 : storageProvidersInReach & ~(1 << 1));
//		storageProvidersInReach = (byte) (isStorageArea2ProviderInReach ? storageProvidersInReach | 1 << 2 : storageProvidersInReach & ~(1 << 2));
//		storageProvidersInReach = (byte) (isStorageArea3ProviderInReach ? storageProvidersInReach | 1 << 3 : storageProvidersInReach & ~(1 << 3));
//		storageProvidersInReach = (byte) (isStorageArea4ProviderInReach ? storageProvidersInReach | 1 << 4 : storageProvidersInReach & ~(1 << 4));

//		RPGCraftingHelper.triggerAdvancementCriterion(player, tabProvidersInReach, tabLevels);

//		return createCraftingBenchBlockMenuProvider(initialTab, activeCraftingTabDataMap, isolated);

//		map.put(craftingTab, baseLevel);
		MenuProvider menuProvider = supplyRPGCraftingMenuProvider(serverLevel, serverPlayer, initialTab, craftingTabBaseLevels, detectedStashTabs, isolated);
		if (menuProvider != null) {
			serverPlayer.openMenu(menuProvider);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	static MenuProvider createCraftingBenchBlockMenuProvider(
			Identifier initialTab,
			Map<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> activeCraftingTabDataMap,
			Set<Identifier> detectedStashTabs,
			boolean isolated
	) {

		return new ExtendedMenuProvider<>() {
			@Override
			public CraftingBenchBlockScreenHandler.CraftingBenchBlockData getScreenOpeningData(ServerPlayer player) {
				return new CraftingBenchBlockScreenHandler.CraftingBenchBlockData(
						initialTab, new Object2ObjectOpenHashMap<>(activeCraftingTabDataMap), new HashSet<>(detectedStashTabs), isolated
				);
			}

			@Override
			public Component getDisplayName() {
				return Component.translatable("gui.crafting_bench.default_title");
			}

			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
				return new CraftingBenchBlockScreenHandler(syncId, playerInventory, player.getEnderChestInventory(), ((DuckPlayerEntityMixin) player).rpgcrafting$getStashInventory(), initialTab, new HashMap<>(activeCraftingTabDataMap), new HashSet<>(detectedStashTabs), isolated);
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
					RPGCraftingBenchTab rpgCraftingBenchTab = RPGCraftingBenchTab.getRPGCraftingBenchTab(serverLevel.registryAccess(), optionalRPGRecipeCategory.get().tabIdentifier());
					if (rpgCraftingBenchTab != null) {
						craftButtonMessage = rpgCraftingBenchTab.display().recipeListCraftButtonMessage();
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

//	public static class CraftingBenchBlockScreenHandlerFactory implements ExtendedScreenHandlerFactory<CraftingBenchBlockScreenHandler.CraftingBenchBlockData> {
//
//		private final int initialTab;
//		private final byte tabProvidersInReach;
//		private final byte storageProvidersInReach;
//		private final int[] tabLevels;
//		private final boolean isolated;
//
//		public CraftingBenchBlockScreenHandlerFactory(int initialTab, byte tabProvidersInReach, byte storageProvidersInReach, int[] tabLevels, boolean isolated) {
//			this.initialTab = initialTab;
//			this.tabProvidersInReach = tabProvidersInReach;
//			this.storageProvidersInReach = storageProvidersInReach;
//			this.tabLevels = tabLevels;
//			this.isolated = isolated;
//		}
//
//		@Override
//		public CraftingBenchBlockScreenHandler.CraftingBenchBlockData getScreenOpeningData(ServerPlayer player) {
//			return new CraftingBenchBlockScreenHandler.CraftingBenchBlockData(this.initialTab, this.tabProvidersInReach, this.storageProvidersInReach, this.tabLevels, this.isolated);
//		}
//
//		@Override
//		public Component getDisplayName() {
//			return Component.translatable("gui.crafting_bench.default_title");
//		}
//
//		@Nullable
//		@Override
//		public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
//			return new CraftingBenchBlockScreenHandler(syncId, playerInventory, player.getEnderChestInventory(), ((DuckPlayerEntityMixin) player).rpgcrafting$getStashInventory(), this.initialTab, this.tabProvidersInReach, this.storageProvidersInReach, this.tabLevels, this.isolated);
//		}
//	}

	public static void triggerAdvancementCriterion(ServerPlayer serverPlayerEntity, Map<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> activeCraftingTabDataMap) {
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
