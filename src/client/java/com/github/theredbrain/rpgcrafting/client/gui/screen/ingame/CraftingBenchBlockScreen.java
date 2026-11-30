package com.github.theredbrain.rpgcrafting.client.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.client.gui.components.ItemButton;
import com.github.theredbrain.rpgcrafting.entity.DataAttachmentHelper;
import com.github.theredbrain.rpgcrafting.network.packet.CraftFromCraftingBenchPacket;
import com.github.theredbrain.rpgcrafting.network.packet.ToggleUseStashForCraftingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateCraftingBenchScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateCraftingBenchScreenHandlerSelectedRecipePacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class CraftingBenchBlockScreen extends AbstractContainerScreen<CraftingBenchBlockScreenHandler> {
	private static final int TAB_1 = 1;
	private static final int TAB_2 = 2;
	private static final int TAB_3 = 3;
	private static final int TAB_4 = 4;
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
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/container/slot.png");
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

	private List<RecipeHolder<RPGCraftingRecipe>> recipeList = new ArrayList<>();

	private Button toggleUseStashForCraftingButton;

	private Button toggleTab1Button;
	private Button toggleTab2Button;
	private Button toggleTab3Button;
	private Button toggleTab4Button;
	private Button toggleStorageTabButton;
	private Button toggleStandardCraftingButton;
	private Button toggleSpecialCraftingButton;
	private Button craftButton;
	private int currentTab;

	private MutableComponent craftingResultDescription = Component.empty();

	private float scrollAmount = 0.0f;
	private boolean mouseClicked = false;
	private boolean useStashForCrafting;
	private boolean isStorageArea0ProviderInReach;
	private boolean isStorageArea1ProviderInReach;
	private boolean isStorageArea2ProviderInReach;
	private boolean isStorageArea3ProviderInReach;
	private boolean isStorageArea4ProviderInReach;
	private int scrollPosition = 0;
	;
	private final Player playerEntity;

	public CraftingBenchBlockScreen(CraftingBenchBlockScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title, 284, 233);
		this.playerEntity = inventory.player;
		this.hotbarSize = RPGCrafting.getActiveHotbarSize(inventory.player);
		this.inventorySize = RPGCrafting.getActiveInventorySize(inventory.player);
	}

	@Override
	protected void init() {
		this.inventoryLabelX = 62;
		this.inventoryLabelY = 139;
		super.init();

		if (this.menu.isolated()) {
			this.recipeFieldHeight = 4;
			this.recipeFieldWidth = 6;
		} else {
			this.recipeFieldHeight = 4;
			this.recipeFieldWidth = 3;
		}

		this.isStorageArea0ProviderInReach = this.menu.isStorageArea0ProviderInReach();
		this.isStorageArea1ProviderInReach = this.menu.isStorageArea1ProviderInReach();
		this.isStorageArea2ProviderInReach = this.menu.isStorageArea2ProviderInReach();
		this.isStorageArea3ProviderInReach = this.menu.isStorageArea3ProviderInReach();
		this.isStorageArea4ProviderInReach = this.menu.isStorageArea4ProviderInReach();

		this.useStashForCrafting = DataAttachmentHelper.getUseStashForCraftingDataAttachment(this.playerEntity);
		this.toggleUseStashForCraftingButton = this.addRenderableWidget(Button.builder(useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT, button -> this.toggleUseStorageForCrafting()).bounds(this.leftPos + 61, this.topPos + 17, 104, 20).build());

		this.toggleTab1Button = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.crafting_tab_1_display_item.get()).getDefaultInstance())), button -> this.toggleTab(1)).dimensions(this.leftPos + 7, this.topPos + 17, 50, 20).build());
		this.toggleTab1Button.setTooltip(Tooltip.create(TOGGLE_TAB_1_BUTTON_LABEL_TEXT));

		this.toggleTab2Button = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.crafting_tab_2_display_item.get()).getDefaultInstance())), button -> this.toggleTab(2)).dimensions(this.leftPos + 7, this.topPos + 41, 50, 20).build());
		this.toggleTab2Button.setTooltip(Tooltip.create(TOGGLE_TAB_2_BUTTON_LABEL_TEXT));

		this.toggleTab3Button = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.crafting_tab_3_display_item.get()).getDefaultInstance())), button -> this.toggleTab(3)).dimensions(this.leftPos + 7, this.topPos + 65, 50, 20).build());
		this.toggleTab3Button.setTooltip(Tooltip.create(TOGGLE_TAB_3_BUTTON_LABEL_TEXT));

		this.toggleTab4Button = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.crafting_tab_4_display_item.get()).getDefaultInstance())), button -> this.toggleTab(4)).dimensions(this.leftPos + 7, this.topPos + 89, 50, 20).build());
		this.toggleTab4Button.setTooltip(Tooltip.create(TOGGLE_TAB_4_BUTTON_LABEL_TEXT));

		this.toggleStorageTabButton = this.addRenderableWidget(ItemButton.builder(Optional.of(ItemStackTemplate.fromNonEmptyStack(BuiltInRegistries.ITEM.getValue(RPGCrafting.SERVER_CONFIG.storage_tab_display_item.get()).getDefaultInstance())), button -> this.toggleTab(-1)).dimensions(this.leftPos + 7, this.topPos + 116, 50, 20).build());
		this.toggleStorageTabButton.setTooltip(Tooltip.create(TOGGLE_STORAGE_TAB_BUTTON_LABEL_TEXT));

		this.toggleStandardCraftingButton = this.addRenderableWidget(Button.builder(TOGGLE_STANDARD_CRAFTING_TAB_1_BUTTON_LABEL_TEXT, button -> this.toggleRecipeType(true)).bounds(this.leftPos + 61, this.topPos + 17, 65, 20).build());
		this.toggleSpecialCraftingButton = this.addRenderableWidget(Button.builder(TOGGLE_SPECIAL_CRAFTING_TAB_1_BUTTON_LABEL_TEXT, button -> this.toggleRecipeType(false)).bounds(this.leftPos + 61, this.topPos + 41, 65, 20).build());
		this.craftButton = this.addRenderableWidget(Button.builder(STANDARD_CRAFT_TAB_1_BUTTON_LABEL_TEXT, button -> this.craft()).bounds(this.leftPos + 130, this.topPos + 116, 147, 20).build());

		// redundant calls to avoid visual glitches
		this.updateRecipeList();
		this.updateWidgets();

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.menu.shouldScreenCalculateCraftingStatus() != 0) {
			int oldSelectedRecipe = this.menu.getSelectedRecipe();
			int oldRecipeListHash = this.recipeList.hashCode();
			ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
					0
			));
			this.updateRecipeList();
			this.updateWidgets();
			this.calculateCraftingStatus();
			int newSelectedRecipe = oldSelectedRecipe;
			if (oldRecipeListHash != this.recipeList.hashCode()) {
				newSelectedRecipe = -1;
				this.scrollPosition = 0;
				this.scrollAmount = 0.0f;
			}
			ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerSelectedRecipePacket(
					newSelectedRecipe
			));
		}
	}

	private void updateRecipeList() { // TODO
		this.recipeList.clear();
		List<RecipeHolder<RPGCraftingRecipe>> newList = this.menu.getCurrentCraftingRecipesList();
		if (this.playerEntity instanceof LocalPlayer clientPlayerEntity) {
			for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newList) {
				if (/*clientPlayerEntity.getRecipeBook().shouldDisplay(recipeEntry) || */!recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_crafting_screens.get()) {
					this.recipeList.add(recipeEntry);
				}
			}
		}
	}

	private void updateWidgets() {
		this.currentTab = menu.getCurrentTab();
		boolean isCurrentRecipeTypeStandard = menu.getCurrentRecipeType() == CraftingBenchBlockScreenHandler.RecipeType.STANDARD;

		for (int i = 36; i < 97; i++) {
			boolean showStorageSlots = this.currentTab == -1;
			if (i < 42) {
				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea0ProviderInReach));
			} else if (i < 50) {
				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea1ProviderInReach));
			} else if (i < 62) {
				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea2ProviderInReach));
			} else if (i < 76) {
				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea3ProviderInReach));
			} else {
				((SlotCustomization) this.menu.slots.get(i)).slotcustomizationapi$setDisabledOverride(!(showStorageSlots && this.isStorageArea4ProviderInReach));
			}
		}

		this.toggleUseStashForCraftingButton.visible = false;

		this.toggleStandardCraftingButton.visible = false;
		this.toggleSpecialCraftingButton.visible = false;
		this.craftButton.visible = false;

		this.toggleTab1Button.visible = false;
		this.toggleTab2Button.visible = false;
		this.toggleTab3Button.visible = false;
		this.toggleTab4Button.visible = false;
		this.toggleStorageTabButton.visible = this.menu.isStorageTabProviderInReach() && !this.menu.isolated();

		this.toggleTab1Button.active = this.currentTab != TAB_1 && !this.menu.isolated();
		this.toggleTab2Button.active = this.currentTab != TAB_2 && !this.menu.isolated();
		this.toggleTab3Button.active = this.currentTab != TAB_3 && !this.menu.isolated();
		this.toggleTab4Button.active = this.currentTab != TAB_4 && !this.menu.isolated();
		this.toggleStorageTabButton.active = this.currentTab != -1 && !this.menu.isolated();

		if (!this.menu.isolated()) {

			int y = this.topPos + 17;

			if (this.menu.isTab1ProviderInReach()) {
				this.toggleTab1Button.visible = true;
				this.toggleTab1Button.setY(y);
				y += 24;
			}
			if (this.menu.isTab2ProviderInReach()) {
				this.toggleTab2Button.visible = true;
				this.toggleTab2Button.setY(y);
				y += 24;
			}
			if (this.menu.isTab3ProviderInReach()) {
				this.toggleTab3Button.visible = true;
				this.toggleTab3Button.setY(y);
				y += 24;
			}
			if (this.menu.isTab4ProviderInReach()) {
				this.toggleTab4Button.visible = true;
				this.toggleTab4Button.setY(y);
			}
		}

		if (this.currentTab >= 1) {

			this.toggleStandardCraftingButton.visible = true;
			this.toggleSpecialCraftingButton.visible = true;
			this.craftButton.visible = true;

			this.toggleStandardCraftingButton.active = !isCurrentRecipeTypeStandard;
			this.toggleSpecialCraftingButton.active = isCurrentRecipeTypeStandard;

			this.toggleStandardCraftingButton.setX(this.menu.isolated() ? this.leftPos + 7 : this.leftPos + 61);
			this.toggleStandardCraftingButton.setWidth(this.menu.isolated() ? 117 : 63);

			this.toggleSpecialCraftingButton.setX(this.menu.isolated() ? this.leftPos + 7 : this.leftPos + 61);
			this.toggleSpecialCraftingButton.setWidth(this.menu.isolated() ? 117 : 63);

			Component toggleStandardCraftingButtonMessage = Component.empty();
			Component toggleSpecialCraftingButtonMessage = Component.empty();
			Component craftButtonMessage = Component.empty();

			if (this.currentTab == TAB_1) {
				toggleStandardCraftingButtonMessage = TOGGLE_STANDARD_CRAFTING_TAB_1_BUTTON_LABEL_TEXT;
				toggleSpecialCraftingButtonMessage = TOGGLE_SPECIAL_CRAFTING_TAB_1_BUTTON_LABEL_TEXT;
				craftButtonMessage = isCurrentRecipeTypeStandard ? STANDARD_CRAFT_TAB_1_BUTTON_LABEL_TEXT : SPECIAL_CRAFT_TAB_1_BUTTON_LABEL_TEXT;
			} else if (this.currentTab == TAB_2) {
				toggleStandardCraftingButtonMessage = TOGGLE_STANDARD_CRAFTING_TAB_2_BUTTON_LABEL_TEXT;
				toggleSpecialCraftingButtonMessage = TOGGLE_SPECIAL_CRAFTING_TAB_2_BUTTON_LABEL_TEXT;
				craftButtonMessage = isCurrentRecipeTypeStandard ? STANDARD_CRAFT_TAB_2_BUTTON_LABEL_TEXT : SPECIAL_CRAFT_TAB_2_BUTTON_LABEL_TEXT;
			} else if (this.currentTab == TAB_3) {
				toggleStandardCraftingButtonMessage = TOGGLE_STANDARD_CRAFTING_TAB_3_BUTTON_LABEL_TEXT;
				toggleSpecialCraftingButtonMessage = TOGGLE_SPECIAL_CRAFTING_TAB_3_BUTTON_LABEL_TEXT;
				craftButtonMessage = isCurrentRecipeTypeStandard ? STANDARD_CRAFT_TAB_3_BUTTON_LABEL_TEXT : SPECIAL_CRAFT_TAB_3_BUTTON_LABEL_TEXT;
			} else if (this.currentTab == TAB_4) {
				toggleStandardCraftingButtonMessage = TOGGLE_STANDARD_CRAFTING_TAB_4_BUTTON_LABEL_TEXT;
				toggleSpecialCraftingButtonMessage = TOGGLE_SPECIAL_CRAFTING_TAB_4_BUTTON_LABEL_TEXT;
				craftButtonMessage = isCurrentRecipeTypeStandard ? STANDARD_CRAFT_TAB_4_BUTTON_LABEL_TEXT : SPECIAL_CRAFT_TAB_4_BUTTON_LABEL_TEXT;
			}

			this.toggleStandardCraftingButton.setMessage(toggleStandardCraftingButtonMessage);
			this.toggleSpecialCraftingButton.setMessage(toggleSpecialCraftingButtonMessage);
			this.craftButton.setMessage(craftButtonMessage);

		} else {

			this.menu.getCraftingResultInventory().clearContent();
			this.menu.getCraftingResultIngredientsInventory().clearContent();

			this.toggleUseStashForCraftingButton.visible = true;

		}

