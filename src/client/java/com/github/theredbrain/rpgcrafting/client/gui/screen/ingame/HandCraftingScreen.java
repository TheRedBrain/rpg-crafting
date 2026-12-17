package com.github.theredbrain.rpgcrafting.client.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.client.multiplayer.DuckSessionSearchTreesMixin;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.network.packet.CraftFromHandCraftingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleReverseRecipeListSortingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleShowUnaffordableRecipesPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateCraftingBenchScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateHandCraftingScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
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
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class HandCraftingScreen extends AbstractContainerScreen<HandCraftingScreenHandler> {
	private static final int RECIPE_FIELD_HEIGHT = 4;
	private static final int RECIPE_FIELD_WIDTH = 6;
	private static final Component HAND_CRAFT_BUTTON_LABEL_TEXT = Component.translatable("gui.hand_crafting.hand_craft_button_label");
	private static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint").withStyle(EditBox.SEARCH_HINT_STYLE);
	private static final Identifier RECIPE_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
	private static final Identifier RECIPE_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
	private static final Identifier RECIPE_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("container/slot");
	public static final Identifier DEFAULT_RECIPE_LIST_BACKGROUND_SPRITE = RPGCrafting.identifier("default_recipe_list_background");
	private static final Identifier SCROLLER_BACKGROUND_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_background");
	private static final Identifier SCROLLER_VERTICAL_6_7_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7");
	private static final Identifier SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7_disabled");
	public static final Identifier HAND_CRAFTING_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/rpg_crafting/default_background.png");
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
	private final boolean renderUpgradedItemSlot;

	private SlotDisplay resultDisplay = SlotDisplay.Empty.INSTANCE;
	private final List<SlotDisplay> ingredientDisplayList = new ArrayList<>();

	private final List<VisibleRPGCraftingRecipe> recipeList = new ArrayList<>();
	private final List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList = new ArrayList<>();
	private final List<VisibleRPGCraftingRecipe> visibleRPGCraftingRecipeList = new ArrayList<>();

	private int handCraftingLevel = 0;

	private EditBox searchBox;
	private String lastSearch = "";
	private boolean ignoreTextInput;

	private CycleButton<Boolean> toggleReverseRecipeListSortingButton;
	private CycleButton<Boolean> toggleShowUnaffordableRecipesButton;

	private Button craftButton;

	private Optional<MutableComponent> craftingResultDescription = Optional.empty();

	private float recipeListScrollAmount = 0.0f;
	private boolean recipeListMouseClicked = false;
	private int recipeListScrollPosition = 0;
	private int selectedRecipe = -1;
	private int oldRecipeListHash = 0;
	private boolean showUnaffordableRecipes;
	private boolean reverseRecipeListSorting;
	private int recipeFieldHeight;
	private int recipeFieldWidth;
	private int recipeFieldX;
	private int recipeFieldY;

	public HandCraftingScreen(HandCraftingScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title, 284, 242);
		this.hotbarSize = RPGCrafting.getActiveHotbarSize(inventory.player);
		this.inventorySize = RPGCrafting.getActiveInventorySize(inventory.player);
		this.isSearchBarEnabled = RPGCraftingClient.CLIENT_CONFIG.enable_recipe_search_bar.get();
		this.renderUpgradedItemSlot = RPGCrafting.SERVER_CONFIG.enable_upgraded_item_slot_for_hand_crafting.get();
		this.activeRPGCraftingRecipeList.addAll(this.menu.getActiveRPGCraftingRecipeList());
		this.showUnaffordableRecipes = this.minecraft.player != null && RPGCraftingDataAttachments.getShowUnaffordableRecipesDataAttachment(this.minecraft.player);
		this.reverseRecipeListSorting = this.minecraft.player != null && RPGCraftingDataAttachments.getReverseRecipeListSortingDataAttachment(this.minecraft.player);
	}

	@Override
	protected void init() {
		this.inventoryLabelX = 62;
		this.inventoryLabelY = 148;
		super.init();

		this.toggleReverseRecipeListSortingButton = this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural_reversed"), Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural"), this.reverseRecipeListSorting)
				.withTooltip(reverseRecipeListSorting -> reverseRecipeListSorting ? Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural_reversed")) : Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_reverse_recipe_list_sorting_button.natural")))
				.withSprite((cycleButton, reverseRecipeListSorting) -> SORT_ORDER_BUTTON_SPRITES.get(reverseRecipeListSorting, cycleButton.isHoveredOrFocused()))
				.displayState(CycleButton.DisplayState.HIDE)
				.create(this.leftPos + 7, this.topPos + 17, 26, 16, CommonComponents.EMPTY, (button, value) -> {
					this.toggleReverseRecipeListSorting();
				}));

		this.toggleShowUnaffordableRecipesButton = this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.true"), Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.false"), this.showUnaffordableRecipes)
				.withTooltip(showUnaffordableRecipes -> showUnaffordableRecipes ? Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.true")) : Tooltip.create(Component.translatable("gui.rpg_crafting.toggle_show_unaffordable_recipes_button.false")))
				.withSprite((cycleButton, showUnaffordableRecipes) -> FILTER_BUTTON_SPRITES.get(showUnaffordableRecipes, cycleButton.isHoveredOrFocused()))
				.displayState(CycleButton.DisplayState.HIDE)
				.create(this.leftPos + 100, this.topPos + 17, 26, 16, CommonComponents.EMPTY, (button, value) -> {
					this.toggleShowUnaffordableRecipes();
				}));

		this.searchBox = new EditBox(this.minecraft.font, this.leftPos + 34, this.topPos + 18, 65, 9 + 5, Component.translatable("gui.narration.search_recipe"));
		this.searchBox.setMaxLength(50);
		this.searchBox.setTextColor(-1);
		this.searchBox.setHint(SEARCH_HINT);

		this.craftButton = this.addRenderableWidget(Button.builder(HAND_CRAFT_BUTTON_LABEL_TEXT, button -> this.craft()).bounds(this.renderUpgradedItemSlot ? this.leftPos + 151 : this.leftPos + 130, this.topPos + 125, this.renderUpgradedItemSlot ? 126 : 147, 20).build());

		this.toggleReverseRecipeListSortingButton.visible = this.isSearchBarEnabled;
		this.toggleShowUnaffordableRecipesButton.visible = this.isSearchBarEnabled;
		this.searchBox.visible = this.isSearchBarEnabled;
		this.recipeFieldX = 7;
		this.recipeFieldWidth = 6;

		if (this.isSearchBarEnabled) {

			this.recipeFieldY = 35;
			this.recipeFieldHeight = 6;

		} else {

			this.recipeFieldY = 17;
			this.recipeFieldHeight = 7;

		}

		this.populateRecipeLists();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.menu.shouldScreenCalculateCraftingStatus() != 0) {
			ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
					0
			));
			this.populateRecipeLists();
		}
	}

