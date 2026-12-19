package com.github.theredbrain.rpgcrafting.client.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.client.compat.ModCompatibilityClientHelper;
import com.github.theredbrain.rpgcrafting.client.gui.components.ItemButton;
import com.github.theredbrain.rpgcrafting.client.multiplayer.DuckSessionSearchTreesMixin;
import com.github.theredbrain.rpgcrafting.compatibility.ModCompatibilityHelper;
import com.github.theredbrain.rpgcrafting.data.ActiveCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.CommonDataStructures;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.network.packet.CraftFromCraftingBenchPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleReverseRecipeListSortingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleShowUnaffordableRecipesPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleUseStashForCraftingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateCraftingBenchScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateRPGCraftingBenchSlotsPacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.screen.RPGCraftingMenu;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.apache.commons.lang3.tuple.MutablePair;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class RPGCraftingScreen extends AbstractContainerScreen<RPGCraftingMenu> {
	private static final int VISIBLE_STASH_TAB_BUTTONS = 5;
	private static final Component TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT = Component.translatable("gui.rpg_crafting_bench.toggle_use_stash_for_crafting_button_label.on");
	private static final Component TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT = Component.translatable("gui.rpg_crafting_bench.toggle_use_stash_for_crafting_button_label.off");
	private static final Component TOGGLE_STORAGE_TAB_BUTTON_LABEL_TEXT = Component.translatable("gui.crafting_bench.stash_tooltip");
	private static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint").withStyle(EditBox.SEARCH_HINT_STYLE);
	private static final Identifier RECIPE_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
	private static final Identifier RECIPE_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
	private static final Identifier RECIPE_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("container/slot");
	public static final Identifier DEFAULT_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/rpg_crafting/default_background.png");
	public static final Identifier DEFAULT_RECIPE_LIST_BACKGROUND_SPRITE = RPGCrafting.identifier("default_recipe_list_background");
	private static final Identifier SCROLLER_BACKGROUND_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_background");
	private static final Identifier SCROLLER_VERTICAL_6_7_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7");
	private static final Identifier SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7_disabled");
	private static final WidgetSprites SORT_ORDER_BUTTON_SPRITES = new WidgetSprites(
			RPGCrafting.identifier("sorted_naturally_reversed"),
			RPGCrafting.identifier("sorted_naturally"),
			RPGCrafting.identifier("sorted_naturally_reversed_highlighted"),
			RPGCrafting.identifier("sorted_naturally_highlighted")
	);
	private static final WidgetSprites FILTER_BUTTON_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("recipe_book/filter_disabled"),
			Identifier.withDefaultNamespace("recipe_book/filter_enabled"),
			Identifier.withDefaultNamespace("recipe_book/filter_disabled_highlighted"),
			Identifier.withDefaultNamespace("recipe_book/filter_enabled_highlighted")
	);
	private final int hotbarSize;
	private final int inventorySize;
	private final boolean isSearchBarEnabled;
	private final boolean isStashTabActive;
	private final int stashTabListSize;
	private final boolean isIsolated;
	private final boolean showStashTabListScroller;
	private final boolean showTabListScroller;

	private SlotDisplay resultDisplay = SlotDisplay.Empty.INSTANCE;
	private final List<SlotDisplay> ingredientDisplayList = new ArrayList<>();

	private final List<VisibleRPGCraftingRecipe> recipeList = new ArrayList<>();
	private final List<MutablePair<Identifier, RPGCraftingMenu.ActiveCraftingCategoryData>> activeCraftingTabList = new ArrayList<>();
	private final List<MutablePair<Identifier, RPGCraftingMenu.ActiveCraftingCategoryData>> visibleCraftingTabList = new ArrayList<>();
	private final List<MutablePair<Identifier, RPGCraftingMenu.ActiveStashTabData>> visibleStashTabList = new ArrayList<>();

	private Button toggleUseStashForCraftingButton;
	private EditBox searchBox;
	private String lastSearch = "";
	private boolean ignoreTextInput;

	private CycleButton<Boolean> toggleReverseRecipeListSortingButton;
	private CycleButton<Boolean> toggleShowUnaffordableRecipesButton;

	private ItemButton toggleTab1Button;
	private ItemButton toggleTab2Button;
	private ItemButton toggleTab3Button;
	private ItemButton toggleTab4Button;
	private ItemButton toggleTab5Button;
	private Button toggleStorageTabButton;
	private Button toggleStandardCraftingButton;
	private Button toggleSpecialCraftingButton;
	private Button craftButton;
	private ItemButton toggleStashTab1Button;
	private ItemButton toggleStashTab2Button;
	private ItemButton toggleStashTab3Button;
	private ItemButton toggleStashTab4Button;
	private ItemButton toggleStashTab5Button;
	private int currentTabIndex;
	private Component modifiedTitle;

	private Optional<MutableComponent> craftingResultDescription = Optional.empty();

	private float recipeListScrollAmount = 0.0f;
	private boolean recipeListMouseClicked = false;
	private int recipeListScrollPosition = 0;
	private int selectedRecipe = -1;
	private int oldRecipeListHash = 0;
	private float craftingTabListScrollAmount = 0.0f;
	private boolean craftingTabListMouseClicked = false;
	private int craftingTabListScrollPosition = 0;
	private float stashTabListScrollAmount = 0.0f;
	private boolean stashTabListMouseClicked = false;
	private int stashTabListScrollPosition = 0;
	private boolean useStashForCrafting;
	private boolean isStandardRecipe;
	private boolean showUnaffordableRecipes;
	private boolean reverseRecipeListSorting;
	private int recipeFieldHeight;
	private int recipeFieldWidth;
	private int recipeFieldX;
	private int recipeFieldY;

	public RPGCraftingScreen(RPGCraftingMenu handler, Inventory inventory, Component title) {
		super(handler, inventory, title, 284, 242);
		this.hotbarSize = ModCompatibilityHelper.getActiveHotbarSize(inventory.player);
		this.inventorySize = ModCompatibilityHelper.getActiveInventorySize(inventory.player);
		this.modifiedTitle = title.copy();
		this.isSearchBarEnabled = RPGCraftingConfigs.CLIENT_CONFIG.enable_recipe_search_bar.get();
		this.activeCraftingTabList.addAll(this.menu.getActiveCraftingTabList());
		this.currentTabIndex = this.getCurrentTabFromIdentifier(this.menu.getInitialTab());
		this.isStashTabActive = !this.menu.getVisibleStashTabList().isEmpty();
		this.stashTabListSize = this.menu.getVisibleStashTabList().size();
		this.showStashTabListScroller = this.menu.getVisibleStashTabList().size() > VISIBLE_STASH_TAB_BUTTONS;
		this.showTabListScroller = this.activeCraftingTabList.size() > (this.isStashTabActive ? 4 : 5);
		this.isIsolated = this.menu.isolated();
		this.isStandardRecipe = true;
		this.useStashForCrafting = this.minecraft.player != null && RPGCraftingDataAttachments.getUseStashForCraftingDataAttachment(this.minecraft.player);
		this.showUnaffordableRecipes = this.minecraft.player != null && RPGCraftingDataAttachments.getShowUnaffordableRecipesDataAttachment(this.minecraft.player);
		this.reverseRecipeListSorting = this.minecraft.player != null && RPGCraftingDataAttachments.getReverseRecipeListSortingDataAttachment(this.minecraft.player);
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
		this.inventoryLabelY = 148;
		super.init();

		this.toggleUseStashForCraftingButton = this.addRenderableWidget(Button.builder(useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT, button -> this.toggleUseStorageForCrafting()).bounds(this.leftPos + 61, this.topPos + 17, 162, 20).build());

		this.toggleTab1Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(0)).dimensions(this.leftPos + 7, this.topPos + 17, this.showTabListScroller ? 41 : 50, 20).build());

		this.toggleTab2Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(1)).dimensions(this.leftPos + 7, this.topPos + 44, this.showTabListScroller ? 41 : 50, 20).build());

		this.toggleTab3Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(2)).dimensions(this.leftPos + 7, this.topPos + 71, this.showTabListScroller ? 41 : 50, 20).build());

		this.toggleTab4Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(3)).dimensions(this.leftPos + 7, this.topPos + 98, this.showTabListScroller ? 41 : 50, 20).build());

		this.toggleTab5Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleTab(4)).dimensions(this.leftPos + 7, this.topPos + 125, this.showTabListScroller ? 41 : 50, 20).build());

		this.toggleStorageTabButton = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCraftingConfigs.SERVER_CONFIG.storage_tab_display_item.get()).getDefaultInstance())), button -> this.toggleTab(-1)).dimensions(this.leftPos + 7, this.topPos + 125, 50, 20).build());
		this.toggleStorageTabButton.setTooltip(Tooltip.create(TOGGLE_STORAGE_TAB_BUTTON_LABEL_TEXT));

		this.toggleStandardCraftingButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.toggleRecipeType(true)).bounds(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61, this.topPos + 17, this.isIsolated ? 119 : 65, 20).build());
		this.toggleSpecialCraftingButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.toggleRecipeType(false)).bounds(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61, this.topPos + 37, this.isIsolated ? 119 : 65, 20).build());

		this.toggleReverseRecipeListSortingButton = this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural_reversed"), Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural"), this.reverseRecipeListSorting)
				.withTooltip(reverseRecipeListSorting -> reverseRecipeListSorting ? Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural_reversed")) : Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural")))
				.withSprite((cycleButton, reverseRecipeListSorting) -> SORT_ORDER_BUTTON_SPRITES.get(reverseRecipeListSorting, cycleButton.isHoveredOrFocused()))
				.displayState(CycleButton.DisplayState.HIDE)
				.create(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61, this.topPos + 58, 26, 16, CommonComponents.EMPTY, (button, value) -> {
					this.toggleReverseRecipeListSorting();
				}));

		this.toggleShowUnaffordableRecipesButton = this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.true"), Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.false"), this.showUnaffordableRecipes)
				.withTooltip(showUnaffordableRecipes -> showUnaffordableRecipes ? Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.true")) : Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.false")))
				.withSprite((cycleButton, showUnaffordableRecipes) -> FILTER_BUTTON_SPRITES.get(showUnaffordableRecipes, cycleButton.isHoveredOrFocused()))
				.displayState(CycleButton.DisplayState.HIDE)
				.create(this.leftPos + 100, this.topPos + 58, 26, 16, CommonComponents.EMPTY, (button, value) -> {
					this.toggleShowUnaffordableRecipes();
				}));

		this.searchBox = new EditBox(this.minecraft.font, this.isIsolated ? this.leftPos + 34 : this.leftPos + 61, this.isIsolated ? this.topPos + 58 : this.topPos + 74, 65, 9 + 5, Component.translatable("gui.narration.search_recipe"));
		this.searchBox.setMaxLength(50);
		this.searchBox.setTextColor(-1);
		this.searchBox.setHint(SEARCH_HINT);

		this.craftButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.craft()).bounds(this.leftPos + 130, this.topPos + 125, 147, 20).build());

		this.toggleStashTab1Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleStashTab(0)).dimensions(this.leftPos + 227, this.topPos + 17, this.showStashTabListScroller ? 41 : 50, 20).build());

		this.toggleStashTab2Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleStashTab(1)).dimensions(this.leftPos + 227, this.topPos + 44, this.showStashTabListScroller ? 41 : 50, 20).build());

		this.toggleStashTab3Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleStashTab(2)).dimensions(this.leftPos + 227, this.topPos + 71, this.showStashTabListScroller ? 41 : 50, 20).build());

		this.toggleStashTab4Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleStashTab(3)).dimensions(this.leftPos + 227, this.topPos + 98, this.showStashTabListScroller ? 41 : 50, 20).build());

		this.toggleStashTab5Button = this.addRenderableWidget(ItemButton.builder(Optional.empty(), button -> this.toggleStashTab(4)).dimensions(this.leftPos + 227, this.topPos + 125, this.showStashTabListScroller ? 41 : 50, 20).build());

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
		List<VisibleRPGCraftingRecipe> visibleRPGCraftingRecipeList = new ArrayList<>();

		for (MutablePair<Identifier, RPGCraftingMenu.ActiveCraftingCategoryData> mutablePair : this.activeCraftingTabList) {

			List<VisibleRPGCraftingRecipe> newStandardRecipeList = new ArrayList<>();
			List<VisibleRPGCraftingRecipe> newSpecialRecipeList = new ArrayList<>();
			mutablePair.right.standardVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
				if (mutablePair.right.activeCraftingCategory().level() >= visibleRPGCraftingRecipe.level() && visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCraftingConfigs.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) { // TODO convert server config settings to tab settings
					newStandardRecipeList.add(visibleRPGCraftingRecipe);
					visibleRPGCraftingRecipeList.add(visibleRPGCraftingRecipe);
				}
			}));
			mutablePair.right.specialVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
				if (mutablePair.right.activeCraftingCategory().level() >= visibleRPGCraftingRecipe.level() && visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCraftingConfigs.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) {
					newSpecialRecipeList.add(visibleRPGCraftingRecipe);
					visibleRPGCraftingRecipeList.add(visibleRPGCraftingRecipe);
				}
			}));
			this.visibleCraftingTabList.add(new MutablePair<>(mutablePair.left, new RPGCraftingMenu.ActiveCraftingCategoryData(mutablePair.right.activeCraftingCategory(), this.reverseRecipeListSorting ? newStandardRecipeList.reversed() : newStandardRecipeList, this.reverseRecipeListSorting ? newSpecialRecipeList.reversed() : newSpecialRecipeList)));
		}

		if (!visibleRPGCraftingRecipeList.isEmpty()) {
			ClientPacketListener connection = this.minecraft.getConnection();
			if (connection != null) {
				((DuckSessionSearchTreesMixin) connection.searchTrees()).rpgcrafting$updateVisibleRPGCraftingRecipes(visibleRPGCraftingRecipeList, this.minecraft.level);
			}
		}

		this.updateRecipeList();
	}

	private void updateRecipeList() {
		this.recipeList.clear();
		if (this.currentTabIndex >= 0 && this.currentTabIndex < this.visibleCraftingTabList.size()) {
			RPGCraftingMenu.ActiveCraftingCategoryData activeCraftingCategoryData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
			if (activeCraftingCategoryData != null) {
				this.recipeList.addAll(this.isStandardRecipe ? activeCraftingCategoryData.standardVisibleRPGCraftingRecipeList() : activeCraftingCategoryData.specialVisibleRPGCraftingRecipeList());

				String searchTarget = this.searchBox.getValue();
				if (!searchTarget.isEmpty()) {
					ClientPacketListener connection = this.minecraft.getConnection();
					if (connection != null) {
						ObjectSet<VisibleRPGCraftingRecipe> set = new ObjectLinkedOpenHashSet<>(((DuckSessionSearchTreesMixin) connection.searchTrees()).rpgcrafting$getVisibleRPGCraftingRecipeSearchTree().search(searchTarget.toLowerCase(Locale.ROOT)));
						this.recipeList.removeIf(e -> !set.contains(e));
					}
				}
			}
		}
		if (this.oldRecipeListHash != this.recipeList.hashCode()) {
			this.selectedRecipe = -1;
			this.recipeListScrollPosition = 0;
			this.recipeListScrollAmount = 0.0f;
			this.oldRecipeListHash = this.recipeList.hashCode();
		}
		updateWidgets();
	}

	private void updateWidgets() {

		this.modifiedTitle = getModifiedTitle();

		this.toggleUseStashForCraftingButton.visible = false;

		this.toggleStandardCraftingButton.visible = false;
		this.toggleSpecialCraftingButton.visible = false;
		this.toggleReverseRecipeListSortingButton.visible = false;
		this.toggleShowUnaffordableRecipesButton.visible = false;
		this.searchBox.visible = false;

		this.craftButton.visible = false;

		this.toggleTab1Button.visible = false;
		this.toggleTab2Button.visible = false;
		this.toggleTab3Button.visible = false;
		this.toggleTab4Button.visible = false;
		this.toggleTab5Button.visible = false;
		this.toggleStorageTabButton.visible = false;

		this.toggleStashTab1Button.visible = false;
		this.toggleStashTab2Button.visible = false;
		this.toggleStashTab3Button.visible = false;
		this.toggleStashTab4Button.visible = false;
		this.toggleStashTab5Button.visible = false;

		if (!this.isIsolated) {

			this.toggleStorageTabButton.visible = this.isStashTabActive;

			this.toggleStorageTabButton.active = this.currentTabIndex >= 0;

			for (int i = this.craftingTabListScrollPosition; i < Math.min(this.craftingTabListScrollPosition + (this.isStashTabActive ? 4 : 5), this.visibleCraftingTabList.size()); i++) {
				MutablePair<Identifier, RPGCraftingMenu.ActiveCraftingCategoryData> pair = this.visibleCraftingTabList.get(i);
				int index = i - this.craftingTabListScrollPosition;
				if (index == 0) {
					this.toggleTab1Button.visible = true;
					this.toggleTab1Button.active = this.currentTabIndex != i;
					this.toggleTab1Button.setItemStack(Optional.of(pair.right.activeCraftingCategory().display().displayStack()));
					this.toggleTab1Button.setTooltip(Tooltip.create(pair.right.activeCraftingCategory().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 1) {
					this.toggleTab2Button.visible = true;
					this.toggleTab2Button.active = this.currentTabIndex != i;
					this.toggleTab2Button.setItemStack(Optional.of(pair.right.activeCraftingCategory().display().displayStack()));
					this.toggleTab2Button.setTooltip(Tooltip.create(pair.right.activeCraftingCategory().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 2) {
					this.toggleTab3Button.visible = true;
					this.toggleTab3Button.active = this.currentTabIndex != i;
					this.toggleTab3Button.setItemStack(Optional.of(pair.right.activeCraftingCategory().display().displayStack()));
					this.toggleTab3Button.setTooltip(Tooltip.create(pair.right.activeCraftingCategory().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 3) {
					this.toggleTab4Button.visible = true;
					this.toggleTab4Button.active = this.currentTabIndex != i;
					this.toggleTab4Button.setItemStack(Optional.of(pair.right.activeCraftingCategory().display().displayStack()));
					this.toggleTab4Button.setTooltip(Tooltip.create(pair.right.activeCraftingCategory().display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 4) {
					this.toggleTab5Button.visible = true;
					this.toggleTab5Button.active = this.currentTabIndex != i;
					this.toggleTab5Button.setItemStack(Optional.of(pair.right.activeCraftingCategory().display().displayStack()));
					this.toggleTab5Button.setTooltip(Tooltip.create(pair.right.activeCraftingCategory().display().tabButtonTooltipLabel().getStyledComponent()));
				}
			}

			this.recipeFieldX = 61;
			this.recipeFieldWidth = 3;
		} else {
			this.recipeFieldX = 7;
			this.recipeFieldWidth = 6;
		}

		if (this.currentTabIndex >= 0 && this.currentTabIndex < this.visibleCraftingTabList.size()) {

			MutablePair<Identifier, RPGCraftingMenu.ActiveCraftingCategoryData> currentTab = this.visibleCraftingTabList.get(this.currentTabIndex);

			if (currentTab.right.activeCraftingCategory().specialCrafting().isPresent()) {
				this.toggleStandardCraftingButton.visible = true;
				this.toggleSpecialCraftingButton.visible = true;
				this.toggleStandardCraftingButton.active = !this.isStandardRecipe;
				this.toggleSpecialCraftingButton.active = this.isStandardRecipe;

				this.toggleStandardCraftingButton.setMessage(currentTab.right.activeCraftingCategory().specialCrafting().get().display().toggleStandardCraftingLabel().getStyledComponent());
				this.toggleSpecialCraftingButton.setMessage(currentTab.right.activeCraftingCategory().specialCrafting().get().display().toggleSpecialCraftingLabel().getStyledComponent());

				this.toggleStandardCraftingButton.setX(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61);
				this.toggleStandardCraftingButton.setWidth(this.isIsolated ? 119 : 65);

				this.toggleSpecialCraftingButton.setX(this.isIsolated ? this.leftPos + 7 : this.leftPos + 61);
				this.toggleSpecialCraftingButton.setWidth(this.isIsolated ? 119 : 65);
			}
			if (this.isSearchBarEnabled) {
				this.toggleReverseRecipeListSortingButton.visible = true;
				this.toggleShowUnaffordableRecipesButton.visible = true;
				this.searchBox.visible = true;
			}

			if (currentTab.right.activeCraftingCategory().specialCrafting().isPresent() && this.isSearchBarEnabled) {

				this.toggleSpecialCraftingButton.setY(this.isIsolated ? this.topPos + 41 : this.topPos + 37);

				this.toggleReverseRecipeListSortingButton.setY(this.isIsolated ? this.topPos + 67 : this.topPos + 58);
				this.toggleShowUnaffordableRecipesButton.setY(this.isIsolated ? this.topPos + 67 : this.topPos + 58);
				this.searchBox.setY(this.isIsolated ? this.topPos + 68 : this.topPos + 74);

				this.recipeFieldY = 89;
				this.recipeFieldHeight = 3;

			} else if (currentTab.right.activeCraftingCategory().specialCrafting().isPresent()) {

				this.toggleSpecialCraftingButton.setY(this.topPos + 44);

				this.recipeFieldY = 71;
				this.recipeFieldHeight = 4;

			} else if (this.isSearchBarEnabled) {

				this.toggleReverseRecipeListSortingButton.setY(this.topPos + 17);
				this.toggleShowUnaffordableRecipesButton.setY(this.topPos + 17);
				this.searchBox.setY(this.isIsolated ? this.topPos + 18 : this.topPos + 36);

				this.recipeFieldY = this.isIsolated ? 35 : 53;
				this.recipeFieldHeight = this.isIsolated ? 6 : 5;

			} else {

				this.recipeFieldY = 17;
				this.recipeFieldHeight = 7;

			}

			this.craftButton.visible = true;

			this.craftButton.setMessage(this.isStandardRecipe ? currentTab.right.activeCraftingCategory().display().standardCraftingButtonLabel().getStyledComponent() : currentTab.right.activeCraftingCategory().specialCrafting().isPresent() ? currentTab.right.activeCraftingCategory().specialCrafting().get().display().specialCraftingButtonLabel().getStyledComponent() : Component.empty());

			if (this.isStandardRecipe ? currentTab.right.activeCraftingCategory().standardUpgradeItemSlot().isPresent() : currentTab.right.activeCraftingCategory().specialCrafting().isPresent() && currentTab.right.activeCraftingCategory().specialCrafting().get().upgradedItemSlot().isPresent()) {
				this.craftButton.setX(this.leftPos + 151);
				this.craftButton.setWidth(126);
			} else {
				this.craftButton.setX(this.leftPos + 130);
				this.craftButton.setWidth(147);
			}

		} else {

			this.toggleUseStashForCraftingButton.setMessage(this.useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT);
			this.toggleUseStashForCraftingButton.visible = true;

			List<MutablePair<Identifier, RPGCraftingMenu.ActiveStashTabData>> visibleStashTabList = this.menu.getVisibleStashTabList();
			for (int i = this.stashTabListScrollPosition; i < Math.min(this.stashTabListScrollPosition + VISIBLE_STASH_TAB_BUTTONS, this.stashTabListSize); i++) {
				MutablePair<Identifier, RPGCraftingMenu.ActiveStashTabData> pair = visibleStashTabList.get(i);
				int index = i - this.stashTabListScrollPosition;
				if (index == 0) {
					this.toggleStashTab1Button.visible = true;
					this.toggleStashTab1Button.active = this.menu.getStashTabIndex() != i;
					this.toggleStashTab1Button.setItemStack(Optional.of(pair.right.display().displayStack()));
					this.toggleStashTab1Button.setTooltip(Tooltip.create(pair.right.display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 1) {
					this.toggleStashTab2Button.visible = true;
					this.toggleStashTab2Button.active = this.menu.getStashTabIndex() != i;
					this.toggleStashTab2Button.setItemStack(Optional.of(pair.right.display().displayStack()));
					this.toggleStashTab2Button.setTooltip(Tooltip.create(pair.right.display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 2) {
					this.toggleStashTab3Button.visible = true;
					this.toggleStashTab3Button.active = this.menu.getStashTabIndex() != i;
					this.toggleStashTab3Button.setItemStack(Optional.of(pair.right.display().displayStack()));
					this.toggleStashTab3Button.setTooltip(Tooltip.create(pair.right.display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 3) {
					this.toggleStashTab4Button.visible = true;
					this.toggleStashTab4Button.active = this.menu.getStashTabIndex() != i;
					this.toggleStashTab4Button.setItemStack(Optional.of(pair.right.display().displayStack()));
					this.toggleStashTab4Button.setTooltip(Tooltip.create(pair.right.display().tabButtonTooltipLabel().getStyledComponent()));
				} else if (index == 4) {
					this.toggleStashTab5Button.visible = true;
					this.toggleStashTab5Button.active = this.menu.getStashTabIndex() != i;
					this.toggleStashTab5Button.setItemStack(Optional.of(pair.right.display().displayStack()));
					this.toggleStashTab5Button.setTooltip(Tooltip.create(pair.right.display().tabButtonTooltipLabel().getStyledComponent()));
				}
			}

		}

		this.calculateCraftingStatus();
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

	private void toggleReverseRecipeListSorting() {
		this.reverseRecipeListSorting = !this.reverseRecipeListSorting;
		ClientPlayNetworking.send(new ToggleReverseRecipeListSortingPacket(
				this.reverseRecipeListSorting
		));

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void toggleShowUnaffordableRecipes() {
		this.showUnaffordableRecipes = !this.showUnaffordableRecipes;
		ClientPlayNetworking.send(new ToggleShowUnaffordableRecipesPacket(
				this.showUnaffordableRecipes
		));

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void toggleTab(int buttonIndex) {
		this.currentTabIndex = buttonIndex >= 0 ? this.craftingTabListScrollPosition + buttonIndex : buttonIndex;
		this.isStandardRecipe = true;
		this.selectedRecipe = -1;

		if (this.currentTabIndex >= 0) {
			ActiveCraftingCategory activeCraftingCategory = this.visibleCraftingTabList.get(this.currentTabIndex).right.activeCraftingCategory();
			this.updateSlots(
					-1,
					activeCraftingCategory.standardUpgradeItemSlot()
			);
		} else {
			this.updateSlots(
					0,
					Optional.empty()
			);
		}
	}

	private void toggleStashTab(int buttonIndex) {
		this.updateSlots(
				this.stashTabListScrollPosition + buttonIndex,
				Optional.empty()
		);
	}

	private void updateSlots(int stashTabIndex, Optional<RPGCraftingCategory.UpgradedItemSlot> upgradedItemSlot) {
		if (this.minecraft.player != null) {
			this.menu.updateSlots(this.minecraft.player, stashTabIndex, upgradedItemSlot, false);
		}
		ClientPlayNetworking.send(new UpdateRPGCraftingBenchSlotsPacket(stashTabIndex, upgradedItemSlot));
	}

	private void toggleRecipeType(boolean isStandard) {
		this.isStandardRecipe = isStandard;
		this.selectedRecipe = -1;

		ActiveCraftingCategory activeCraftingCategory = this.visibleCraftingTabList.get(this.currentTabIndex).right.activeCraftingCategory();
		this.updateSlots(
				-1,
				this.isStandardRecipe ? activeCraftingCategory.standardUpgradeItemSlot() : activeCraftingCategory.specialCrafting().isPresent() ? activeCraftingCategory.specialCrafting().get().upgradedItemSlot() : Optional.empty()
		);
	}

	private void craft() {
		if (this.selectedRecipe >= 0 && this.selectedRecipe < this.recipeList.size()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
			ClientPlayNetworking.send(new CraftFromCraftingBenchPacket(
					this.recipeList.get(this.selectedRecipe).recipeIdentifier()
			));
		}
	}

	private void calculateCraftingStatus() {
		boolean craftButtonActive = false;

		if (this.currentTabIndex >= 0) {

			int currentTabLevel = 0;
			if (this.currentTabIndex < this.visibleCraftingTabList.size()) {
				RPGCraftingMenu.ActiveCraftingCategoryData activeCraftingCategoryData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
				if (activeCraftingCategoryData != null) {
					currentTabLevel = activeCraftingCategoryData.activeCraftingCategory().level();
				}
			}

			if (this.selectedRecipe >= 0 && this.selectedRecipe < this.recipeList.size()) {

				VisibleRPGCraftingRecipe craftingRecipeEntry = this.recipeList.get(this.selectedRecipe);

				this.resultDisplay = new SlotDisplay.ItemStackSlotDisplay(craftingRecipeEntry.result());

				this.ingredientDisplayList.clear();
				for (RPGCraftingRecipe.RPGItemStackIngredient rpgItemStackIngredient : craftingRecipeEntry.rpgItemStackIngredients()) {
					this.ingredientDisplayList.add(new SlotDisplay.ItemStackSlotDisplay(rpgItemStackIngredient.itemStack()));
				}
				for (RPGCraftingRecipe.RPGIngredient rpgIngredient : craftingRecipeEntry.rpgIngredients()) {
					this.ingredientDisplayList.add(rpgIngredient.ingredient().display());
				}

				// recipe description
				Identifier id = craftingRecipeEntry.recipeIdentifier().identifier();
				String craftingResultDescriptionString = "recipe." + id.getNamespace() + "." + id.getPath().replace("/", ".") + ".description";
				MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
				if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
					this.craftingResultDescription = Optional.empty();
				} else {
					this.craftingResultDescription = Optional.of(newCraftingResultDescription);
				}

				craftButtonActive = currentTabLevel >= craftingRecipeEntry.level() && craftingRecipeEntry.matches(this.menu.getCraftingInputInventory());
			}
		}
		this.craftButton.active = craftButtonActive;
	}

	@Override
	public void resize(final int width, final int height) {
		int number = this.selectedRecipe;
		int number1 = this.recipeListScrollPosition;
		int number2 = this.oldRecipeListHash;
		float number3 = this.recipeListScrollAmount;
		String string = this.searchBox.getValue();
		this.init(width, height);
		this.searchBox.setValue(string);
		this.lastSearch = "";
		this.checkSearchStringUpdate();
		this.selectedRecipe = number;
		this.recipeListScrollPosition = number1;
		this.oldRecipeListHash = number2;
		this.recipeListScrollAmount = number3;
		this.updateWidgets();
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.recipeListMouseClicked = false;
		this.craftingTabListMouseClicked = false;
		if (this.currentTabIndex >= 0) {

			if (this.searchBox.mouseClicked(event, doubleClick)) {
				this.searchBox.setFocused(true);
				return true;
			}
			this.searchBox.setFocused(false);

			if (this.toggleReverseRecipeListSortingButton.mouseClicked(event, doubleClick)) {
				return true;
			}

			if (this.toggleShowUnaffordableRecipesButton.mouseClicked(event, doubleClick)) {
				return true;
			}

			int i = this.leftPos + this.recipeFieldX + 1;
			int j = this.topPos + this.recipeFieldY + 1;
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
			j = this.topPos + this.recipeFieldY + 1;
			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + (this.recipeFieldHeight * 18))) {
				this.recipeListMouseClicked = true;
				return true;
			}

			i = this.leftPos + 49 + 1;
			j = this.topPos + 17 + 1;
			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + (this.isStashTabActive ? 101 : 128) - 2)) {
				this.craftingTabListMouseClicked = true;
				return true;
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.recipeListMouseClicked && this.shouldScrollRecipeList()) {
			int i = this.topPos + this.recipeFieldY;
			int j = i + (this.recipeFieldHeight * 18) + 2;
			this.recipeListScrollAmount = ((float) dy - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) this.getMaxRecipeListScroll())/* + 0.5*/) * this.recipeFieldWidth;
			return true;
		} else if (this.craftingTabListMouseClicked && this.shouldScrollCraftingTabList()) {
			int i = this.visibleCraftingTabList.size() - (this.isStashTabActive ? 4 : 5);
			float f = (float) dy / (float) i;
			this.craftingTabListScrollAmount = Mth.clamp(this.craftingTabListScrollAmount + f, 0.0F, 1.0F);
			this.craftingTabListScrollPosition = (int) ((double) (this.craftingTabListScrollAmount * (float) i));
			updateWidgets();
			return true;
		} else {
			return this.searchBox.isFocused() ? this.searchBox.mouseDragged(event, dx, dy) : super.mouseDragged(event, dx, dy);
		}
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		int i = this.leftPos + this.recipeFieldX;
		int j = this.topPos + this.recipeFieldY;
		if (this.shouldScrollRecipeList()
				&& x >= i && x <= (double) (i + (this.recipeFieldWidth * 18) + 2 + 9)
				&& y >= j && y <= j + (this.recipeFieldHeight * 18) + 2) {
			int f = this.getMaxRecipeListScroll();
			float g = (float) scrollY / (float) f;
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount - g, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) f)/* + 0.5*/) * this.recipeFieldWidth;
		}

		i = this.leftPos + 7;
		j = this.topPos + 17;
		if (this.shouldScrollCraftingTabList()
				&& x >= i && x <= i + 50
				&& y >= j && y <= j + (this.isStashTabActive ? 101 : 128)) {
			int f = this.visibleCraftingTabList.size() - (this.isStashTabActive ? 4 : 5);
			float g = (float) scrollY / (float) f;
			this.craftingTabListScrollAmount = Mth.clamp(this.craftingTabListScrollAmount - g, 0.0f, 1.0f);
			this.craftingTabListScrollPosition = (int) ((double) (this.craftingTabListScrollAmount * (float) f));
			updateWidgets();
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	// region search box
	@Override
	public boolean keyPressed(final KeyEvent event) {
		this.ignoreTextInput = false;
		if (this.searchBox.keyPressed(event)) {
			this.checkSearchStringUpdate();
			return true;
		} else if (this.searchBox.isFocused() && this.searchBox.isVisible() && event.isConfirmation()) {
			this.searchBox.setFocused(false);
			return true;
		} else if (this.searchBox.isFocused() && this.searchBox.isVisible() && !event.isEscape()) {
			return true;
		} else if (this.minecraft.options.keyChat.matches(event) && !this.searchBox.isFocused()) {
			this.ignoreTextInput = true;
			this.searchBox.setFocused(true);
			return true;
		} else {
			return super.keyPressed(event);
		}
	}

	@Override
	public boolean keyReleased(final KeyEvent event) {
		this.ignoreTextInput = false;
		return super.keyReleased(event);
	}

	@Override
	public boolean charTyped(final CharacterEvent event) {
		if (this.ignoreTextInput) {
			return false;
		} else if (this.searchBox.charTyped(event)) {
			this.checkSearchStringUpdate();
			return true;
		} else {
			return super.charTyped(event);
		}
	}

	@Override
	public boolean preeditUpdated(final @Nullable PreeditEvent event) {
		if (this.ignoreTextInput) {
			return false;
		} else {
			return this.searchBox.preeditUpdated(event) || super.preeditUpdated(event);
		}
	}

	private void checkSearchStringUpdate() {
		String searchText = this.searchBox.getValue().toLowerCase(Locale.ROOT);
		this.pirateSpeechForThePeople(searchText);
		if (!searchText.equals(this.lastSearch)) {
			this.updateRecipeList();
			this.lastSearch = searchText;
		}
	}

	private void pirateSpeechForThePeople(final String searchTarget) {
		if ("excitedze".equals(searchTarget)) {
			LanguageManager languageManager = this.minecraft.getLanguageManager();
			LanguageInfo language = languageManager.getLanguage("en_pt");
			if (language == null || languageManager.getSelected().equals("en_pt")) {
				return;
			}

			languageManager.setSelected("en_pt");
			this.minecraft.options.languageCode = "en_pt";
			this.minecraft.reloadResourcePacks();
			this.minecraft.options.save();
		}
	}
	// endregion search box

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
				RPGCraftingMenu.ActiveCraftingCategoryData activeCraftingCategoryData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
				if (activeCraftingCategoryData != null) {
					CommonDataStructures.Label label = activeCraftingCategoryData.activeCraftingCategory().display().title().copy();
					ChatFormatting[] chatFormattings = new ChatFormatting[label.formatting().size()];
					for (int i = 0; i < label.formatting().size(); i++) {
						chatFormattings[i] = label.formatting().get(i);
					}
					MutableComponent component = Component.translatable("gui.crafting_bench.modified_title", Component.translatable(label.labelString()), activeCraftingCategoryData.activeCraftingCategory().level()).withStyle(chatFormattings);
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
		boolean showInactiveSlots = ModCompatibilityClientHelper.showInactiveInventorySlots();

		if (this.currentTabIndex < 0) {

			List<MutablePair<Identifier, RPGCraftingMenu.ActiveStashTabData>> visibleStashTabList = this.menu.getVisibleStashTabList();
			if (this.menu.getStashTabIndex() >= 0 && this.menu.getStashTabIndex() < visibleStashTabList.size()) {
				RPGCraftingMenu.ActiveStashTabData activeStashTabData = visibleStashTabList.get(this.menu.getStashTabIndex()).right;
				if (activeStashTabData != null) {
					graphics.blit(RenderPipelines.GUI_TEXTURED, activeStashTabData.display().backgroundTextureIdentifier(), x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

					if (this.showStashTabListScroller) {
						graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_TEXTURE, x + 269, y + this.recipeFieldY, 8, (this.recipeFieldHeight * 18) + 2);
						this.extractStashTabsScroller(graphics, mouseX, mouseY, a);
					}

					int containerSize = activeStashTabData.containerSize();
					for (k = 0; k < (showInactiveSlots ? containerSize : Math.min(activeStashTabData.visibleSlots(), containerSize)); ++k) {
						m = (k / 9);
						graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 37 + (m * 18), 18, 18);
					}
				}
			} else {
				// prevents a flickering background when switching to the stash tab, could be solved by moving currentTabIndex to menu data slot
				graphics.blit(RenderPipelines.GUI_TEXTURED, DEFAULT_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
			}
		} else {

			if (this.currentTabIndex < this.visibleCraftingTabList.size()) {
				RPGCraftingMenu.ActiveCraftingCategoryData activeCraftingCategoryData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
				if (activeCraftingCategoryData != null) {
					graphics.blit(RenderPipelines.GUI_TEXTURED, this.isStandardRecipe ? activeCraftingCategoryData.activeCraftingCategory().display().backgroundTextureIdentifier() : activeCraftingCategoryData.activeCraftingCategory().specialCrafting().isPresent() ? activeCraftingCategoryData.activeCraftingCategory().specialCrafting().get().display().backgroundTextureIdentifier() : DEFAULT_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
					graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.isStandardRecipe ? activeCraftingCategoryData.activeCraftingCategory().display().recipeListBackgroundSprite() : activeCraftingCategoryData.activeCraftingCategory().specialCrafting().isPresent() ? activeCraftingCategoryData.activeCraftingCategory().specialCrafting().get().display().recipeListBackgroundSprite() : DEFAULT_RECIPE_LIST_BACKGROUND_SPRITE, x + this.recipeFieldX, y + this.recipeFieldY, 2 + this.recipeFieldWidth * 18, 2 + this.recipeFieldHeight * 18);

					if (this.isStandardRecipe ? activeCraftingCategoryData.activeCraftingCategory().standardUpgradeItemSlot().isPresent() : activeCraftingCategoryData.activeCraftingCategory().specialCrafting().isPresent() && activeCraftingCategoryData.activeCraftingCategory().specialCrafting().get().upgradedItemSlot().isPresent()) {
						graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 131, y + 126, 18, 18);
					}
				}
			}
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_TEXTURE, x + 118, y + this.recipeFieldY, 8, (this.recipeFieldHeight * 18) + 2);

			if (this.isSearchBarEnabled) {
				this.searchBox.extractRenderState(graphics, mouseX, mouseY, a);
			}
			this.extractRecipes(graphics, mouseX, mouseY, a);
			this.extractRecipeScroller(graphics, mouseX, mouseY, a);
			this.extractSelectedRecipe(graphics, mouseX, mouseY, a);
		}

		if (!this.isIsolated && this.showTabListScroller) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_TEXTURE, x + 49, y + 17, 8, this.isStashTabActive ? 101 : 128);
			if (this.shouldScrollCraftingTabList()) {
				this.extractCraftingTabsScroller(graphics, mouseX, mouseY, a);
			}
		}

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 159 + (m * 18), 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + k * 18, y + 217, 18, 18);
		}

	}

	private void extractRecipes(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x;
		int y;
		int index = 0;

		for (int i = this.recipeListScrollPosition; i < Math.min(this.recipeListScrollPosition + (this.recipeFieldHeight * this.recipeFieldWidth), this.recipeList.size()); i++) {
			if (i > this.recipeList.size()) {
				break;
			}
			VisibleRPGCraftingRecipe visibleRPGCraftingRecipe = this.recipeList.get(i);

			x = this.leftPos + this.recipeFieldX + 1 + (index % this.recipeFieldWidth * 18);
			y = this.topPos + this.recipeFieldY + 1 + (index / this.recipeFieldWidth) * 18;

			boolean isHovering = mouseX >= x && mouseY >= y && mouseX < x + 18 && mouseY < y + 18;

			Identifier identifier;
			if (i == this.selectedRecipe) {
				identifier = RECIPE_SELECTED_TEXTURE;
			} else if (isHovering) {
				identifier = RECIPE_HIGHLIGHTED_TEXTURE;
			} else {
				identifier = RECIPE_TEXTURE;
			}
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x, y, 18, 18);

			if (isHovering) {
				ItemStack resultStack = visibleRPGCraftingRecipe.result().create();
				graphics.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(resultStack), resultStack.getTooltipImage(), mouseX, mouseY, resultStack.get(DataComponents.TOOLTIP_STYLE));

				graphics.requestCursor(CursorTypes.POINTING_HAND);
			}
			ItemStack resultItemStack = visibleRPGCraftingRecipe.result().create();
			graphics.item(resultItemStack, x + 1, y + 1);

			index++;
		}
	}

	private void extractRecipeScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos + 119;
		int y = this.topPos + this.recipeFieldY + 1;
		int k = (int) ((this.recipeFieldHeight * 18 - 7) * this.recipeListScrollAmount);
		Identifier identifier = this.shouldScrollRecipeList() ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x, y + k, 6, 7);

	}

	private void extractCraftingTabsScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos + 50;
		int y = this.topPos + 18;
		int k = (int) ((this.isStashTabActive ? 92 : 119) * this.craftingTabListScrollAmount);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_VERTICAL_6_7_TEXTURE, x, y + k, 6, 7);

	}

	private void extractStashTabsScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos + 269;
		int y = this.topPos + 18;
		int k = (int) (119 * this.stashTabListScrollAmount);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_VERTICAL_6_7_TEXTURE, x, y + k, 6, 7);

	}

	private void extractSelectedRecipe(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos;
		int y = this.topPos;
		int j;
		int k;
		if (this.selectedRecipe != -1 && this.minecraft.level != null && this.selectedRecipe < recipeList.size()) {
			ContextMap contextMap = SlotDisplayContext.fromLevel(Objects.requireNonNull(this.minecraft.level));
			ItemStack resultDisplayStack = this.resultDisplay.resolveForFirstStack(contextMap);

			Component resultName;
			int count = resultDisplayStack.getCount();
			if (count > 1 && RPGCraftingConfigs.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
				resultName = Component.translatable("gui.rpg_crafting.recipe_result.results_title", resultDisplayStack.getHoverName(), resultDisplayStack.getCount());
			} else {
				resultName = resultDisplayStack.getHoverName();
			}
			j = x + 135;
			k = y + 24;
			graphics.item(resultDisplayStack, j, k);
			graphics.itemDecorations(this.font, resultDisplayStack, j, k);
			graphics.textRenderer().accept(x + 155, y + 26, resultName.copy().withStyle(resultDisplayStack.getRarity().color()));

			if (mouseX >= j && mouseY >= k && mouseX < j + 18 && mouseY < k + 18) {
				graphics.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(resultDisplayStack), resultDisplayStack.getTooltipImage(), mouseX, mouseY, resultDisplayStack.get(DataComponents.TOOLTIP_STYLE));
			}

			if (this.craftingResultDescription.isPresent()) {
				List<FormattedCharSequence> list = ComponentRenderUtils.wrapComponents(this.craftingResultDescription.get(), 132, this.font);
				j = x + 135;
				k = y + 46;
				for (int i = 0; i < Math.min(4, list.size()); i++) {
					graphics.textRenderer().accept(j, k + i * 10, list.get(i));
				}

				if ((RPGCraftingConfigs.CLIENT_CONFIG.always_show_recipe_description_tooltip.get() || list.size() > 4) && mouseX >= j && mouseY >= k && mouseX < j + 132 && mouseY < k + 39) {
					graphics.setTooltipForNextFrame(this.font, list, mouseX, mouseY);
				}
			}

			if (!this.ingredientDisplayList.isEmpty()) {
				graphics.textRenderer().accept(x + 135, y + 89, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE));
			}

			for (int i = 0; i < Math.min(this.ingredientDisplayList.size(), 8); ++i) {
				// TODO cycle display stacks
				ItemStack ingredientDisplayStack = this.ingredientDisplayList.get(i).resolveForFirstStack(contextMap);
				j = x + 135 + (i * 18);
				k = y + 101;
				graphics.item(ingredientDisplayStack, j, k);
				graphics.itemDecorations(this.font, ingredientDisplayStack, j, k);

				if (mouseX >= j && mouseY >= k && mouseX < j + 18 && mouseY < k + 18) {
					graphics.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(ingredientDisplayStack), ingredientDisplayStack.getTooltipImage(), mouseX, mouseY, ingredientDisplayStack.get(DataComponents.TOOLTIP_STYLE));
				}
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

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

}
