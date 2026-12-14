package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.ActiveRPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.rpgcrafting.screen.slot.RPGCraftingResultSlot;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CraftingBenchBlockScreenHandler extends AbstractContainerMenu {

//	private static final int TAB_1 = 1;
//	private static final int TAB_2 = 2;
//	private static final int TAB_3 = 3;
//	private static final int TAB_4 = 4;
	//	private final BlockPos blockPos;
//	private final boolean isStorageTabProviderInReach;
//	private final boolean isTab1ProviderInReach;
//	private final boolean isTab2ProviderInReach;
//	private final boolean isTab3ProviderInReach;
//	private final boolean isTab4ProviderInReach;
//	private final boolean isStorageArea0ProviderInReach;
//	private final boolean isStorageArea1ProviderInReach;
//	private final boolean isStorageArea2ProviderInReach;
//	private final boolean isStorageArea3ProviderInReach;
//	private final boolean isStorageArea4ProviderInReach;
//	private final int[] tabLevels;
//	private final Map<Identifier, Integer> activeTabLevels = new HashMap<>();
	private final Map<Identifier, ActiveCraftingTabData> activeTabsData = new HashMap<>();
	private final Map<Identifier, ActiveStashTabData> activeStashTabsData = new HashMap<>();
	private final List<MutablePair<Identifier, ActiveStashTabData>> visibleStashTabList = new ArrayList<>();
	private final boolean isolated;
	private final DataSlot stashTabIndex = DataSlot.standalone();
	private final DataSlot shouldScreenCalculateCraftingStatus = DataSlot.standalone();
//	private final Level world;
//	private List<RecipeHolder<RPGCraftingRecipe>> rpgCraftingRecipesList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab1StandardCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab1SpecialCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab2StandardCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab2SpecialCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab3StandardCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab3SpecialCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab4StandardCraftingRecipesIdentifierList = new ArrayList<>(List.of());
//	private List<RecipeHolder<RPGCraftingRecipe>> tab4SpecialCraftingRecipesIdentifierList = new ArrayList<>(List.of());
	private final Identifier initialTab;
//	private RecipeType currentRecipeType;
	private final Inventory playerInventory;
	private final SimpleContainer upgradedItemInventory;
//	private final SimpleContainer craftingResultInventory;
//	private final SimpleContainer craftingResultIngredientsInventory;

	public CraftingBenchBlockScreenHandler(int syncId, Inventory playerInventory, CraftingBenchBlockData data) {

		this(syncId, playerInventory, data.initialTab, data.activeTabsData, data.activeStashTabsData, data.isolated);
	}

	public CraftingBenchBlockScreenHandler(int syncId, Inventory playerInventory, Identifier initialTab, Map<Identifier, ActiveCraftingTabData> activeTabsData, Map<Identifier, ActiveStashTabData> activeStashTabsData, boolean isolated) {
		super(RPGCraftingMenuTypes.CRAFTING_BENCH_BLOCK_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
//		this.world = playerInventory.player.level();
//		this.blockPos = blockPos;
		this.initialTab = initialTab;
//		this.currentRecipeType = RecipeType.STANDARD;
//		this.isStorageTabProviderInReach = (tabProvidersInReach & 1 << 0) != 0;
//		this.isTab1ProviderInReach = (tabProvidersInReach & 1 << 1) != 0;
//		this.isTab2ProviderInReach = (tabProvidersInReach & 1 << 2) != 0;
//		this.isTab3ProviderInReach = (tabProvidersInReach & 1 << 3) != 0;
//		this.isTab4ProviderInReach = (tabProvidersInReach & 1 << 4) != 0;
//		this.isStorageArea0ProviderInReach = (storageProvidersInReach & 1 << 0) != 0;
//		this.isStorageArea1ProviderInReach = (storageProvidersInReach & 1 << 1) != 0;
//		this.isStorageArea2ProviderInReach = (storageProvidersInReach & 1 << 2) != 0;
//		this.isStorageArea3ProviderInReach = (storageProvidersInReach & 1 << 3) != 0;
//		this.isStorageArea4ProviderInReach = (storageProvidersInReach & 1 << 4) != 0;
//		this.tabLevels = tabLevels;
//		this.activeTabLevels.putAll(activeTabs);
		this.activeTabsData.putAll(activeTabsData);
		this.activeStashTabsData.putAll(activeStashTabsData);
		this.visibleStashTabList.addAll(getOrderedStashTabList());
		this.isolated = isolated;
		this.upgradedItemInventory = new SimpleContainer(1);
//		this.craftingResultInventory = new SimpleContainer(1);
//		this.craftingResultIngredientsInventory = new SimpleContainer(8);

		RPGCrafting.info("isolated: " + this.isolated);
//		if (this.playerInventory.player instanceof ServerPlayer serverPlayerEntity) {
//			RPGCraftingHelper.triggerAdvancementCriterion(serverPlayerEntity, tabProvidersInReach, tabLevels);
//		}

//		this.updateRPGCraftingRecipesList();

		int i;
		// hotbar 0 - 8
		for (i = 0; i < 9; ++i) {
			this.addSlot(new Slot(playerInventory, i, 62 + i * 18, 218));
		}
		// main inventory 9 - 35
		for (i = 0; i < 3; ++i) {
			for (int j = 0; j < 9; ++j) {
				this.addSlot(new Slot(playerInventory, j + (i + 1) * 9, 62 + j * 18, 160 + i * 18));
			}
		}
		// upgraded item slot 36
		this.addSlot(new RPGCraftingResultSlot(this.upgradedItemInventory, 0, 131, 117));

//		// crafting result slots 37
//		this.addSlot(new RPGCraftingResultSlot(this.craftingResultInventory, 0, 135, 22));
//
//		// crafting ingredient slots 38 - 45
//		for (i = 0; i < this.craftingResultIngredientsInventory.getContainerSize(); ++i) {
//			this.addSlot(new RPGCraftingResultSlot(this.craftingResultIngredientsInventory, i, 135 + (i * 18), 92));
//		}

		for (i = 0; i < this.visibleStashTabList.size(); i++) {
			MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
			RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
			if (rpgStashTab != null) {
				Container stashContainer = rpgStashTab.getContainer(this.playerInventory.player);
				for (int j = 0; j < pair.right.containerSize; j++) {
					int m = (j / 9);
					this.addSlot(new Slot(stashContainer, j, 62 + (j - (m * 9)) * 18, 38 + (m * 18)));
				}
			}
		}

		// Inventory Size Attributes compatibility
		int activeHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}

		this.addDataSlot(this.stashTabIndex);
		this.addDataSlot(this.shouldScreenCalculateCraftingStatus);
		this.updateSlots(this.playerInventory.player, initialTab.equals(RPGCraftingBenchTab.STASH_TAB_IDENTIFIER) ? 0 : -1, !initialTab.equals(RPGCraftingBenchTab.STASH_TAB_IDENTIFIER) && this.activeTabsData.get(initialTab).activeRPGCraftingBenchTab.enableUpgradeItemSlot(), true);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		ItemStack itemStack = ItemStack.EMPTY;
//		Slot slot2 = this.slots.get(slot);
//		if (slot2 != null && slot2.hasItem()) {
//			ItemStack itemStack2 = slot2.getItem();
//			itemStack = itemStack2.copy();
//			if (slot < 36) {
//				boolean bl = true;
//				if (this.isStorageArea0ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 36, 42, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea1ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 42, 50, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea2ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 50, 62, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea3ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 62, 76, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea4ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 76, 97, false)) {
//						bl = false;
//					}
//				}
//				if (bl) {
//					return ItemStack.EMPTY;
//				}
//			} else if (!this.moveItemStackTo(itemStack2, 0, 36, false)) {
//				return ItemStack.EMPTY;
//			}
//
//			if (itemStack2.isEmpty()) {
//				slot2.setByPlayer(ItemStack.EMPTY);
//			} else {
//				slot2.setChanged();
//			}
//		}

		return itemStack;
	}

	@Override
	public void slotsChanged(final Container container) {
		super.slotsChanged(container);
		if (container == this.upgradedItemInventory && !this.upgradedItemInventory.getItem(0).isEmpty()) {
			this.shouldScreenCalculateCraftingStatus.set(1);
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.getUpgradedItemInventory());
		}
	}

	public void updateSlots(final Player player, final int stashTabIndex, final boolean enableUpgradedItemSlot, boolean initialize) {
		boolean isClientSide = player.level().isClientSide();
		int slotIndex = 36;
		for (int i = slotIndex; i < this.slots.size(); i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(true);
		}

		if ((stashTabIndex >= 0 && stashTabIndex < this.visibleStashTabList.size() || !enableUpgradedItemSlot) && !isClientSide) {
			this.clearContainer(player, this.getUpgradedItemInventory());
		}

		slotIndex = 37;
		if (stashTabIndex >= 0 && stashTabIndex < this.visibleStashTabList.size()) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {

				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					if (stashTabIndex == i) {
						for (int j = 0; j < Math.min(pair.right.visibleSlots, pair.right.containerSize); j++) {
							if (slotIndex + j < this.slots.size()) {

								((SlotCustomization) this.slots.get(slotIndex + j)).slotcustomizationapi$setDisabledOverride(false);
							}
						}
						break;
					} else {
						slotIndex += pair.right.containerSize;
					}
				}
			}
			if (!isClientSide) {
				this.stashTabIndex.set(stashTabIndex);
			}
		} else if(!isClientSide) {
			this.stashTabIndex.set(-1);

			((SlotCustomization) this.slots.get(36)).slotcustomizationapi$setDisabledOverride(!enableUpgradedItemSlot);
		}
		if (!isClientSide) {
			this.shouldScreenCalculateCraftingStatus.set(initialize ? 0 : 1);
		}
	}

	//region getter/setter
	public SimpleContainer getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	//	public SimpleContainer getCraftingResultInventory() {