//	@Override
//	protected void containerTick() {
//		super.containerTick();
//		if (this.menu.shouldScreenCalculateCraftingStatus() != 0) {
//			int oldSelectedRecipe = this.menu.getSelectedRecipe();
//			int oldRecipeListHash = this.recipeList.hashCode();
//			ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
//					0
//			));
//			this.updateRecipeList();
//			this.calculateCraftingStatus();
//			int newSelectedRecipe = oldSelectedRecipe;
//			if (oldRecipeListHash != this.recipeList.hashCode()) {
//				newSelectedRecipe = -1;
//				this.scrollPosition = 0;
//				this.scrollAmount = 0.0f;
//			}
//			if (oldSelectedRecipe != newSelectedRecipe) {
//				ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerSelectedRecipePacket(
//						newSelectedRecipe
//				));
//			}
//		}
//	}

//	private void updateRecipeList() { // TODO
//		this.recipeList.clear();
//		List<RecipeHolder<RPGCraftingRecipe>> newList = this.menu.getCurrentCraftingRecipesList();
//		if (this.playerEntity instanceof LocalPlayer clientPlayerEntity) {
//			for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newList) {
//				if (/*clientPlayerEntity.getRecipeBook().shouldDisplay(recipeEntry) || */!recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_hand_crafting_screen.get()) {
//					this.recipeList.add(recipeEntry);
//				}
//			}
//		}
//	}

	private void populateRecipeLists() {

		MultipleStackRecipeInput craftingInputInventory = this.menu.getCraftingInputInventory();

		this.handCraftingLevel = this.minecraft.player != null ? (int) this.minecraft.player.getAttributeValue(RPGCrafting.HAND_CRAFTING_LEVEL) : 0;

		this.visibleRPGCraftingRecipeList.clear();
//		List<VisibleRPGCraftingRecipe> visibleRPGCraftingRecipeList = new ArrayList<>();

		for (VisibleRPGCraftingRecipe visibleRPGCraftingRecipe : this.activeRPGCraftingRecipeList) {

//			List<VisibleRPGCraftingRecipe> newStandardRecipeList = new ArrayList<>();
//			List<VisibleRPGCraftingRecipe> newSpecialRecipeList = new ArrayList<>();
//			mutablePair.right.standardVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
			if (this.handCraftingLevel >= visibleRPGCraftingRecipe.level() && visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) { // TODO convert server config settings to tab settings
//					newStandardRecipeList.add(visibleRPGCraftingRecipe);
				if (this.reverseRecipeListSorting) {
					this.visibleRPGCraftingRecipeList.addFirst(visibleRPGCraftingRecipe);
				} else {
					this.visibleRPGCraftingRecipeList.add(visibleRPGCraftingRecipe);
				}
			}
//			}));
//			mutablePair.right.specialVisibleRPGCraftingRecipeList().forEach((visibleRPGCraftingRecipe -> {
//				if (mutablePair.right.activeRPGCraftingBenchTab().level() >= visibleRPGCraftingRecipe.level() && visibleRPGCraftingRecipe.matches(craftingInputInventory) || (RPGCrafting.SERVER_CONFIG.show_all_unlocked_special_recipes.get() && this.showUnaffordableRecipes)) {
//					newSpecialRecipeList.add(visibleRPGCraftingRecipe);
//					visibleRPGCraftingRecipeList.add(visibleRPGCraftingRecipe);
//				}
//			}));
//			this.visibleCraftingTabList.add(new MutablePair<>(mutablePair.left, new CraftingBenchBlockMenu.ActiveCraftingTabData(mutablePair.right.activeRPGCraftingBenchTab(), this.reverseRecipeListSorting ? newStandardRecipeList.reversed() : newStandardRecipeList, this.reverseRecipeListSorting ? newSpecialRecipeList.reversed() : newSpecialRecipeList)));
		}

		if (!this.visibleRPGCraftingRecipeList.isEmpty()) {
			ClientPacketListener connection = this.minecraft.getConnection();
			if (connection != null) {
				((DuckSessionSearchTreesMixin) connection.searchTrees()).rpgcrafting$updateVisibleRPGCraftingRecipes(this.visibleRPGCraftingRecipeList, this.minecraft.level);
			}
		}

		this.updateRecipeList();
	}

	private void updateRecipeList() {
		this.recipeList.clear();
//		if (this.currentTabIndex >= 0 && this.currentTabIndex < this.visibleCraftingTabList.size()) {
//			CraftingBenchBlockMenu.ActiveCraftingTabData activeCraftingTabData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
//			if (activeCraftingTabData != null) {
		this.recipeList.addAll(this.visibleRPGCraftingRecipeList);

		String searchTarget = this.searchBox.getValue();
		if (!searchTarget.isEmpty()) {
			ClientPacketListener connection = this.minecraft.getConnection();
			if (connection != null) {
				ObjectSet<VisibleRPGCraftingRecipe> set = new ObjectLinkedOpenHashSet<>(((DuckSessionSearchTreesMixin) connection.searchTrees()).rpgcrafting$getVisibleRPGCraftingRecipeSearchTree().search(searchTarget.toLowerCase(Locale.ROOT)));
				this.recipeList.removeIf(e -> !set.contains(e));
			}
		}
//			}
//		}
		if (this.oldRecipeListHash != this.recipeList.hashCode()) {
			this.selectedRecipe = -1;
			this.recipeListScrollPosition = 0;
			this.recipeListScrollAmount = 0.0f;
			this.oldRecipeListHash = this.recipeList.hashCode();
		}
		this.calculateCraftingStatus();
	}

	private void calculateCraftingStatus() {

		boolean craftButtonActive = false;

//		if (this.currentTabIndex >= 0) {

		int currentTabLevel = 0; // TODO get attribute value
//			if (this.currentTabIndex < this.visibleCraftingTabList.size()) {
//				CraftingBenchBlockMenu.ActiveCraftingTabData activeCraftingTabData = this.visibleCraftingTabList.get(this.currentTabIndex).right;
//				if (activeCraftingTabData != null) {
//					currentTabLevel = activeCraftingTabData.activeRPGCraftingBenchTab().level();
//				}
//			}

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
//		}
		this.craftButton.active = craftButtonActive;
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

//	private void craft() {
//		int selectedRecipe = this.menu.getSelectedRecipe();
//		if (this.minecraft.player != null && this.minecraft.gameMode != null && selectedRecipe < recipeList.size()) {
//			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
//			ClientPlayNetworking.send(new CraftFromHandCraftingPacket(
//					this.recipeList.get(selectedRecipe).id()
//			));
//		}
//	}

	private void craft() {
		if (this.selectedRecipe >= 0 && this.selectedRecipe < this.recipeList.size()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
			ClientPlayNetworking.send(new CraftFromHandCraftingPacket(
					this.recipeList.get(this.selectedRecipe).recipeIdentifier()
			));
		}
	}

//	private void calculateCraftingStatus() {
//		boolean craftButtonActive = false;
//		Level world = this.menu.getPlayerInventory().player.level();
//		List<RecipeHolder<RPGCraftingRecipe>> activeRecipeList = this.recipeList;
//		int selectedRecipe = this.menu.getSelectedRecipe();
//
//		this.menu.getCraftingResultInventory().clearContent();
//		this.menu.getCraftingResultIngredientsInventory().clearContent();
//
//		if (selectedRecipe >= 0 && selectedRecipe < activeRecipeList.size()) {
//
//			((SlotCustomization) this.menu.slots.get(36)).slotcustomizationapi$setDisabledOverride(false);
//
//			RecipeHolder<RPGCraftingRecipe> craftingRecipeEntry = activeRecipeList.get(selectedRecipe);
//
//			this.menu.getCraftingResultInventory().addItem(craftingRecipeEntry.value().result.create().copy());
//
//			List<RPGCraftingRecipe.RPGItemStackIngredient> itemStackIngredients = craftingRecipeEntry.value().rpgItemStackIngredients;
//			for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : itemStackIngredients) {
//				this.menu.getCraftingResultIngredientsInventory().addItem(itemStackIngredient.itemStack().create().copy());
//			}
//
//			// TODO slotDisplays

	/// /			List<RPGCraftingRecipe.RPGIngredient> rpgIngredients = craftingRecipeEntry.value().rpgIngredients;
	/// /			for (RPGCraftingRecipe.RPGIngredient rpgIngredient : rpgIngredients) {
	/// /				ItemStack[] ingredientItemStacks = rpgIngredient.ingredient().getMatchingStacks();
	/// /				// TODO cycle through all itemStacks
	/// /				this.menu.getCraftingResultIngredientsInventory().addItem(ingredientItemStacks[0].copy());
	/// /			}
//			int ingredientAmount = 0;
//			for (ItemStack itemStack : this.menu.getCraftingResultIngredientsInventory().items) {
//				if (!itemStack.isEmpty()) {
//					ingredientAmount++;
//				}
//			}
//			for (int i = 0; i < 8; i++) {
//				((SlotCustomization) this.menu.slots.get(37 + i)).slotcustomizationapi$setDisabledOverride(i >= ingredientAmount);
//			}
//
//			// recipe description
//			Identifier id = craftingRecipeEntry.id().identifier();
//			String craftingResultDescriptionString = "recipe." + id.getNamespace() + "." + id.getPath() + ".description";
//			MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
//			if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
//				newCraftingResultDescription = Component.empty();
//			}
//			this.craftingResultDescription = newCraftingResultDescription;
//
//			if (craftingRecipeEntry.value().upgradedItemStack.isPresent()) {
//				this.craftButton.setX(this.leftPos + 150);
//				this.craftButton.setWidth(127);
//				((SlotCustomization) this.menu.slots.get(45)).slotcustomizationapi$setDisabledOverride(false);
//			} else {
//				this.craftButton.setX(this.leftPos + 130);
//				this.craftButton.setWidth(147);
//				((SlotCustomization) this.menu.slots.get(45)).slotcustomizationapi$setDisabledOverride(true);
//			}
//
//			craftButtonActive = craftingRecipeEntry.value().matches(this.menu.getCraftingInputInventory(), world);
//		} else {
//			for (int i = 0; i < 9; i++) {
//				((SlotCustomization) this.menu.slots.get(36 + i)).slotcustomizationapi$setDisabledOverride(true);
//			}
//		}
//		this.craftButton.active = craftButtonActive;
//	}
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
		this.calculateCraftingStatus();
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.recipeListMouseClicked = false;
//		this.craftingTabListMouseClicked = false;
//		if (this.currentTabIndex >= 0) {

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

//			i = this.leftPos + 49 + 1;
//			j = this.topPos + 17 + 1;
//			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + (this.isStashTabActive ? 101 : 128) - 2)) {
//				this.craftingTabListMouseClicked = true;
//				return true;
//			}
//		}

		return super.mouseClicked(event, doubleClick);
	}

