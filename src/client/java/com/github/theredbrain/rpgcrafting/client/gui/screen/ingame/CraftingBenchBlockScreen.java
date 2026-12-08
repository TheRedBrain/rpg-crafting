package com.github.theredbrain.rpgcrafting.client.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.client.gui.components.ItemButton;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.entity.DataAttachmentHelper;
import com.github.theredbrain.rpgcrafting.network.packet.CraftFromCraftingBenchPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleUseStashForCraftingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateCraftingBenchScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class CraftingBenchBlockScreen extends AbstractContainerScreen<CraftingBenchBlockScreenHandler> {
	private static final Component TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_use_stash_for_crafting_button_label.on");
	private static final Component TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_use_stash_for_crafting_button_label.off");
	private static final Component TOGGLE_TAB_1_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.tab_1_tooltip");
	private static final Component TOGGLE_TAB_2_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.tab_2_tooltip");
	private static final Component TOGGLE_TAB_3_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.tab_3_tooltip");
	private static final Component TOGGLE_TAB_4_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.tab_4_tooltip");
	private static final Component TOGGLE_STORAGE_TAB_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.stash_tooltip");
	private static final Component TOGGLE_STANDARD_CRAFTING_TAB_1_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_standard_crafting_button_label.1");
	private static final Component TOGGLE_STANDARD_CRAFTING_TAB_2_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_standard_crafting_button_label.2");
	private static final Component TOGGLE_STANDARD_CRAFTING_TAB_3_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_standard_crafting_button_label.3");
	private static final Component TOGGLE_STANDARD_CRAFTING_TAB_4_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_standard_crafting_button_label.4");
	private static final Component TOGGLE_SPECIAL_CRAFTING_TAB_1_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_special_crafting_button_label.1");
	private static final Component TOGGLE_SPECIAL_CRAFTING_TAB_2_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_special_crafting_button_label.2");
	private static final Component TOGGLE_SPECIAL_CRAFTING_TAB_3_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_special_crafting_button_label.3");
	private static final Component TOGGLE_SPECIAL_CRAFTING_TAB_4_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.toggle_special_crafting_button_label.4");
	private static final Component STANDARD_CRAFT_TAB_1_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.standard_craft_button_label.1");
	private static final Component STANDARD_CRAFT_TAB_2_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.standard_craft_button_label.2");
	private static final Component STANDARD_CRAFT_TAB_3_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.standard_craft_button_label.3");
	private static final Component STANDARD_CRAFT_TAB_4_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.standard_craft_button_label.4");
	private static final Component SPECIAL_CRAFT_TAB_1_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.special_craft_button_label.1");
	private static final Component SPECIAL_CRAFT_TAB_2_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.special_craft_button_label.2");
	private static final Component SPECIAL_CRAFT_TAB_3_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.special_craft_button_label.3");
	private static final Component SPECIAL_CRAFT_TAB_4_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.special_craft_button_label.4");
	private static final Identifier RECIPE_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
	private static final Identifier RECIPE_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
	private static final Identifier RECIPE_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("container/slot");
	public static final Identifier STORAGE_TAB_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/storage_tab_background.png");
	public static final Identifier STASH_AREA_0_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/stash_area_0_background.png");
	public static final Identifier STASH_AREA_1_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/stash_area_1_background.png");
	public static final Identifier STASH_AREA_2_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/stash_area_2_background.png");
	public static final Identifier STASH_AREA_3_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/stash_area_3_background.png");
	public static final Identifier STASH_AREA_4_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/stash_area_4_background.png");
	private static final Identifier SCROLLER_VERTICAL_6_7_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7");
	private static final Identifier SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7_disabled");
	private final int hotbarSize;
	private final int inventorySize;
	private int recipeFieldHeight = 4;
	private int recipeFieldWidth = 3;
	private SlotDisplay resultDisplay = SlotDisplay.Empty.INSTANCE;
	private final List<SlotDisplay> ingredientDisplayList = new ArrayList<>();

	private List<VisibleRPGCraftingRecipe> recipeList = new ArrayList<>();
	private List<MutablePair<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData>> activeCraftingTabList = new ArrayList<>();
	private List<MutablePair<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData>> visibleCraftingTabList = new ArrayList<>();
	private final Map<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> visibleTabsData = new HashMap<>();

	private Button toggleUseStashForCraftingButton;

	private ItemButton toggleTab1Button;
	private ItemButton toggleTab2Button;
	private ItemButton toggleTab3Button;
	private ItemButton toggleTab4Button;
	private ItemButton toggleTab5Button;
	private Button toggleStorageTabButton;
	private Button toggleStandardCraftingButton;
	private Button toggleSpecialCraftingButton;
	private Button craftButton;
	private int currentTabIndex;
	private Component modifiedTitle;

	private MutableComponent craftingResultDescription = Component.empty();

	private float recipeListScrollAmount = 0.0f;
	private boolean recipeListMouseClicked = false;
	private int recipeListScrollPosition = 0;
	private int selectedRecipe = -1;
	private int oldRecipeListHash = 0;
	private float craftingTabListScrollAmount = 0.0f;
	private boolean craftingTabListMouseClicked = false;
	private int craftingTabListScrollPosition = 0;
	private boolean useStashForCrafting;
	private boolean isStashTabActive;
	private boolean isSearchBarEnabled;
	private boolean isIsolated;
	private boolean isStandardRecipe;
	private boolean showUnaffordableRecipes;
	private final Player playerEntity;

	public CraftingBenchBlockScreen(CraftingBenchBlockScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title, 284, 233);
		this.playerEntity = inventory.player;
		this.hotbarSize = RPGCrafting.getActiveHotbarSize(inventory.player);
		this.inventorySize = RPGCrafting.getActiveInventorySize(inventory.player);
		this.modifiedTitle = title.copy();
		this.isSearchBarEnabled = RPGCraftingClient.CLIENT_CONFIG.enable_recipe_search_bar.get();
	}

	private int getCurrentTabFromIdentifier(Identifier identifier) {
		for (int i = 0; i < this.activeCraftingTabList.size(); i++) {
			if (this.activeCraftingTabList.get(i).left.equals(identifier)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	protected void init() {
		this.inventoryLabelX = 62;
		this.inventoryLabelY = 139;
		super.init();


		this.activeCraftingTabList = this.menu.getActiveCraftingTabList();
		this.currentTabIndex = this.getCurrentTabFromIdentifier(this.menu.getInitialTab());
		this.isStashTabActive = this.menu.isStashTabActive();
		this.isIsolated = this.menu.isolated();
		this.isStandardRecipe = true;
		this.showUnaffordableRecipes = true; // TODO toggle with button

		if (this.isIsolated) {
			this.recipeFieldHeight = 4;
			this.recipeFieldWidth = 6;
		} else {
			this.recipeFieldHeight = 4;
			this.recipeFieldWidth = 3;
		}

//		this.isStorageArea0ProviderInReach = this.menu.isStorageArea0ProviderInReach();
//		this.isStorageArea1ProviderInReach = this.menu.isStorageArea1ProviderInReach();
//		this.isStorageArea2ProviderInReach = this.menu.isStorageArea2ProviderInReach();
//		this.isStorageArea3ProviderInReach = this.menu.isStorageArea3ProviderInReach();
//		this.isStorageArea4ProviderInReach = this.menu.isStorageArea4ProviderInReach();

		this.useStashForCrafting = DataAttachmentHelper.getUseStashForCraftingDataAttachment(this.playerEntity);
		this.toggleUseStashForCraftingButton = this.addRenderableWidget(Button.builder(useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT, button -> this.toggleUseStorageForCrafting()).bounds(this.leftPos + 61, this.topPos + 17, 104, 20).build());

		this.toggleTab1Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(0)).dimensions(this.leftPos + 7, this.topPos + 17, this.shouldScrollCraftingTabList() ? 41 : 50, 20).build());
		this.toggleTab1Button.setTooltip(Tooltip.create(TOGGLE_TAB_1_BUTTON_LABEL_TEXT));

		this.toggleTab2Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(1)).dimensions(this.leftPos + 7, this.topPos + 41, this.shouldScrollCraftingTabList() ? 41 : 50, 20).build());
		this.toggleTab2Button.setTooltip(Tooltip.create(TOGGLE_TAB_2_BUTTON_LABEL_TEXT));

		this.toggleTab3Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(2)).dimensions(this.leftPos + 7, this.topPos + 65, this.shouldScrollCraftingTabList() ? 41 : 50, 20).build());
		this.toggleTab3Button.setTooltip(Tooltip.create(TOGGLE_TAB_3_BUTTON_LABEL_TEXT));

		this.toggleTab4Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(3)).dimensions(this.leftPos + 7, this.topPos + 89, this.shouldScrollCraftingTabList() ? 41 : 50, 20).build());
		this.toggleTab4Button.setTooltip(Tooltip.create(TOGGLE_TAB_4_BUTTON_LABEL_TEXT));

		this.toggleTab5Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(4)).dimensions(this.leftPos + 7, this.topPos + 116, this.shouldScrollCraftingTabList() ? 41 : 50, 20).build());

		this.toggleStorageTabButton = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.storage_tab_display_item.get()).getDefaultInstance())), button -> this.toggleTab(-1)).dimensions(this.leftPos + 7, this.topPos + 116, 50, 20).build());
		this.toggleStorageTabButton.setTooltip(Tooltip.create(TOGGLE_STORAGE_TAB_BUTTON_LABEL_TEXT));

		this.toggleStandardCraftingButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.toggleRecipeType(true)).bounds(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61, this.topPos + 17, this.isIsolated ? 119 : 65, 20).build());
		this.toggleSpecialCraftingButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.toggleRecipeType(false)).bounds(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61, this.topPos + 41, this.isIsolated ? 119 : 65, 20).build());
		this.craftButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.craft()).bounds(this.leftPos + 130, this.topPos + 116, 147, 20).build());

		this.populateRecipeLists();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.menu.shouldScreenCalculateCraftingStatus() != 0) {
			ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
					0
			));
			this.populateRecipeLists();
		}
	}

	private void populateRecipeLists() {

		MultipleStackRecipeInput craftingInputInventory = this.menu.getCraftingInputInventory();

		this.visibleCraftingTabList.clear();

		for (MutablePair<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> mutablePair : this.activeCraftingTabList) {

			List<VisibleRPGCraftingRecipe> newStandardRecipeList = new ArrayList<>();
			List<VisibleRPGCraftingRecipe> newSpecialRecipeList = new ArrayList<>();
			mutablePair.right.standardVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
				if (visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) { // TODO convert server config settings to tab settings
					newStandardRecipeList.add(visibleRPGCraftingRecipe);
				}
			}));
			mutablePair.right.specialVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
				if (visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) {
					newSpecialRecipeList.add(visibleRPGCraftingRecipe);
				}
			}));
			this.visibleCraftingTabList.add(new MutablePair<>(mutablePair.left, new CraftingBenchBlockScreenHandler.ActiveCraftingTabData(mutablePair.right.activeRPGCraftingBenchTab(), newStandardRecipeList, newSpecialRecipeList)));
		}

		this.updateRecipeList();
	}

	// TODO search field filtering
	private void updateRecipeList() {
		this.oldRecipeListHash = this.recipeList.hashCode();
		this.recipeList.clear();
		if (this.currentTabIndex >= 0 && this.currentTabIndex < this.visibleCraftingTabList.size()) {
			CraftingBenchBlockScreenHandler.ActiveCraftingTabData activeCraftingTabData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
			if (activeCraftingTabData != null) {
				this.recipeList.addAll(this.isStandardRecipe ? activeCraftingTabData.standardVisibleRPGCraftingRecipeList() : activeCraftingTabData.specialVisibleRPGCraftingRecipeList());
			}
		}
		updateWidgets();
	}

	private void updateWidgets() {

		this.modifiedTitle = getModifiedTitle();

		// TODO disable stash tab slots
//		for (int i = 36; i < 97; i++) {
//			boolean showStorageSlots = this.currentTab < 0;
//			if (i < 42) {
//				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea0ProviderInReach));
//			} else if (i < 50) {
//				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea1ProviderInReach));
//			} else if (i < 62) {
//				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea2ProviderInReach));
//			} else if (i < 76) {
//				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea3ProviderInReach));
//			} else {
//				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea4ProviderInReach));
//			}
//		}

		this.toggleUseStashForCraftingButton.visible = false;

		this.toggleStandardCraftingButton.visible = false;
		this.toggleSpecialCraftingButton.visible = false;
		this.craftButton.visible = false;

		this.toggleTab1Button.visible = false;
		this.toggleTab2Button.visible = false;
		this.toggleTab3Button.visible = false;
		this.toggleTab4Button.visible = false;
		this.toggleTab5Button.visible = false;

		if (!this.isIsolated) {

			this.toggleStorageTabButton.visible = this.menu.isStashTabActive();

			this.toggleStorageTabButton.active = this.currentTabIndex >= 0;

			for (int i = this.craftingTabListScrollPosition; i < Math.min(this.craftingTabListScrollPosition + (this.isStashTabActive ? 4 : 5), this.visibleCraftingTabList.size()); i++) {
				MutablePair<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> pair = this.visibleCraftingTabList.get(i);
				int index = i - this.craftingTabListScrollPosition;
				if (index == 0) {
					this.toggleTab1Button.visible = true;
					this.toggleTab1Button.active = this.currentTabIndex != i;
					this.toggleTab1Button.setItemStack(Optional.of(pair.right.activeRPGCraftingBenchTab().display().displayStack()));
					this.toggleTab1Button.setTooltip(Tooltip.create(pair.right.activeRPGCraftingBenchTab().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 1) {
					this.toggleTab2Button.visible = true;
					this.toggleTab2Button.active = this.currentTabIndex != i;
					this.toggleTab2Button.setItemStack(Optional.of(pair.right.activeRPGCraftingBenchTab().display().displayStack()));
					this.toggleTab2Button.setTooltip(Tooltip.create(pair.right.activeRPGCraftingBenchTab().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 2) {
					this.toggleTab3Button.visible = true;
					this.toggleTab3Button.active = this.currentTabIndex != i;
					this.toggleTab3Button.setItemStack(Optional.of(pair.right.activeRPGCraftingBenchTab().display().displayStack()));
					this.toggleTab3Button.setTooltip(Tooltip.create(pair.right.activeRPGCraftingBenchTab().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 3) {
					this.toggleTab4Button.visible = true;
					this.toggleTab4Button.active = this.currentTabIndex != i;
					this.toggleTab4Button.setItemStack(Optional.of(pair.right.activeRPGCraftingBenchTab().display().displayStack()));
					this.toggleTab4Button.setTooltip(Tooltip.create(pair.right.activeRPGCraftingBenchTab().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 4) {
					this.toggleTab5Button.visible = true;
					this.toggleTab5Button.active = this.currentTabIndex != i;
					this.toggleTab5Button.setItemStack(Optional.of(pair.right.activeRPGCraftingBenchTab().display().displayStack()));
					this.toggleTab5Button.setTooltip(Tooltip.create(pair.right.activeRPGCraftingBenchTab().display().tabButtonTooltipLabel().getStyledComponent()));
				}
			}
		}

		if (this.currentTabIndex >= 0 && this.currentTabIndex < this.visibleCraftingTabList.size()) {

			MutablePair<Identifier, CraftingBenchBlockScreenHandler.ActiveCraftingTabData> currentTab = this.visibleCraftingTabList.get(this.currentTabIndex);

			if (currentTab.right.activeRPGCraftingBenchTab().specialCraftingEnabled()) {
				this.toggleStandardCraftingButton.visible = true;
				this.toggleSpecialCraftingButton.visible = true;
				this.toggleStandardCraftingButton.active = !this.isStandardRecipe;
				this.toggleSpecialCraftingButton.active = this.isStandardRecipe;

				this.toggleStandardCraftingButton.setX(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61);
				this.toggleStandardCraftingButton.setWidth(this.isIsolated ? 117 : 63);

				this.toggleSpecialCraftingButton.setX(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61);
				this.toggleSpecialCraftingButton.setWidth(this.isIsolated ? 117 : 63);
			}
			this.craftButton.visible = true;

			this.toggleStandardCraftingButton.setMessage(currentTab.right.activeRPGCraftingBenchTab().display().toggleStandardCraftingLabel().getStyledComponent());
			this.toggleSpecialCraftingButton.setMessage(currentTab.right.activeRPGCraftingBenchTab().display().toggleSpecialCraftingLabel().getStyledComponent());
			this.craftButton.setMessage(this.isStandardRecipe ? currentTab.right.activeRPGCraftingBenchTab().display().standardCraftingButtonLabel().getStyledComponent() : currentTab.right.activeRPGCraftingBenchTab().display().specialCraftingButtonLabel().getStyledComponent());

		} else {

			this.toggleUseStashForCraftingButton.setMessage(this.useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT);
			this.toggleUseStashForCraftingButton.visible = true;

		}

		this.calculateCraftingStatus();
//		this.scrollPosition = 0;
//		this.scrollAmount = 0.0f;
	}

	private void toggleUseStorageForCrafting() {
		this.useStashForCrafting = !this.useStashForCrafting;
		ClientPlayNetworking.send(new ToggleUseStashForCraftingPacket(
				this.useStashForCrafting
		));

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void toggleTab(int buttonIndex) {
		this.currentTabIndex = buttonIndex;
		this.isStandardRecipe = true;
		this.selectedRecipe = -1;

		// TODO toggle slot overrides

		this.updateRecipeList();
	}

	private void toggleRecipeType(boolean isStandard) {
		this.isStandardRecipe = isStandard;
		this.selectedRecipe = -1;

		this.updateRecipeList();
	}

	private void craft() {
		if (this.selectedRecipe < this.recipeList.size()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
			ClientPlayNetworking.send(new CraftFromCraftingBenchPacket(
					this.recipeList.get(this.selectedRecipe).recipeIdentifier()
			));
		}
	}

	private void calculateCraftingStatus() {
		if (this.oldRecipeListHash != this.recipeList.hashCode()) {
			this.selectedRecipe = -1;
			this.recipeListScrollPosition = 0;
			this.recipeListScrollAmount = 0.0f;
		}
		boolean craftButtonActive = false;
//		boolean hideCraftingResultItemStacks = true;
		if (this.currentTabIndex >= 0) {
//			Level world = this.menu.getPlayerInventory().player.level();
//			List<RecipeHolder<RPGCraftingRecipe>> activeRecipeList = this.recipeList;

//			this.menu.getCraftingResultInventory().clearContent();
//			this.menu.getCraftingResultIngredientsInventory().clearContent();

			if (this.selectedRecipe >= 0 && this.selectedRecipe < this.recipeList.size()) {

//				hideCraftingResultItemStacks = false;

//				((SlotCustomization) this.menu.slots.get(97)).slotcustomizationapi$setDisabledOverride(false);

//				RecipeHolder<RPGCraftingRecipe> craftingRecipeEntry = activeRecipeList.get(this.selectedRecipe);

//				this.menu.getCraftingResultInventory().addItem(craftingRecipeEntry.value().result.create().copy());
//
//				List<RPGCraftingRecipe.RPGItemStackIngredient> itemStackIngredients = craftingRecipeEntry.value().rpgItemStackIngredients;
//				for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : itemStackIngredients) {
//					this.menu.getCraftingResultIngredientsInventory().addItem(itemStackIngredient.itemStack().create().copy());
//				}

				VisibleRPGCraftingRecipe craftingRecipeEntry = this.recipeList.get(this.selectedRecipe);

				this.resultDisplay = new SlotDisplay.ItemStackSlotDisplay(craftingRecipeEntry.result());

				this.ingredientDisplayList.clear();
				for (RPGCraftingRecipe.RPGItemStackIngredient rpgItemStackIngredient : craftingRecipeEntry.rpgItemStackIngredients()) {
					this.ingredientDisplayList.add(new SlotDisplay.ItemStackSlotDisplay(rpgItemStackIngredient.itemStack()));
				}
				for (RPGCraftingRecipe.RPGIngredient rpgIngredient : craftingRecipeEntry.rpgIngredients()) {
					this.ingredientDisplayList.add(rpgIngredient.ingredient().display());
				}
				// TODO slotDisplays
//				List<RPGCraftingRecipe.RPGIngredient> rpgIngredients = craftingRecipeEntry.value().rpgIngredients;
//				for (RPGCraftingRecipe.RPGIngredient rpgIngredient : rpgIngredients) {
////					ItemStack[] ingredientItemStacks = rpgIngredient.ingredient().getMatchingStacks();
//					// TODO cycle through all itemStacks, eg ingredient is #minecraft:planks -> cycle through all plank types
//					Optional<Holder<Item>> optionalItem = rpgIngredient.ingredient().getMatchingItems().findFirst();
//					if (optionalItem.isPresent()) {
//						this.menu.getCraftingResultIngredientsInventory().addItem(optionalItem.get().value().getDefaultInstance().copy());
//					}
//				}
//				int ingredientAmount = 0;
//				for (ItemStack itemStack : this.menu.getCraftingResultIngredientsInventory().items) {
//					if (!itemStack.isEmpty()) {
//						ingredientAmount++;
//					}
//				}
//				// TODO scrollable list of ingredients?
//				for (int i = 0; i < 8; i++) {
//					((SlotCustomization) this.menu.slots.get(98 + i)).slotcustomizationapi$setDisabledOverride(i >= ingredientAmount);
//				}

				// recipe description
				String craftingResultDescriptionString = craftingRecipeEntry.craftingResultDescriptionString();
				MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
				if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
					newCraftingResultDescription = Component.empty();
				}
				this.craftingResultDescription = newCraftingResultDescription;

				if (craftingRecipeEntry.upgradedItemStack().isPresent()) {
					this.craftButton.setX(this.leftPos + 150);
					this.craftButton.setWidth(127);
					((SlotCustomization) this.menu.slots.get(36)).slotcustomizationapi$setDisabledOverride(false);
				} else {
					this.craftButton.setX(this.leftPos + 130);
					this.craftButton.setWidth(147);
					((SlotCustomization) this.menu.slots.get(36)).slotcustomizationapi$setDisabledOverride(true);
				}

				craftButtonActive = craftingRecipeEntry.matches(this.menu.getCraftingInputInventory());
			}
		}
		this.craftButton.active = craftButtonActive;
		for (int i = 0; i < 9; i++) {
//			((SlotCustomization) this.menu.slots.get(97 + i)).slotcustomizationapi$setDisabledOverride(hideCraftingResultItemStacks);
		}
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.recipeListMouseClicked = false;
		if (this.currentTabIndex >= 0) {
			int i = this.leftPos + (this.isIsolated ? 8 : 62);
			int j = this.topPos + 63;
			int k = this.recipeListScrollPosition + (this.recipeFieldHeight * this.recipeFieldWidth);

			for (int l = this.recipeListScrollPosition; l < k; ++l) {
				int m = l - this.recipeListScrollPosition;
				double d = event.x() - (double) (i + m % this.recipeFieldWidth * 18);
				double e = event.y() - (double) (j + m / this.recipeFieldWidth * 18);
				if (d >= 0.0 && e >= 0.0 && d < 18.0 && e < 18.0) {
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
					if (this.isInBounds(l - this.recipeListScrollPosition)) {
						this.selectedRecipe = l;
					} else {
						this.selectedRecipe = -1;
					}

					this.calculateCraftingStatus();
					return true;
				}
			}

			i = this.leftPos + 119;
			j = this.topPos + 63;
			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + 72)) {
				this.recipeListMouseClicked = true;
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double offsetX, double offsetY) {
		if (this.recipeListMouseClicked && this.shouldScrollRecipeList()) {
			int i = this.topPos + 62;
			int j = i + 54;
			this.recipeListScrollAmount = ((float) offsetY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) this.getMaxRecipeListScroll())/* + 0.5*/) * this.recipeFieldWidth;
			return true;
		} else if (this.craftingTabListMouseClicked && this.shouldScrollCraftingTabList()) {
			int i = this.topPos + 62;
			int j = i + 54;
			this.recipeListScrollAmount = ((float) offsetY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) this.getMaxRecipeListScroll())/* + 0.5*/) * this.recipeFieldWidth;
			return true;
		} else {
			return super.mouseDragged(event, offsetX, offsetY);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		// TODO check mouse position
		if (this.shouldScrollRecipeList()) {
			int i = this.getMaxRecipeListScroll();
			float f = (float) verticalAmount / (float) i;
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount - f, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) i)/* + 0.5*/) * this.recipeFieldWidth;
		}

		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics, final int xm, final int ym) {
		graphics.text(this.font, this.modifiedTitle, this.titleLabelX, this.titleLabelY, -12566464, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
	}

	private Component getModifiedTitle() {
		if (this.currentTabIndex < 0) {
			return Component.translatable("gui.crafting_bench.stash_title");
		} else {
			if (this.currentTabIndex < this.visibleCraftingTabList.size()) {
				CraftingBenchBlockScreenHandler.ActiveCraftingTabData activeCraftingTabData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
				if (activeCraftingTabData != null) {
					RPGCraftingBenchTab.Display.Label label = activeCraftingTabData.activeRPGCraftingBenchTab().display().title().copy();
					ChatFormatting[] chatFormattings = new ChatFormatting[label.formatting().size()];
					for (int i = 0; i < label.formatting().size(); i++) {
						chatFormattings[i] = label.formatting().get(i);
					}
					MutableComponent component = Component.translatable("gui.crafting_bench.modified_title", Component.translatable(label.labelString()), activeCraftingTabData.activeRPGCraftingBenchTab().level()).withStyle(chatFormattings);
					if (!label.hasShadow()) {
						component.withoutShadow();
					}
					return component;
				}
			}
			return this.title;
		}
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x = this.leftPos;
		int y = this.topPos;
		int k;
		int m;
		if (this.currentTabIndex < 0) {
			// TODO render current stash tab background
//			graphics.blit(RenderPipelines.GUI_TEXTURED, STORAGE_TAB_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
//			if (this.isStorageArea0ProviderInReach) {
//				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_0_BACKGROUND_TEXTURE, x + 169, y + 18, 0, 0, 108, 18, 108, 18);
//			}
//			if (this.isStorageArea1ProviderInReach) {
//				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_1_BACKGROUND_TEXTURE, x + 205, y + 41, 0, 0, 72, 36, 72, 36);
//			}
//			if (this.isStorageArea2ProviderInReach) {
//				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_2_BACKGROUND_TEXTURE, x + 205, y + 82, 0, 0, 72, 54, 72, 54);
//			}
//			if (this.isStorageArea3ProviderInReach) {
//				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_3_BACKGROUND_TEXTURE, x + 68, y + 41, 0, 0, 126, 36, 126, 36);
//			}
//			if (this.isStorageArea4ProviderInReach) {
//				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_4_BACKGROUND_TEXTURE, x + 68, y + 82, 0, 0, 126, 54, 126, 54);
//			}
		} else {

			if (this.currentTabIndex < this.visibleCraftingTabList.size()) {
				CraftingBenchBlockScreenHandler.ActiveCraftingTabData activeCraftingTabData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
//			RPGCrafting.info("activeCraftingTabData: " + activeCraftingTabData);
				if (activeCraftingTabData != null) {
//				RPGCrafting.info("activeCraftingTabData != null");
					Identifier identifier = this.isIsolated ? activeCraftingTabData.activeRPGCraftingBenchTab().display().isolatedBackgroundTextureIdentifier() : activeCraftingTabData.activeRPGCraftingBenchTab().display().backgroundTextureIdentifier();
//				RPGCrafting.info("identifier: " + identifier);
					graphics.blit(RenderPipelines.GUI_TEXTURED, identifier, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
				}
			}

			this.extractRecipes(graphics, mouseX, mouseY, a);
			this.extractRecipeScroller(graphics, mouseX, mouseY, a);
			this.extractSelectedRecipe(graphics, mouseX, mouseY, a);
			if (this.shouldScrollCraftingTabList()) {
				this.extractCraftingTabsScroller(graphics, mouseX, mouseY, a);
			}
		}

		boolean showInactiveSlots = RPGCraftingClient.showInactiveInventorySlots();

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 150 + (m * 18), 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + k * 18, y + 208, 18, 18);
		}

	}

	private void extractRecipes(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x;
		int y;
		int index = 0;
		List<VisibleRPGCraftingRecipe> recipeList = this.recipeList;
		int recipeCounter = recipeList.size();
		for (int i = this.recipeListScrollPosition; i < Math.min(this.recipeListScrollPosition + (this.recipeFieldHeight * this.recipeFieldWidth), recipeCounter); i++) {
			if (i > recipeList.size()) {
				break;
			}
			VisibleRPGCraftingRecipe visibleRPGCraftingRecipe = recipeList.get(i);

			x = this.leftPos + (this.isIsolated ? 8 : 62) + (index % this.recipeFieldWidth * 18);
			y = this.topPos + 63 + (index / this.recipeFieldWidth) * 18;

			Identifier identifier;
			if (i == this.selectedRecipe) {
				identifier = RECIPE_SELECTED_TEXTURE;
			} else if (mouseX >= x && mouseY >= y && mouseX < x + 18 && mouseY < y + 18) {
				identifier = RECIPE_HIGHLIGHTED_TEXTURE;
			} else {
				identifier = RECIPE_TEXTURE;
			}
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x, y, 18, 18);
			if (mouseX >= x && mouseY >= y && mouseX < x + 16 && mouseY < y + 18) {
				graphics.requestCursor(CursorTypes.POINTING_HAND);
			}
			ItemStack resultItemStack = visibleRPGCraftingRecipe.result().create();
			graphics.item(resultItemStack, x + 1, y + 1);
//			graphics.itemDecorations(this.font, resultItemStack, x + 1, y + 1);

			index++;
		}
	}

	private void extractRecipeScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos;
		int y = this.topPos;
		int k = (int) (65.0F * this.recipeListScrollAmount);
		Identifier identifier = this.shouldScrollRecipeList() ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x + 119, y + 63 + k, 6, 7);

	}

	private void extractCraftingTabsScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos + 49;
		int y = this.topPos + 17;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.isStashTabActive ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_TEXTURE, x, y, 8, 7);
		int k = (int) (65.0F * this.craftingTabListScrollAmount);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_VERTICAL_6_7_TEXTURE, x, y + k, 6, 7);

	}

	private void extractSelectedRecipe(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos;
		int y = this.topPos;
		if (this.selectedRecipe != -1 && this.minecraft.level != null && this.selectedRecipe < recipeList.size()) {

//			ItemStack resultItemStack = this.menu.getCraftingResultInventory().getItem(0);

//			VisibleRPGCraftingRecipeListEntry visibleRPGCraftingRecipeListEntry = this.recipeList.get(this.selectedRecipe);
			ContextMap contextMap = SlotDisplayContext.fromLevel(Objects.requireNonNull(this.minecraft.level));
			ItemStack resultDisplayStack = this.resultDisplay.resolveForFirstStack(contextMap);

			Component resultName;
			int count = resultDisplayStack.getCount();
			if (count > 1 && RPGCraftingClient.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
				resultName = Component.translatable("gui.rpg_crafting.recipe_result.results_title", resultDisplayStack.getHoverName(), resultDisplayStack.getCount());
			} else {
				resultName = resultDisplayStack.getHoverName();
			}
			Integer color = resultDisplayStack.getRarity().color().getColor();
			graphics.text(this.font, resultName, x + 155, y + 26, color != null ? color : ChatFormatting.BLACK.getColor(), false);

			if (this.craftingResultDescription != Component.EMPTY) {
				graphics.textWithBackdrop(this.font, this.craftingResultDescription, x + 139, y + 42, 132, ChatFormatting.BLACK.getColor());
			}

			if (!this.ingredientDisplayList.isEmpty()) {
				graphics.text(this.font, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE), x + 135, y + 80, ChatFormatting.BLACK.getColor(), false);
			}

			for (int i = 0; i < Math.min(this.ingredientDisplayList.size(), 8); ++i) {
				ItemStack ingredientDisplayStack = this.ingredientDisplayList.get(i).resolveForFirstStack(contextMap);
				graphics.item(ingredientDisplayStack, x + 135 + (i * 18), y + 92);
				graphics.itemDecorations(this.font, ingredientDisplayStack, x + 135 + (i * 18), y + 92);
			}
		}
	}

	private boolean isInBounds(int id) {
		if (this.currentTabIndex >= 0) {
			boolean bl = id < this.recipeList.size();
			return id >= 0 && bl;
		}
		return false;
	}

	private boolean shouldScrollRecipeList() {
		return this.recipeList.size() > (this.recipeFieldHeight * this.recipeFieldWidth);
	}

	private boolean shouldScrollCraftingTabList() {
		return this.visibleCraftingTabList.size() > (this.isStashTabActive ? 4 : 5);
	}

	protected int getMaxRecipeListScroll() {
		int overflowAmount = Math.max(0, this.recipeList.size() - (this.recipeFieldWidth * this.recipeFieldHeight));
		return overflowAmount / this.recipeFieldWidth + (overflowAmount % this.recipeFieldWidth > 0 ? 1 : 0);
	}
}