//		return this.craftingResultInventory;
//	}
//
//	public SimpleContainer getCraftingResultIngredientsInventory() {
//		return this.craftingResultIngredientsInventory;
//	}

//	public boolean isStorageTabProviderInReach() {
//		return this.isStorageTabProviderInReach;
//	}
//
//	public boolean isTab1ProviderInReach() {
//		return this.isTab1ProviderInReach;
//	}
//
//	public boolean isTab2ProviderInReach() {
//		return this.isTab2ProviderInReach;
//	}
//
//	public boolean isTab3ProviderInReach() {
//		return this.isTab3ProviderInReach;
//	}
//
//	public boolean isTab4ProviderInReach() {
//		return this.isTab4ProviderInReach;
//	}
//
//	public boolean isStorageArea0ProviderInReach() {
//		return this.isStorageArea0ProviderInReach;
//	}
//
//	public boolean isStorageArea1ProviderInReach() {
//		return this.isStorageArea1ProviderInReach;
//	}
//
//	public boolean isStorageArea2ProviderInReach() {
//		return this.isStorageArea2ProviderInReach;
//	}
//
//	public boolean isStorageArea3ProviderInReach() {
//		return this.isStorageArea3ProviderInReach;
//	}
//
//	public boolean isStorageArea4ProviderInReach() {
//		return this.isStorageArea4ProviderInReach;
//	}

	public boolean isolated() {
		return this.isolated;
	}

	public boolean isStashTabActive() {
		return !this.activeStashTabs.isEmpty();
	}

	public Identifier getInitialTab() {
		return this.initialTab;
	}