//	@Override
//	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
//		this.mouseClicked = false;
//		int i = this.leftPos + 8;
//		int j = this.topPos + 63;
//		int k = this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH);
//
//		for (int l = this.scrollPosition; l < k; ++l) {
//			int m = l - this.scrollPosition;
//			double d = event.x() - (double) (i + m % RECIPE_FIELD_WIDTH * 18);
//			double e = event.y() - (double) (j + m / RECIPE_FIELD_WIDTH * 18);
//			if (d >= 0.0 && e >= 0.0 && d < 18.0 && e < 18.0 && this.minecraft.player != null && this.minecraft.gameMode != null && this.menu.clickMenuButton(this.minecraft.player, l)) {
//				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
//				if (this.isInBounds(l - this.scrollPosition)) {
//					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, l);
//				} else {
//					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, -1);
//				}
//
//				ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
//						1
//				));
//				return true;
//			}
//		}
//
//		i = this.leftPos + 119;
//		j = this.topPos + 63;
//		if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + 72)) {
//			this.mouseClicked = true;
//		}
//
//		return super.mouseClicked(event, doubleClick);
//	}

//	@Override
//	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
//		if (this.mouseClicked && this.shouldScroll()) {
//			int i = this.topPos + 62;
//			int j = i + 54;
//			this.scrollAmount = ((float) mouseY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
//			this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0F, 1.0F);
//			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) this.getMaxScroll()) + 0.5) * 3;
//			return true;
//		} else {
//			return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
//		}
//	}

