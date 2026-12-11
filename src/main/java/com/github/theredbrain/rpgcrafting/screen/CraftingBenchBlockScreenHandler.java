package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.ActiveRPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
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
	private final Map<Identifier, ActiveCraftingTabData> visibleTabsData = new HashMap<>();
	private final Set<Identifier> activeStashTabs = new HashSet<>();
	private final boolean isolated;
//	private final DataSlot selectedRecipe = DataSlot.standalone();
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
	private final PlayerEnderChestContainer enderChestInventory;
	private final SimpleContainer upgradedItemInventory;
	private final SimpleContainer stashInventory;
//	private final SimpleContainer craftingResultInventory;
//	private final SimpleContainer craftingResultIngredientsInventory;

	public CraftingBenchBlockScreenHandler(int syncId, Inventory playerInventory, CraftingBenchBlockData data) {

		this(syncId, playerInventory, playerInventory.player.getEnderChestInventory(), ((DuckPlayerEntityMixin) playerInventory.player).rpgcrafting$getStashInventory(), data.initialTab, data.activeTabsData, data.activeStashTabs, data.isolated);
	}

	public CraftingBenchBlockScreenHandler(int syncId, Inventory playerInventory, PlayerEnderChestContainer enderChestInventory, SimpleContainer stashInventory, Identifier initialTab, Map<Identifier, ActiveCraftingTabData> activeTabsData,  Set<Identifier> activeStashTabs, boolean isolated) {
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
		this.activeStashTabs.addAll(activeStashTabs);
		this.isolated = isolated;
		this.enderChestInventory = enderChestInventory;
		this.stashInventory = stashInventory;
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
//		// stash area 0: 36 - 41
//		for (i = 0; i < 6; ++i) {
//			this.addSlot(new Slot(enderChestInventory, i, 170 + i * 18, 19));
//		}
//		// stash area 1: 42 - 49
//		for (i = 0; i < 2; ++i) {
//			for (int j = 0; j < 4; ++j) {
//				this.addSlot(new Slot(stashInventory, j + i * 4, 206 + j * 18, 42 + i * 18));
//			}
//		}
//		// stash area 2: 50 - 61
//		for (i = 0; i < 3; ++i) {
//			for (int j = 0; j < 4; ++j) {
//				this.addSlot(new Slot(stashInventory, 8 + j + i * 4, 206 + j * 18, 83 + i * 18));
//			}
//		}
//		// stash area 3: 62 - 75
//		for (i = 0; i < 2; ++i) {
//			for (int j = 0; j < 7; ++j) {
//				this.addSlot(new Slot(stashInventory, 20 + j + i * 7, 69 + j * 18, 42 + i * 18));
//			}
//		}
//		// stash area 4: 76 - 96
//		for (i = 0; i < 3; ++i) {
//			for (int j = 0; j < 7; ++j) {
//				this.addSlot(new Slot(enderChestInventory, 6 + j + i * 7, 69 + j * 18, 83 + i * 18));
//			}
//		}

//		// crafting result slots 97
//		this.addSlot(new RPGCraftingResultSlot(this.craftingResultInventory, 0, 135, 22));
//
//		// crafting ingredient slots 98 - 105
//		for (i = 0; i < this.craftingResultIngredientsInventory.getContainerSize(); ++i) {
//			this.addSlot(new RPGCraftingResultSlot(this.craftingResultIngredientsInventory, i, 135 + (i * 18), 92));
//		}

		// Inventory Size Attributes compatibility
		int activeHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}

//		this.addDataSlot(this.selectedRecipe);
//		this.selectedRecipe.set(-1);
		this.addDataSlot(this.shouldScreenCalculateCraftingStatus);
		this.shouldScreenCalculateCraftingStatus.set(0);
//		this.populateRecipeLists();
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

	public void toggleUpgradedItemContainer(final Player player, boolean enableSlot) {
		if (enableSlot) {
			((SlotCustomization)this.slots.get(36)).slotcustomizationapi$setDisabledOverride(true);
		} else {
			if (!player.level().isClientSide()) {
				this.clearContainer(player, this.getUpgradedItemInventory());
			}
			((SlotCustomization)this.slots.get(36)).slotcustomizationapi$setDisabledOverride(false);
		}
		this.shouldScreenCalculateCraftingStatus.set(1);
	}

	//region getter/setter