//	public void setCurrentTab(Identifier currentTab) {
//		this.currentTab = currentTab;
//	}

//	public RecipeType getCurrentRecipeType() {
//		return this.currentRecipeType;
//	}
//
//	public void setCurrentRecipeType(boolean isStandard) {
//		this.currentRecipeType = isStandard ? RecipeType.STANDARD : RecipeType.SPECIAL;
//	}
	//endregion getter/setter

	public List<MutablePair<Identifier, ActiveCraftingTabData>> getActiveCraftingTabList() {
		List<MutablePair<Identifier, ActiveCraftingTabData>> activeCraftingTabList = new ArrayList<>();
		List<Identifier> sortedKeyList = this.activeTabsData.keySet().stream().sorted(Comparator.naturalOrder()).toList();
		for (Identifier identifier : sortedKeyList) {
			if (this.activeTabsData.containsKey(identifier)) {
				activeCraftingTabList.add(new MutablePair<>(identifier, this.activeTabsData.get(identifier)));
			}
		}
		return activeCraftingTabList;
	}

	public List<MutablePair<Identifier, ActiveStashTabData>> getOrderedStashTabList() {
		List<MutablePair<Identifier, ActiveStashTabData>> visibleStashTabList = new ArrayList<>();
		List<Identifier> sortedKeyList = this.activeStashTabsData.keySet().stream().sorted(Comparator.naturalOrder()).toList();
		for (Identifier identifier : sortedKeyList) {
			if (this.activeStashTabsData.containsKey(identifier)) {
				visibleStashTabList.add(new MutablePair<>(identifier, this.activeStashTabsData.get(identifier)));
			}
		}
		return visibleStashTabList;
	}

	public List<MutablePair<Identifier, ActiveStashTabData>> getVisibleStashTabList() {
		return this.visibleStashTabList;
	}

	public int getStashTabIndex() {
		return this.stashTabIndex.get();
	}

	public int shouldScreenCalculateCraftingStatus() {
		return this.shouldScreenCalculateCraftingStatus.get();
	}

	public void setShouldScreenCalculateCraftingStatus(int shouldScreenCalculateCraftingStatus) {
		this.shouldScreenCalculateCraftingStatus.set(shouldScreenCalculateCraftingStatus);
	}

	public MultipleStackRecipeInput getCraftingInputInventory() {

		int playerHotbarSize = RPGCrafting.getActiveHotbarSize(this.playerInventory.player);

		int playerInventorySize = RPGCrafting.getActiveInventorySize(this.playerInventory.player);

		boolean useStashForCrafting = RPGCraftingDataAttachments.getUseStashForCraftingDataAttachment(this.playerInventory.player);

		int stashSize = 0;

		if (useStashForCrafting) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {
				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					stashSize += pair.right.containerSize;
				}
			}
		}

		SimpleContainer craftingInputInventory = new SimpleContainer(
				1
						+ playerHotbarSize
						+ playerInventorySize
						+ stashSize
		);

		craftingInputInventory.setItem(0, this.getUpgradedItemInventory().getItem(0).copy());
		int k = 1;
		int j;
		for (j = 0; j < playerHotbarSize; j++) {
			craftingInputInventory.setItem(k + j, this.getPlayerInventory().getItem(j).copy());
		}
		k = k + playerHotbarSize;

		for (j = 0; j < playerInventorySize; j++) {
			craftingInputInventory.setItem(k + j, this.getPlayerInventory().getItem(9 + j).copy());
		}
		k = k + playerInventorySize;

		if (useStashForCrafting) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {
				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					Container stashContainer = rpgStashTab.getContainer(this.playerInventory.player);
					for (j = 0; j < pair.right.containerSize; j++) {
						craftingInputInventory.setItem(k + j, stashContainer.getItem(j).copy());
					}
					k = k + pair.right.containerSize;
				}
			}
		}

		return new MultipleStackRecipeInput(craftingInputInventory.getItems(), craftingInputInventory.getContainerSize());
	}