//	@Override
//	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
//		if (this.shouldScroll()) {
//			int i = this.getMaxScroll();
//			float f = (float) verticalAmount / (float) i;
//			this.scrollAmount = Mth.clamp(this.scrollAmount - f, 0.0F, 1.0F);
//			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) i) + 0.5) * RECIPE_FIELD_WIDTH;
//		}
//
//		return true;
//	}

//	@Override
//	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
//		this.mouseClicked = false;
//		int i;
//		int j;
//		if (this.dataList.size() > VISIBLE_DATA_LIST_ENTRIES) {
//			i = this.width / 2 - 152;
//			j = 20;
//			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + 136)) {
//				this.mouseClicked = true;
//			}
//		}
//		return super.mouseClicked(event, doubleClick);
//	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.recipeListMouseClicked && this.shouldScrollRecipeList()) {
			int i = this.topPos + this.recipeFieldY;
			int j = i + (this.recipeFieldHeight * 18) + 2;
			this.recipeListScrollAmount = ((float) dy - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.recipeListScrollAmount = Mth.clamp(this.recipeListScrollAmount, 0.0F, 1.0F);
			this.recipeListScrollPosition = (int) ((double) (this.recipeListScrollAmount * (float) this.getMaxRecipeListScroll())/* + 0.5*/) * this.recipeFieldWidth;
			return true;
//		} else if (this.craftingTabListMouseClicked && this.shouldScrollCraftingTabList()) {
//			int i = this.visibleCraftingTabList.size() - (this.isStashTabActive ? 4 : 5);
//			float f = (float) dy / (float) i;
//			this.craftingTabListScrollAmount = Mth.clamp(this.craftingTabListScrollAmount + f, 0.0F, 1.0F);
//			this.craftingTabListScrollPosition = (int) ((double) (this.craftingTabListScrollAmount * (float) i));
//			updateWidgets();
//			return true;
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

//		i = this.leftPos + 7;
//		j = this.topPos + 17;
//		if (this.shouldScrollCraftingTabList()
//				&& x >= i && x <= i + 50
//				&& y >= j && y <= j + (this.isStashTabActive ? 101 : 128)) {
//			int f = this.visibleCraftingTabList.size() - (this.isStashTabActive ? 4 : 5);
//			float g = (float) scrollY / (float) f;
//			this.craftingTabListScrollAmount = Mth.clamp(this.craftingTabListScrollAmount - g, 0.0f, 1.0f);
//			this.craftingTabListScrollPosition = (int) ((double) (this.craftingTabListScrollAmount * (float) f));
//			updateWidgets();
//		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

//	@Override
//	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
//		if (this.mouseClicked && this.shouldScroll()) {
//			int i = this.topPos + 62;
//			int j = i + 54;
//			this.scrollAmount = ((float) event.y() - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
//			this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0F, 1.0F);
//			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) this.getMaxScroll()) + 0.5) * 3;
//			return true;
//		} else {
//			return super.mouseDragged(event, dx, dy);
//		}
//	}
//
//	@Override
//	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
//		if (this.shouldScroll()) {
//			int i = this.getMaxScroll();
//			float f = (float) scrollY / (float) i;
//			this.scrollAmount = Mth.clamp(this.scrollAmount - f, 0.0f, 1.0f);
//			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) i));
//		}
//		return super.mouseScrolled(x, y, scrollX, scrollY);
//	}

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
		graphics.text(this.font, Component.translatable("gui.hand_crafting.title_with_level", this.handCraftingLevel), this.titleLabelX, this.titleLabelY, -12566464, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x = this.leftPos;
		int y = this.topPos;
		int k;
		int m;
		boolean showInactiveSlots = RPGCraftingClient.showInactiveInventorySlots();

		graphics.blit(RenderPipelines.GUI_TEXTURED, HAND_CRAFTING_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DEFAULT_RECIPE_LIST_BACKGROUND_SPRITE, x + this.recipeFieldX, y + this.recipeFieldY, 2 + this.recipeFieldWidth * 18, 2 + this.recipeFieldHeight * 18);

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_TEXTURE, x + 118, y + this.recipeFieldY, 8, (this.recipeFieldHeight * 18) + 2);

		if (this.isSearchBarEnabled) {
			this.searchBox.extractRenderState(graphics, mouseX, mouseY, a);
		}
		this.extractRecipes(graphics, mouseX, mouseY, a);
		this.extractRecipeScroller(graphics, mouseX, mouseY, a);
		this.extractSelectedRecipe(graphics, mouseX, mouseY, a);

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 159 + (m * 18), 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + k * 18, y + 217, 18, 18);
		}

		if (this.renderUpgradedItemSlot) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 131, y + 126, 18, 18);
		}
	}