//	public int[] getTabLevels() {
//		return tabLevels;
//	}

//	public int getSelectedRecipe() {
//		return this.selectedRecipe.get();
//	}
//
//	public void setSelectedRecipe(int newSelectedRecipe) {
//		this.selectedRecipe.set(newSelectedRecipe);
//	}

	public PlayerEnderChestContainer getEnderChestInventory() {
		return this.enderChestInventory;
	}

	public SimpleContainer getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public SimpleContainer getStashInventory() {
		return this.stashInventory;
	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	public Map<Identifier, ActiveCraftingTabData> getActiveTabsData() {
		return this.activeTabsData;
	}

	public Map<Identifier, ActiveCraftingTabData> getVisibleTabsData() {
		return this.visibleTabsData;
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

//	public List<VisibleRPGCraftingRecipe> getCurrentCraftingRecipesList() {
//		ActiveCraftingTabData activeCraftingTabData = this.visibleTabsData.get(this.currentTab);
//		if (activeCraftingTabData != null) {
//			return this.currentRecipeType == RecipeType.SPECIAL ? activeCraftingTabData.specialVisibleRPGCraftingRecipeList : activeCraftingTabData.standardVisibleRPGCraftingRecipeList;
//		}
//		return List.of();
//	}

	public int shouldScreenCalculateCraftingStatus() {
		return this.shouldScreenCalculateCraftingStatus.get();
	}

	public void setShouldScreenCalculateCraftingStatus(int shouldScreenCalculateCraftingStatus) {
		this.shouldScreenCalculateCraftingStatus.set(shouldScreenCalculateCraftingStatus);
	}

	// TODO stash tabs
	public MultipleStackRecipeInput getCraftingInputInventory() {

		int playerHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);

		int playerInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);

//		int stash0InventorySize = useStashForCrafting && this.isStorageArea0ProviderInReach ? 6 : 0;
//
//		int stash1InventorySize = useStashForCrafting && this.isStorageArea1ProviderInReach ? 8 : 0;
//
//		int stash2InventorySize = useStashForCrafting && this.isStorageArea2ProviderInReach ? 12 : 0;
//
//		int stash3InventorySize = useStashForCrafting && this.isStorageArea3ProviderInReach ? 14 : 0;
//
//		int stash4InventorySize = useStashForCrafting && this.isStorageArea4ProviderInReach ? 21 : 0;

		SimpleContainer craftingInputInventory = new SimpleContainer(
				1
						+ playerHotbarSize
						+ playerInventorySize
//						+ stash0InventorySize
//						+ stash1InventorySize
//						+ stash2InventorySize
//						+ stash3InventorySize
//						+ stash4InventorySize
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

//		for (j = 0; j < stash0InventorySize; j++) {
//			craftingInputInventory.setItem(k + j, this.getEnderChestInventory().getItem(j).copy());
//		}
//		k = k + stash0InventorySize;
//
//		for (j = 0; j < stash1InventorySize; j++) {
//			craftingInputInventory.setItem(k + j, this.getStashInventory().getItem(j).copy());
//		}
//		k = k + stash1InventorySize;
//
//		for (j = 0; j < stash2InventorySize; j++) {
//			craftingInputInventory.setItem(k + j, this.getStashInventory().getItem(8 + j).copy());
//		}
//		k = k + stash2InventorySize;
//
//		for (j = 0; j < stash3InventorySize; j++) {
//			craftingInputInventory.setItem(k + j, this.getStashInventory().getItem(20 + j).copy());
//		}
//		k = k + stash3InventorySize;
//
//		for (j = 0; j < stash4InventorySize; j++) {
//			craftingInputInventory.setItem(k + j, this.getEnderChestInventory().getItem(6 + j).copy());
//		}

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

	public record CraftingBenchBlockData(
//			BlockPos blockPos,
			Identifier initialTab,
			Object2ObjectOpenHashMap<Identifier, ActiveCraftingTabData> activeTabsData,
			HashSet<Identifier> activeStashTabs,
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
					new HashSet<>(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf)),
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
			Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.activeStashTabs.stream().toList());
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