//		this.scrollPosition = 0;
//		this.scrollAmount = 0.0f;
	}

	private void toggleUseStorageForCrafting() {
		this.useStashForCrafting = !this.useStashForCrafting;
		ClientPlayNetworking.send(new ToggleUseStashForCraftingPacket(
				this.useStashForCrafting
		));
		this.toggleUseStashForCraftingButton.setMessage(this.useStashForCrafting ? TOGGLE_USE_STASH_FOR_CRAFTING_ON_BUTTON_LABEL_TEXT : TOGGLE_USE_STASH_FOR_CRAFTING_OFF_BUTTON_LABEL_TEXT);

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void toggleTab(int tabIndex) {
		this.menu.setCurrentTab(tabIndex);
		this.menu.setCurrentRecipeType(true);

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void toggleRecipeType(boolean isStandard) {
		this.menu.setCurrentRecipeType(isStandard);

		ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
				1
		));
	}

	private void craft() {
		int selectedRecipe = this.menu.getSelectedRecipe();
		if (this.minecraft.player != null && this.minecraft.gameMode != null && selectedRecipe < recipeList.size()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
			ClientPlayNetworking.send(new CraftFromCraftingBenchPacket(
					this.recipeList.get(selectedRecipe).id(),
					DataAttachmentHelper.getUseStashForCraftingDataAttachment(this.minecraft.player)
			));
		}
	}

	private void calculateCraftingStatus() {
		boolean craftButtonActive = false;
		boolean hideCraftingResultItemStacks = true;
		if (this.currentTab >= 1) {
			Level world = this.menu.getPlayerInventory().player.level();
			List<RecipeHolder<RPGCraftingRecipe>> activeRecipeList = this.recipeList;
			int selectedRecipe = this.menu.getSelectedRecipe();

			this.menu.getCraftingResultInventory().clearContent();
			this.menu.getCraftingResultIngredientsInventory().clearContent();

			if (selectedRecipe >= 0 && selectedRecipe < activeRecipeList.size()) {

				hideCraftingResultItemStacks = false;

				((SlotCustomization) this.menu.slots.get(97)).slotcustomizationapi$setDisabledOverride(false);

				RecipeHolder<RPGCraftingRecipe> craftingRecipeEntry = activeRecipeList.get(selectedRecipe);

				this.menu.getCraftingResultInventory().addItem(craftingRecipeEntry.value().result.create().copy());

				List<RPGCraftingRecipe.RPGItemStackIngredient> itemStackIngredients = craftingRecipeEntry.value().rpgItemStackIngredients;
				for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : itemStackIngredients) {
					this.menu.getCraftingResultIngredientsInventory().addItem(itemStackIngredient.itemStack().create().copy());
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
				int ingredientAmount = 0;
				for (ItemStack itemStack : this.menu.getCraftingResultIngredientsInventory().items) {
					if (!itemStack.isEmpty()) {
						ingredientAmount++;
					}
				}
				// TODO scrollable list of ingredients?
				for (int i = 0; i < 8; i++) {
					((SlotCustomization) this.menu.slots.get(98 + i)).slotcustomizationapi$setDisabledOverride(i >= ingredientAmount);
				}

				// recipe description
				Identifier id = craftingRecipeEntry.id().identifier();
				String craftingResultDescriptionString = "recipe." + id.getNamespace() + "." + id.getPath() + ".description";
				MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
				if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
					newCraftingResultDescription = Component.empty();
				}
				this.craftingResultDescription = newCraftingResultDescription;

				if (craftingRecipeEntry.value().upgradedItemStackIngredient.isPresent()) {
					this.craftButton.setX(this.leftPos + 150);
					this.craftButton.setWidth(127);
					((SlotCustomization) this.menu.slots.get(106)).slotcustomizationapi$setDisabledOverride(false);
				} else {
					this.craftButton.setX(this.leftPos + 130);
					this.craftButton.setWidth(147);
					((SlotCustomization) this.menu.slots.get(106)).slotcustomizationapi$setDisabledOverride(true);
				}

				craftButtonActive = craftingRecipeEntry.value().matches(this.menu.getCraftingInputInventory(DataAttachmentHelper.getUseStashForCraftingDataAttachment(this.menu.getPlayerInventory().player)), world);
			}
		}
		this.craftButton.active = craftButtonActive;
		for (int i = 0; i < 9; i++) {
			((SlotCustomization) this.menu.slots.get(97 + i)).slotcustomizationapi$setDisabledOverride(hideCraftingResultItemStacks);
		}
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.mouseClicked = false;
		if (this.currentTab >= 1) {
			int i = this.leftPos + (this.menu.isolated() ? 8 : 62);
			int j = this.topPos + 63;
			int k = this.scrollPosition + (this.recipeFieldHeight * this.recipeFieldWidth);

			for (int l = this.scrollPosition; l < k; ++l) {
				int m = l - this.scrollPosition;
				double d = event.x() - (double) (i + m % this.recipeFieldWidth * 18);
				double e = event.y() - (double) (j + m / this.recipeFieldWidth * 18);
				if (d >= 0.0 && e >= 0.0 && d < 18.0 && e < 18.0 && this.minecraft.player != null && this.minecraft.gameMode != null && this.menu.clickMenuButton(this.minecraft.player, l)) {
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
					if (this.isInBounds(l - this.scrollPosition)) {
						this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, l);
					} else {
						this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, -1);
					}

					ClientPlayNetworking.send(new UpdateCraftingBenchScreenHandlerPropertyPacket(
							1
					));
					return true;
				}
			}

			i = this.leftPos + 119;
			j = this.topPos + 63;
			if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + 72)) {
				this.mouseClicked = true;
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double offsetX, double offsetY) {
		if (this.mouseClicked && this.shouldScroll()) {
			int i = this.topPos + 62;
			int j = i + 54;
			this.scrollAmount = ((float) offsetY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0F, 1.0F);
			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) this.getMaxScroll())/* + 0.5*/) * this.recipeFieldWidth;
			return true;
		} else {
			return super.mouseDragged(event, offsetX, offsetY);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (this.shouldScroll()) {
			int i = this.getMaxScroll();
			float f = (float) verticalAmount / (float) i;
			this.scrollAmount = Mth.clamp(this.scrollAmount - f, 0.0F, 1.0F);
			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) i)/* + 0.5*/) * this.recipeFieldWidth;
		}

		return true;
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics, final int xm, final int ym) {
		graphics.text(this.font, this.getModifiedTitle(), this.titleLabelX, this.titleLabelY, -12566464, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
	}

	private Component getModifiedTitle() {
		if (this.currentTab == 1) {
			return Component.translatable("gui.crafting_bench.tab_1_title", this.menu.getTabLevels()[0]);
		} else if (this.currentTab == 2) {
			return Component.translatable("gui.crafting_bench.tab_2_title", this.menu.getTabLevels()[1]);
		} else if (this.currentTab == 3) {
			return Component.translatable("gui.crafting_bench.tab_3_title", this.menu.getTabLevels()[2]);
		} else if (this.currentTab == 4) {
			return Component.translatable("gui.crafting_bench.tab_4_title", this.menu.getTabLevels()[3]);
		} else if (this.currentTab == -1) {
			return Component.translatable("gui.crafting_bench.stash_title");
		} else {
			return this.title;
		}
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x = this.leftPos;
		int y = this.topPos;
		int k;
		int m;
		boolean showInactiveSlots = RPGCraftingClient.showInactiveInventorySlots();

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			graphics.blit(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 150 + (m * 18), 0, 0, 18, 18, 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + k * 18, y + 208, 0, 0, 18, 18, 18, 18);
		}

		if (this.currentTab == -1) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, STORAGE_TAB_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
			if (this.isStorageArea0ProviderInReach) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_0_BACKGROUND_TEXTURE, x + 169, y + 18, 0, 0, 108, 18, 108, 18);
			}
			if (this.isStorageArea1ProviderInReach) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_1_BACKGROUND_TEXTURE, x + 205, y + 41, 0, 0, 72, 36, 72, 36);
			}
			if (this.isStorageArea2ProviderInReach) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_2_BACKGROUND_TEXTURE, x + 205, y + 82, 0, 0, 72, 54, 72, 54);
			}
			if (this.isStorageArea3ProviderInReach) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_3_BACKGROUND_TEXTURE, x + 68, y + 41, 0, 0, 126, 36, 126, 36);
			}
			if (this.isStorageArea4ProviderInReach) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, STASH_AREA_4_BACKGROUND_TEXTURE, x + 68, y + 82, 0, 0, 126, 54, 126, 54);
			}
		} else {

			graphics.blit(RenderPipelines.GUI_TEXTURED, RPGCrafting.identifier("textures/gui/container/crafting_bench/tab_" + this.currentTab + (this.menu.isolated() ? "_isolated" : "") + "_background.png"), x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

			this.extractRecipes(graphics, mouseX, mouseY, a);
			this.extractScroller(graphics, mouseX, mouseY, a);
			this.extractSelectedRecipe(graphics, mouseX, mouseY, a);
		}
	}

	private void extractRecipes(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x;
		int y;
		int index = 0;
		List<RecipeHolder<RPGCraftingRecipe>> recipeList = this.recipeList;
		int recipeCounter = recipeList.size();
		for (int i = this.scrollPosition; i < Math.min(this.scrollPosition + (this.recipeFieldHeight * this.recipeFieldWidth), recipeCounter); i++) {
			if (i > recipeList.size()) {
				break;
			}
			RPGCraftingRecipe craftingRecipe = recipeList.get(i).value();

			x = this.leftPos + (this.menu.isolated() ? 8 : 62) + (index % this.recipeFieldWidth * 18);
			y = this.topPos + 63 + (index / this.recipeFieldWidth) * 18;

			ItemStack resultItemStack = craftingRecipe.result.create();
			Identifier identifier;
			if (i == this.menu.getSelectedRecipe()) {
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
			graphics.item(resultItemStack, x + 1, y + 1);
			graphics.itemDecorations(this.font, resultItemStack, x + 1, y + 1);

			index++;
		}
	}

	private void extractScroller(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos;
		int y = this.topPos;
		int k = (int) (65.0F * this.scrollAmount);
		Identifier identifier = this.shouldScroll() ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, x + 119, y + 63 + k, 6, 7);

	}

	private void extractSelectedRecipe(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		int x = this.leftPos;
		int y = this.topPos;
		int selectedRecipe = this.menu.getSelectedRecipe();
		if (selectedRecipe != -1 && this.minecraft.level != null && selectedRecipe < recipeList.size()) {

			ItemStack resultItemStack = this.menu.getCraftingResultInventory().getItem(0);
			Component resultName;
			int count = resultItemStack.getCount();
			if (count > 1 && RPGCraftingClient.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
				resultName = Component.translatable("gui.rpg_crafting.recipe_result.results_title", resultItemStack.getHoverName(), resultItemStack.getCount());
			} else {
				resultName = resultItemStack.getHoverName();
			}
			Integer color = resultItemStack.getRarity().color().getColor();
			graphics.text(this.font, resultName, x + 155, y + 26, color != null ? color : 16777215, false);

			if (this.craftingResultDescription != Component.EMPTY) {
				graphics.textWithBackdrop(this.font, this.craftingResultDescription, x + 139, y + 42, 132, 16777215);
			}

			if (!this.menu.getCraftingResultIngredientsInventory().isEmpty()) {
				graphics.text(this.font, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE), x + 135, y + 80, 16777215, false);
			}

		}
	}

	private boolean isInBounds(int id) {
		if (this.menu.getCurrentTab() >= 0) {
			boolean bl = id < this.recipeList.size();
			return id >= 0 && bl;
		}
		return false;
	}

	private boolean shouldScroll() {
		return this.recipeList.size() > (this.recipeFieldHeight * this.recipeFieldWidth);
	}

	protected int getMaxScroll() {
		int overflowAmount = Math.max(0, this.recipeList.size() - (this.recipeFieldWidth * this.recipeFieldHeight));
		return overflowAmount / this.recipeFieldWidth + (overflowAmount % this.recipeFieldWidth > 0 ? 1 : 0);
	}
}