//	private void extractRecipes(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
//		int x;
//		int y;
//		int index = 0;
//		List<RecipeHolder<RPGCraftingRecipe>> recipeList = this.recipeList;
//		int recipeCounter = recipeList.size();
//		for (int i = this.scrollPosition; i < Math.min(this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH), recipeCounter); i++) {
//			if (i > recipeList.size()) {
//				break;
//			}
//			RPGCraftingRecipe craftingRecipe = recipeList.get(i).value();
//
//			x = this.leftPos + 8 + (index % RECIPE_FIELD_WIDTH * 18);
//			y = this.topPos + 63 + (index / RECIPE_FIELD_WIDTH) * 18;
//
//			ItemStack resultItemStack = craftingRecipe.result.create();
//			Identifier identifier;
//			if (i == this.menu.getSelectedRecipe()) {
//				identifier = RECIPE_SELECTED_TEXTURE;
//			} else if (mouseX >= x && mouseY >= y && mouseX < x + 18 && mouseY < y + 18) {
//				identifier = RECIPE_HIGHLIGHTED_TEXTURE;
//			} else {
//				identifier = RECIPE_TEXTURE;
//			}
//			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x, y, 18, 18);
//			if (mouseX >= x && mouseY >= y && mouseX < x + 16 && mouseY < y + 18) {
//				graphics.requestCursor(CursorTypes.POINTING_HAND);
//			}
//			graphics.item(resultItemStack, x + 1, y + 1);
//			graphics.itemDecorations(this.font, resultItemStack, x + 1, y + 1);
//
//			index++;
//		}
//	}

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

