package com.github.theredbrain.rpgcrafting.client.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingBenchTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipeListEntry;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateRecipeListScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateRecipeListScreenHandlerSelectedRecipePacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.screen.RecipeListScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.slot.RPGCraftingResultSlot;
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
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class RecipeListScreen extends AbstractContainerScreen<RecipeListScreenHandler> {
	private static final int RECIPE_FIELD_HEIGHT = 4;
	private static final int RECIPE_FIELD_WIDTH = 3;
	private static final Identifier RECIPE_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
	private static final Identifier RECIPE_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
	private static final Identifier RECIPE_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("container/slot");
	private static final Identifier SCROLLER_VERTICAL_6_7_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7");
	private static final Identifier SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7_disabled");
	public static final Identifier CRAFTING_LIST_BACKGROUND_TEXTURE = RPGCrafting.identifier("textures/gui/container/crafting_bench/crafting_list_background.png");
	private final int hotbarSize;
	private final int inventorySize;
	private SlotDisplay resultDisplay = SlotDisplay.Empty.INSTANCE;
	private final List<SlotDisplay> ingredientDisplayList = new ArrayList<>();

	private List<VisibleRPGCraftingRecipeListEntry> recipeList = new ArrayList<>();

	private Button craftButton;

	private MutableComponent craftingResultDescription = Component.empty();

	private float scrollAmount = 0.0f;
	private boolean mouseClicked = false;
	private int scrollPosition = 0;

	public RecipeListScreen(RecipeListScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title, 284, 233);
		this.hotbarSize = RPGCrafting.getActiveHotbarSize(inventory.player);
		this.inventorySize = RPGCrafting.getActiveInventorySize(inventory.player);
	}

	@Override
	protected void init() {
		this.inventoryLabelX = 62;
		this.inventoryLabelY = 139;
		super.init();

		this.craftButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> {
		}).bounds(this.leftPos + 130, this.topPos + 116, 147, 20).build());
		this.craftButton.active = false;

		ClientPlayNetworking.send(new UpdateRecipeListScreenHandlerPropertyPacket(
				1
		));
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.menu.shouldScreenCalculateRecipeList() != 0) {
			int oldSelectedRecipe = this.menu.getSelectedRecipe();
			int oldRecipeListHash = this.recipeList.hashCode();
			ClientPlayNetworking.send(new UpdateRecipeListScreenHandlerPropertyPacket(
					0
			));
			this.updateRecipeList();
			this.calculateCraftingStatus();
			int newSelectedRecipe = oldSelectedRecipe;
			if (oldRecipeListHash != this.recipeList.hashCode()) {
				newSelectedRecipe = -1;
				this.scrollPosition = 0;
				this.scrollAmount = 0.0f;
			}
			ClientPlayNetworking.send(new UpdateRecipeListScreenHandlerSelectedRecipePacket(
					newSelectedRecipe
			));
		}
	}

	private void updateRecipeList() { // TODO
//		if (this.minecraft.player != null) {
			this.recipeList.clear();
			List<VisibleRPGCraftingRecipeListEntry> newList = this.menu.getVisibleRPGCraftingRecipeList();
			for (VisibleRPGCraftingRecipeListEntry recipeEntry : newList) {
				if (recipeEntry.hasIngredient(this.menu.getRecipeListInputInventory())) {
					this.recipeList.add(recipeEntry);
				}
			}
//		}
	}

	private void calculateCraftingStatus() {
		int selectedRecipe = this.menu.getSelectedRecipe();

//		this.menu.getCraftingResultInventory().clearContent();
//		this.menu.getCraftingResultIngredientsInventory().clearContent();

		if (selectedRecipe >= 0 && selectedRecipe < this.recipeList.size()) {

//			((SlotCustomization) this.menu.slots.get(37)).slotcustomizationapi$setDisabledOverride(false);

			VisibleRPGCraftingRecipeListEntry craftingRecipeEntry = this.recipeList.get(selectedRecipe);

//			this.menu.getCraftingResultInventory().addItem(craftingRecipeEntry.value().result.create().copy());


			this.resultDisplay = new SlotDisplay.ItemStackSlotDisplay(craftingRecipeEntry.result());

			this.ingredientDisplayList.clear();
			for (RPGCraftingRecipe.RPGItemStackIngredient rpgItemStackIngredient : craftingRecipeEntry.rpgItemStackIngredients()) {
				this.ingredientDisplayList.add(new SlotDisplay.ItemStackSlotDisplay(rpgItemStackIngredient.itemStack()));
			}
			for (RPGCraftingRecipe.RPGIngredient rpgIngredient : craftingRecipeEntry.rpgIngredients()) {
				this.ingredientDisplayList.add(rpgIngredient.ingredient().display());
			}
//			List<RPGCraftingRecipe.RPGItemStackIngredient> itemStackIngredients = craftingRecipeEntry.rpgItemStackIngredients();
//			for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : itemStackIngredients) {
//				this.menu.getCraftingResultIngredientsInventory().addItem(itemStackIngredient.itemStack().create().copy());
//			}

//			// TODO slotDisplays
//			List<RPGCraftingRecipe.RPGIngredient> rpgIngredients = craftingRecipeEntry.rpgIngredients();
//			for (RPGCraftingRecipe.RPGIngredient rpgIngredient : rpgIngredients) {
//				ItemStack[] ingredientItemStacks = rpgIngredient.ingredient().getMatchingStacks();
//				// TODO cycle through all itemStacks
//				this.menu.getCraftingResultIngredientsInventory().addItem(ingredientItemStacks[0].copy());
//			}
//			int ingredientAmount = 0;
//			for (ItemStack itemStack : this.menu.getCraftingResultIngredientsInventory().items) {
//				if (!itemStack.isEmpty()) {
//					ingredientAmount++;
//				}
//			}
//			for (int i = 0; i < 8; i++) {
//				((SlotCustomization) this.menu.slots.get(38 + i)).slotcustomizationapi$setDisabledOverride(i >= ingredientAmount);
//			}

			// recipe description
			String craftingResultDescriptionString = craftingRecipeEntry.craftingResultDescriptionString();
			MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
			if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
				newCraftingResultDescription = Component.empty();
			}
			this.craftingResultDescription = newCraftingResultDescription;
//			this.craftingResultDescription = visibleRPGCraftingRecipeListEntry.craftingResultDescription();

			// recipe requirements
//			int tab = craftingRecipeEntry.value().tab;
//			String craftingResultTabString = tab == 0 ? "gui.hand_crafting.title" :
//					tab == 1 ? "block.rpgcrafting.crafting_tab_1_provider_block" :
//							tab == 2 ? "block.rpgcrafting.crafting_tab_2_provider_block" :
//									tab == 3 ? "block.rpgcrafting.crafting_tab_3_provider_block" :
//											tab == 4 ? "block.rpgcrafting.crafting_tab_4_provider_block" :
//													"";

//			this.craftButton.setMessage(visibleRPGCraftingRecipeListEntry.craftButtonMessage());

			this.craftButton.setMessage(Component.translatable("gui.rpg_crafting.recipe_result.requirements_button", Component.translatable(craftingRecipeEntry.craftButtonMessage()), craftingRecipeEntry.level()));
			this.craftButton.setTooltip(Tooltip.create(Component.translatable("gui.rpg_crafting.recipe_result.requirements_button.tooltip")));

		} else {
			this.craftButton.setMessage(Component.empty());
			this.craftButton.setTooltip(Tooltip.create(Component.empty()));
			for (int i = 0; i < 9; i++) {
				((SlotCustomization) this.menu.slots.get(37 + i)).slotcustomizationapi$setDisabledOverride(true);
			}
		}
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.mouseClicked = false;
		int i = this.leftPos + 62;
		int j = this.topPos + 63;
		int k = this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH);

		for (int l = this.scrollPosition; l < k; ++l) {
			int m = l - this.scrollPosition;
			double d = event.x() - (double) (i + m % RECIPE_FIELD_WIDTH * 18);
			double e = event.y() - (double) (j + m / RECIPE_FIELD_WIDTH * 18);
			if (d >= 0.0 && e >= 0.0 && d < 18.0 && e < 18.0 && this.minecraft.player != null && this.minecraft.gameMode != null && this.menu.clickMenuButton(this.minecraft.player, l)) {
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
				if (this.isInBounds(l - this.scrollPosition)) {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, l);
				} else {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, -1);
				}

				ClientPlayNetworking.send(new UpdateRecipeListScreenHandlerPropertyPacket(
						1
				));
				return true;
			}
		}

		i = this.leftPos + 119;
		j = this.topPos + 27;
		if (event.x() >= (double) i && event.x() < (double) (i + 6) && event.y() >= (double) j && event.y() < (double) (j + 108)) {
			this.mouseClicked = true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.mouseClicked && this.shouldScroll()) {
			int i = this.topPos + 62;
			int j = i + 54;
			this.scrollAmount = ((float) event.y() - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0F, 1.0F);
			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) this.getMaxScroll()) + 0.5) * 3;
			return true;
		} else {
			return super.mouseDragged(event, dx, dy);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (this.shouldScroll()) {
			int i = this.getMaxScroll();
			float f = (float) verticalAmount / (float) i;
			this.scrollAmount = Mth.clamp(this.scrollAmount - f, 0.0F, 1.0F);
			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) i) + 0.5) * RECIPE_FIELD_WIDTH;
		}

		return true;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x = this.leftPos;
		int y = this.topPos;
		int k;
		int m;
		boolean showInactiveSlots = RPGCraftingClient.showInactiveInventorySlots();

		graphics.blit(RenderPipelines.GUI_TEXTURED, CRAFTING_LIST_BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 150 + (m * 18), 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, x + 61 + k * 18, y + 208, 18, 18);
		}

		this.extractRecipes(graphics, mouseX, mouseY, a);
		this.extractScroller(graphics, mouseX, mouseY, a);
		this.extractSelectedRecipe(graphics, mouseX, mouseY, a);
	}

	private void extractRecipes(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		int x;
		int y;
		int index = 0;
		List<VisibleRPGCraftingRecipeListEntry> recipeList = this.recipeList;
		int recipeCounter = recipeList.size();
		for (int i = this.scrollPosition; i < Math.min(this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH), recipeCounter); i++) {
			if (i > recipeList.size()) {
				break;
			}
			VisibleRPGCraftingRecipeListEntry visibleRPGCraftingRecipeListEntry = recipeList.get(i);

			x = this.leftPos + 62 + (index % RECIPE_FIELD_WIDTH * 18);
			y = this.topPos + 63 + (index / RECIPE_FIELD_WIDTH) * 18;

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
			ItemStack resultItemStack = visibleRPGCraftingRecipeListEntry.result().create();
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

			VisibleRPGCraftingRecipeListEntry visibleRPGCraftingRecipeListEntry = this.recipeList.get(selectedRecipe);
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
			graphics.text(this.font, resultName, x + 155, y + 26, color != null ? color : 16777215, false);
//			ContextMap contextMap = SlotDisplayContext.fromLevel(Objects.requireNonNull(this.minecraft.level));
//			ItemStack resultItemStack = resultDisplay.resolveForFirstStack(contextMap);
			graphics.item(resultDisplayStack, x + 135, y + 22);
			graphics.itemDecorations(this.font, resultDisplayStack, x + 135, y + 22);

			if (this.craftingResultDescription != Component.EMPTY) {
				graphics.textWithBackdrop(this.font, this.craftingResultDescription, x + 139, y + 42, 132, 16777215);
			}

			if (!this.ingredientDisplayList.isEmpty()) {
				graphics.text(this.font, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE), x + 135, y + 80, 16777215, false);
			}

			for (int i = 0; i < Math.min(this.ingredientDisplayList.size(), 8); ++i) {
				ItemStack ingredientDisplayStack = this.ingredientDisplayList.get(i).resolveForFirstStack(contextMap);
				graphics.item(ingredientDisplayStack, x + 135 + (i * 18), y + 92);
				graphics.itemDecorations(this.font, ingredientDisplayStack, x + 135 + (i * 18), y + 92);
			}
		}
	}

	private boolean isInBounds(int id) {
		boolean bl = id < this.recipeList.size();
		return id >= 0 && bl;
	}

	private boolean shouldScroll() {
		return this.recipeList.size() > (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH);
	}

	protected int getMaxScroll() {
		int overflowAmount = Math.max(0, this.recipeList.size() - (RECIPE_FIELD_WIDTH * RECIPE_FIELD_HEIGHT));
		return overflowAmount / RECIPE_FIELD_WIDTH + (overflowAmount % RECIPE_FIELD_WIDTH > 0 ? 1 : 0);
	}
}