//	public void updateRPGCraftingRecipesList() {
//		this.rpgCraftingRecipesList.clear();
//		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = this.world.recipeAccess().getSynchronizedRecipes().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();
//		this.rpgCraftingRecipesList.addAll(newRecipeEntryList);
//	}

//	public void populateRecipeLists() {
//		this.tab1StandardCraftingRecipesIdentifierList.clear();
//		this.tab2StandardCraftingRecipesIdentifierList.clear();
//		this.tab3StandardCraftingRecipesIdentifierList.clear();
//		this.tab4StandardCraftingRecipesIdentifierList.clear();
//		this.tab1SpecialCraftingRecipesIdentifierList.clear();
//		this.tab2SpecialCraftingRecipesIdentifierList.clear();
//		this.tab3SpecialCraftingRecipesIdentifierList.clear();
//		this.tab4SpecialCraftingRecipesIdentifierList.clear();
//
//		MultipleStackRecipeInput craftingInputInventory = this.getCraftingInputInventory();
//
//		this.visibleTabsData.clear();
//
//		this.activeTabsData.forEach(((identifier, activeCraftingTabData) -> {
//
//			List<VisibleRPGCraftingRecipe> newStandardRecipeList = new ArrayList<>();
//			List<VisibleRPGCraftingRecipe> newSpecialRecipeList = new ArrayList<>();
//			activeCraftingTabData.standardVisibleRPGCraftingRecipeList.forEach((visibleRPGCraftingRecipe -> {
//				if (visibleRPGCraftingRecipe.matches(craftingInputInventory) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) { // TODO convert server config settings to tab settings
//					newStandardRecipeList.add(visibleRPGCraftingRecipe);
//				}
//			}));
//			activeCraftingTabData.specialVisibleRPGCraftingRecipeList.forEach((visibleRPGCraftingRecipe -> {
//				if (visibleRPGCraftingRecipe.matches(craftingInputInventory) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) {
//					newSpecialRecipeList.add(visibleRPGCraftingRecipe);
//				}
//			}));
//			this.visibleTabsData.put(identifier, new ActiveCraftingTabData(activeCraftingTabData.activeRPGCraftingBenchTab, newStandardRecipeList, newSpecialRecipeList));
//			RPGCraftingRecipe rpgCraftingRecipe = rpgCraftingRecipeEntry.value();
//			Optional<RPGCraftingRecipe.RPGRecipeCategory> optionalRPGRecipeCategory = rpgCraftingRecipe.recipeCategory;
//			if (optionalRPGRecipeCategory.isEmpty()) {
//				continue;
//			}
//			Identifier tabIdentifier = optionalRPGRecipeCategory.get().tabIdentifier();
//			ActiveCraftingTabData activeCraftingTabData = this.activeTabsData.get(tabIdentifier);
//			int tab = rpgCraftingRecipe.tab;
//			int level = rpgCraftingRecipe.level;
//			RecipeType recipeType = RecipeType.valueOf(rpgCraftingRecipe.recipeType);
//			if ((!this.isolated || this.currentTab == 1) && tab == TAB_1 && this.tabLevels[0] >= level) {
//				if (recipeType == RecipeType.STANDARD) {
//					this.tab1StandardCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				} else if (rpgCraftingRecipeEntry.value().matches(craftingInputInventory, world) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) {
//					this.tab1SpecialCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				}
//			} else if ((!this.isolated || this.currentTab == 2) && tab == TAB_2 && this.tabLevels[1] >= level) {
//				if (recipeType == RecipeType.STANDARD) {
//					this.tab2StandardCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				} else if (rpgCraftingRecipeEntry.value().matches(craftingInputInventory, world) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) {
//					this.tab2SpecialCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				}
//			} else if ((!this.isolated || this.currentTab == 3) && tab == TAB_3 && this.tabLevels[2] >= level) {
//				if (recipeType == RecipeType.STANDARD) {
//					this.tab3StandardCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				} else if (rpgCraftingRecipeEntry.value().matches(craftingInputInventory, world) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) {
//					this.tab3SpecialCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				}
//			} else if ((!this.isolated || this.currentTab == 4) && tab == TAB_4 && this.tabLevels[3] >= level) {
//				if (recipeType == RecipeType.STANDARD) {
//					this.tab4StandardCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				} else if (rpgCraftingRecipeEntry.value().matches(craftingInputInventory, world) || RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get()) {
//					this.tab4SpecialCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//				}
//			}
//		}));
//	}

	public record ActiveCraftingTabData(

			ActiveRPGCraftingBenchTab activeRPGCraftingBenchTab,
			List<VisibleRPGCraftingRecipe> standardVisibleRPGCraftingRecipeList,
			List<VisibleRPGCraftingRecipe> specialVisibleRPGCraftingRecipeList
	) {

//		public static ActiveCraftingTabData DEFAULT = new ActiveCraftingTabData(0, List.of(), List.of());

		public static final StreamCodec<RegistryFriendlyByteBuf, ActiveCraftingTabData> STREAM_CODEC = StreamCodec.ofMember(ActiveCraftingTabData::write, ActiveCraftingTabData::new);

		public ActiveCraftingTabData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ActiveRPGCraftingBenchTab.STREAM_CODEC.decode(registryByteBuf),
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf),
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			ActiveRPGCraftingBenchTab.STREAM_CODEC.encode(registryByteBuf, this.activeRPGCraftingBenchTab);
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.standardVisibleRPGCraftingRecipeList);
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.specialVisibleRPGCraftingRecipeList);
		}

	}

	public record ActiveStashTabData(
			RPGStashTab.Display display,
			int containerSize,
			int visibleSlots
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, ActiveStashTabData> STREAM_CODEC = StreamCodec.ofMember(ActiveStashTabData::write, ActiveStashTabData::new);

		public ActiveStashTabData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					RPGStashTab.Display.STREAM_CODEC.decode(registryByteBuf),
					ByteBufCodecs.INT.decode(registryByteBuf),
					ByteBufCodecs.INT.decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			RPGStashTab.Display.STREAM_CODEC.encode(registryByteBuf, this.display);
			ByteBufCodecs.INT.encode(registryByteBuf, this.containerSize);
			ByteBufCodecs.INT.encode(registryByteBuf, this.visibleSlots);
		}

	}

	public record CraftingBenchBlockData(
//			BlockPos blockPos,
			Identifier initialTab,
			Object2ObjectOpenHashMap<Identifier, ActiveCraftingTabData> activeTabsData,
			Object2ObjectOpenHashMap<Identifier, ActiveStashTabData> activeStashTabsData,
//			List<RecipeEntry<RPGCraftingRecipe>> recipeEntryList,
			boolean isolated
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, CraftingBenchBlockData> STREAM_CODEC = StreamCodec.ofMember(CraftingBenchBlockData::write, CraftingBenchBlockData::new);

		public CraftingBenchBlockData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
//					registryByteBuf.readBlockPos(),
					Identifier.STREAM_CODEC.decode(registryByteBuf),
//					registryByteBuf.readByte(),
//					registryByteBuf.readByte(),
//					registryByteBuf.readVarIntArray(),
//					ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.INT).decode(registryByteBuf),
					ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveCraftingTabData.STREAM_CODEC).decode(registryByteBuf),
					ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveStashTabData.STREAM_CODEC).decode(registryByteBuf),
					registryByteBuf.readBoolean()
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
//			registryByteBuf.writeBlockPos(blockPos);
//			registryByteBuf.writeInt(this.initialTab);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.initialTab);
//			registryByteBuf.writeByte(this.tabProvidersInReach);
//			registryByteBuf.writeByte(this.storageProvidersInReach);
//			registryByteBuf.writeVarIntArray(this.tabLevels);
//			ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.INT).encode((ByteBuf) registryByteBuf, (Object2ObjectOpenHashMap<Identifier, Integer>) this.activeTabs);
			ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveCraftingTabData.STREAM_CODEC).encode(registryByteBuf, this.activeTabsData);
			ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveStashTabData.STREAM_CODEC).encode(registryByteBuf, this.activeStashTabsData);
//			registryByteBuf.writeCollection(this.recipeEntryList, RecipeEntry<RPGCraftingRecipe>.PACKET_CODEC);
			registryByteBuf.writeBoolean(this.isolated);
		}

	}

	// TODO move into RPGCraftingRecipe
	public enum RecipeType implements StringRepresentable {
		STANDARD("standard"),
		SPECIAL("special");

		private final String name;

		RecipeType(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}

		public static final Codec<RecipeType> CODEC = Codec.STRING.xmap(RecipeType::valueOf, Enum::name);

//		public static Optional<RecipeType> byName(String name) {
//			return Arrays.stream(RecipeType.values()).filter(recipeType -> recipeType.getSerializedName().equals(name)).findFirst();
//		}
//
//		public Component asText() {
//			return Component.translatable("gui.crafting_bench_block.recipeType." + this.name);
//		}
	}
}