//	private void extractScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
//
//		int x = this.leftPos;
//		int y = this.topPos;
//		int k = (int) (65.0F * this.scrollAmount);
//		Identifier identifier = this.shouldScroll() ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE;
//		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x + 119, y + 63 + k, 6, 7);
//
//	}

//	private void extractSelectedRecipe(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
//
//		int x = this.leftPos;
//		int y = this.topPos;
//		int selectedRecipe = this.menu.getSelectedRecipe();
//		if (selectedRecipe != -1 && this.minecraft.level != null && selectedRecipe < recipeList.size()) {
//
//			ItemStack resultItemStack = this.menu.getCraftingResultInventory().getItem(0);
//			Component resultName;
//			int count = resultItemStack.getCount();
//			if (count > 1 && RPGCraftingClient.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
//				resultName = Component.translatable("gui.rpg_crafting.recipe_result.results_title", resultItemStack.getHoverName(), resultItemStack.getCount());
//			} else {
//				resultName = resultItemStack.getHoverName();
//			}
//			Integer color = resultItemStack.getRarity().color().getColor();
//			graphics.text(this.font, resultName, x + 155, y + 26, color != null ? color : 16777215, false);
//
//			if (this.craftingResultDescription != Component.EMPTY) {
//				graphics.textWithBackdrop(this.font, this.craftingResultDescription, x + 139, y + 42, 132, 16777215);
//			}
//
//			if (!this.menu.getCraftingResultIngredientsInventory().isEmpty()) {
//				graphics.text(this.font, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE), x + 135, y + 80, 16777215, false);
//			}
//
//		}
//	}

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
			if (count > 1 && RPGCraftingClient.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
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

				if ((RPGCraftingClient.CLIENT_CONFIG.always_show_recipe_description_tooltip.get() || list.size() > 4) && mouseX >= j && mouseY >= k && mouseX < j + 132 && mouseY < k + 39) {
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
		boolean bl = id < this.recipeList.size();
		return id >= 0 && bl;
	}

	private boolean shouldScrollRecipeList() {
		return this.recipeList.size() > (this.recipeFieldHeight * this.recipeFieldWidth);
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
