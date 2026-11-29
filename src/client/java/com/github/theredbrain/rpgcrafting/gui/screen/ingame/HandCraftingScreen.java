package com.github.theredbrain.rpgcrafting.gui.screen.ingame;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.RPGCraftingClient;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.network.packet.CraftFromHandCraftingPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateHandCraftingScreenHandlerPropertyPacket;
import com.github.theredbrain.rpgcrafting.network.packet.UpdateHandCraftingScreenHandlerSelectedRecipePacket;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class HandCraftingScreen extends AbstractContainerScreen<HandCraftingScreenHandler> {
	private static final int RECIPE_FIELD_HEIGHT = 4;
	private static final int RECIPE_FIELD_WIDTH = 6;
	private static final Component HAND_CRAFT_BUTTON_LABEL_TEXT = Component.translatable("gui.hand_crafting.hand_craft_button_label");
	private static final Identifier RECIPE_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
	private static final Identifier RECIPE_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
	private static final Identifier RECIPE_TEXTURE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
	public static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/container/slot.png");
	private static final Identifier SCROLLER_VERTICAL_6_7_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7");
	private static final Identifier SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE = RPGCrafting.identifier("scroll_bar/scroller_vertical_6_7_disabled");
	private final int hotbarSize;
	private final int inventorySize;

	private List<RecipeHolder<RPGCraftingRecipe>> recipeList = new ArrayList<>();

	private Button craftButton;

	private MutableComponent craftingResultDescription = Component.empty();

	private float scrollAmount = 0.0f;
	private boolean mouseClicked = false;
	private int scrollPosition = 0;
	private final Player playerEntity;

	public HandCraftingScreen(HandCraftingScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
		this.playerEntity = inventory.player;
		this.hotbarSize = RPGCrafting.getActiveHotbarSize(inventory.player);
		this.inventorySize = RPGCrafting.getActiveInventorySize(inventory.player);
	}

	@Override
	protected void init() {
		this.imageWidth = 284;
		this.imageHeight = 233;

		this.inventoryLabelX = 62;
		this.inventoryLabelY = 139;
		super.init();

		this.craftButton = this.addRenderableWidget(Button.builder(HAND_CRAFT_BUTTON_LABEL_TEXT, button -> this.craft()).bounds(this.leftPos + 130, this.topPos + 116, 147, 20).build());

		ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
				1
		));
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.menu.shouldScreenCalculateCraftingStatus() != 0) {
			int oldSelectedRecipe = this.menu.getSelectedRecipe();
			int oldRecipeListHash = this.recipeList.hashCode();
			ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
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
			if (oldSelectedRecipe != newSelectedRecipe) {
				ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerSelectedRecipePacket(
						newSelectedRecipe
				));
			}
		}
	}

	private void updateRecipeList() {
		this.recipeList.clear();
		List<RecipeHolder<RPGCraftingRecipe>> newList = this.menu.getCurrentCraftingRecipesList();
		if (this.playerEntity instanceof LocalPlayer clientPlayerEntity) {
			for (RecipeHolder<RPGCraftingRecipe> recipeEntry : newList) {
				if (clientPlayerEntity.getRecipeBook().shouldDisplay(recipeEntry) || !recipeEntry.value().requiresUnlockAdvancement || RPGCrafting.SERVER_CONFIG.show_locked_recipes_in_hand_crafting_screen.get()) {
					this.recipeList.add(recipeEntry);
				}
			}
		}
	}

	private void craft() {
		int selectedRecipe = this.menu.getSelectedRecipe();
		if (this.minecraft != null && this.minecraft.player != null && this.minecraft.gameMode != null && selectedRecipe < recipeList.size()) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.master(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.0F));
			ClientPlayNetworking.send(new CraftFromHandCraftingPacket(
					this.recipeList.get(selectedRecipe).id().toString()
			));
		}
	}

	private void calculateCraftingStatus() {
		boolean craftButtonActive = false;
		Level world = this.menu.getPlayerInventory().player.getWorld();
		List<RecipeHolder<RPGCraftingRecipe>> activeRecipeList = this.recipeList;
		int selectedRecipe = this.menu.getSelectedRecipe();

		this.menu.getCraftingResultInventory().clear();
		this.menu.getCraftingResultIngredientsInventory().clear();

		if (selectedRecipe >= 0 && selectedRecipe < activeRecipeList.size()) {

			((SlotCustomization) this.menu.slots.get(36)).slotcustomizationapi$setDisabledOverride(false);

			RecipeHolder<RPGCraftingRecipe> craftingRecipeEntry = activeRecipeList.get(selectedRecipe);

			this.menu.getCraftingResultInventory().addStack(craftingRecipeEntry.value().result.copy());

			List<RPGCraftingRecipe.RPGItemStackIngredient> itemStackIngredients = craftingRecipeEntry.value().rpgItemStackIngredients;
			for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : itemStackIngredients) {
				this.menu.getCraftingResultIngredientsInventory().addStack(itemStackIngredient.itemStack().copy());
			}

			List<RPGCraftingRecipe.RPGIngredient> rpgIngredients = craftingRecipeEntry.value().rpgIngredients;
			for (RPGCraftingRecipe.RPGIngredient rpgIngredient : rpgIngredients) {
				ItemStack[] ingredientItemStacks = rpgIngredient.ingredient().getMatchingStacks();
				// TODO cycle through all itemStacks
				this.menu.getCraftingResultIngredientsInventory().addStack(ingredientItemStacks[0].copy());
			}
			int ingredientAmount = 0;
			for (ItemStack itemStack : this.menu.getCraftingResultIngredientsInventory().heldStacks) {
				if (!itemStack.isEmpty()) {
					ingredientAmount++;
				}
			}
			for (int i = 0; i < 8; i++) {
				((SlotCustomization) this.menu.slots.get(37 + i)).slotcustomizationapi$setDisabledOverride(i >= ingredientAmount);
			}

			// recipe description
			Identifier id = craftingRecipeEntry.id();
			String craftingResultDescriptionString = "recipe." + id.getNamespace() + "." + id.getPath() + ".description";
			MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
			if (newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
				newCraftingResultDescription = Component.empty();
			}
			this.craftingResultDescription = newCraftingResultDescription;

			if (craftingRecipeEntry.value().upgradedItemStackIngredient.isPresent()) {
				this.craftButton.setX(this.leftPos + 150);
				this.craftButton.setWidth(127);
				((SlotCustomization) this.menu.slots.get(45)).slotcustomizationapi$setDisabledOverride(false);
			} else {
				this.craftButton.setX(this.leftPos + 130);
				this.craftButton.setWidth(147);
				((SlotCustomization) this.menu.slots.get(45)).slotcustomizationapi$setDisabledOverride(true);
			}

			craftButtonActive = craftingRecipeEntry.value().matches(this.menu.getCraftingInputInventory(), world);
		} else {
			for (int i = 0; i < 9; i++) {
				((SlotCustomization) this.menu.slots.get(36 + i)).slotcustomizationapi$setDisabledOverride(true);
			}
		}
		this.craftButton.active = craftButtonActive;
	}

	@Override
	protected void renderLabels(GuiGraphics context, int mouseX, int mouseY) {
		context.drawString(this.font, this.getModifiedTitle(), this.titleLabelX, this.titleLabelY, 4210752, false);
		context.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
	}

	private Component getModifiedTitle() {
		if (this.playerEntity != null) {
			return Component.translatable("gui.hand_crafting.title_with_level", ((DuckPlayerEntityMixin) this.playerEntity).rpgcrafting$getHandCraftingLevel());
		} else {
			return this.title;
		}
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		this.renderTooltip(context, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		this.mouseClicked = false;
		int i = this.leftPos + 8;
		int j = this.topPos + 63;
		int k = this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH);

		for (int l = this.scrollPosition; l < k; ++l) {
			int m = l - this.scrollPosition;
			double d = mouseX - (double) (i + m % RECIPE_FIELD_WIDTH * 18);
			double e = mouseY - (double) (j + m / RECIPE_FIELD_WIDTH * 18);
			if (d >= 0.0 && e >= 0.0 && d < 18.0 && e < 18.0 && this.minecraft != null && this.minecraft.gameMode != null && this.menu.onButtonClick(this.minecraft.player, l)) {
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.master(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
				if (this.isInBounds(l - this.scrollPosition)) {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.syncId, l);
				} else {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.syncId, -1);
				}

				ClientPlayNetworking.send(new UpdateHandCraftingScreenHandlerPropertyPacket(
						1
				));
				return true;
			}
		}

		i = this.leftPos + 119;
		j = this.topPos + 63;
		if (mouseX >= (double) i && mouseX < (double) (i + 6) && mouseY >= (double) j && mouseY < (double) (j + 72)) {
			this.mouseClicked = true;
		}

		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (this.mouseClicked && this.shouldScroll()) {
			int i = this.topPos + 62;
			int j = i + 54;
			this.scrollAmount = ((float) mouseY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
			this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0F, 1.0F);
			this.scrollPosition = (int) ((double) (this.scrollAmount * (float) this.getMaxScroll()) + 0.5) * 3;
			return true;
		} else {
			return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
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
	public void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
		int x = this.leftPos;
		int y = this.topPos;
		int k;
		int m;
		boolean showInactiveSlots = RPGCraftingClient.showInactiveInventorySlots();

		context.blit(RPGCrafting.identifier("textures/gui/container/crafting_bench/hand_crafting_background.png"), x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

		for (k = 0; k < (showInactiveSlots ? 27 : Math.min(this.inventorySize, 27)); ++k) {
			m = (k / 9);
			context.blit(SLOT_TEXTURE, x + 61 + (k - (m * 9)) * 18, y + 150 + (m * 18), 0, 0, 18, 18, 18, 18);
		}
		for (k = 0; k < (showInactiveSlots ? 9 : Math.min(this.hotbarSize, 9)); ++k) {
			context.blit(SLOT_TEXTURE, x + 61 + k * 18, y + 208, 0, 0, 18, 18, 18, 18);
		}

		int index = 0;
		List<RecipeHolder<RPGCraftingRecipe>> recipeList = this.recipeList;
		int recipeCounter = recipeList.size();
		for (int i = this.scrollPosition; i < Math.min(this.scrollPosition + (RECIPE_FIELD_HEIGHT * RECIPE_FIELD_WIDTH), recipeCounter); i++) {
			if (i > recipeList.size()) {
				break;
			}
			RPGCraftingRecipe craftingRecipe = recipeList.get(i).value();
			if (craftingRecipe != null && this.minecraft != null && this.minecraft.level != null) {

				x = this.leftPos + 8 + (index % RECIPE_FIELD_WIDTH * 18);
				y = this.topPos + 63 + (index / RECIPE_FIELD_WIDTH) * 18;

				ItemStack resultItemStack = craftingRecipe.getResult(this.minecraft.level.registryAccess());
				Identifier identifier;
				if (i == this.menu.getSelectedRecipe()) {
					identifier = RECIPE_SELECTED_TEXTURE;
				} else if (mouseX >= x && mouseY >= y && mouseX < x + 18 && mouseY < y + 18) {
					identifier = RECIPE_HIGHLIGHTED_TEXTURE;
				} else {
					identifier = RECIPE_TEXTURE;
				}
				context.blitSprite(identifier, x, y, 18, 18);
				context.renderFakeItem(resultItemStack, x + 1, y + 1);
				context.drawItemInSlot(this.font, resultItemStack, x + 1, y + 1);

				index++;
			}
		}
		x = this.leftPos;
		y = this.topPos;
		k = (int) (65.0F * this.scrollAmount);
		Identifier identifier = this.shouldScroll() ? SCROLLER_VERTICAL_6_7_TEXTURE : SCROLLER_VERTICAL_6_7_DISABLED_TEXTURE;
		context.blitSprite(identifier, x + 119, y + 63 + k, 6, 7);

		int selectedRecipe = this.menu.getSelectedRecipe();
		if (selectedRecipe != -1 && this.minecraft != null && this.minecraft.level != null && selectedRecipe < recipeList.size()) {

			ItemStack resultItemStack = this.menu.getCraftingResultInventory().getStack(0);
			Component resultName;
			int count = resultItemStack.getCount();
			if (count > 1 && RPGCraftingClient.CLIENT_CONFIG.show_item_count_in_recipe_description.get()) {
				resultName = Component.translatable("gui.rpg_crafting.recipe_result.results_title", resultItemStack.getHoverName(), resultItemStack.getCount());
			} else {
				resultName = resultItemStack.getHoverName();
			}
			Integer color = resultItemStack.getRarity().color().getColor();
			context.drawString(this.font, resultName, x + 155, y + 26, color != null ? color : 16777215, false);

			if (this.craftingResultDescription != Component.EMPTY) {
				context.drawTextWrapped(this.font, this.craftingResultDescription, x + 139, y + 42, 132, 16777215);
			}

			if (!this.menu.getCraftingResultIngredientsInventory().isEmpty()) {
				context.drawString(this.font, Component.translatable("gui.rpg_crafting.recipe_result.ingredients_title").withStyle(ChatFormatting.UNDERLINE), x + 135, y + 80, 16777215, false);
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
