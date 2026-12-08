package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipeListEntry;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.inventory.RecipeListInputInventory;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.screen.slot.RPGCraftingResultSlot;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public class RecipeListScreenHandler extends AbstractContainerMenu {

	private final DataSlot selectedRecipe = DataSlot.standalone();
	private final DataSlot shouldScreenCalculateRecipeList = DataSlot.standalone();
	private final Level world;
	private List<RecipeHolder<RPGCraftingRecipe>> rpgCraftingRecipesList = new ArrayList<>(List.of());
	private List<RecipeHolder<RPGCraftingRecipe>> craftingListRecipesIdentifierList = new ArrayList<>(List.of());
	private final List<VisibleRPGCraftingRecipeListEntry> visibleRPGCraftingRecipeList = new ArrayList<>(List.of());
	private final Inventory playerInventory;
	private final RecipeListInputInventory input;
//	private final SimpleContainer craftingResultInventory;
//	private final SimpleContainer craftingResultIngredientsInventory;

	public RecipeListScreenHandler(int syncId, Inventory playerInventory, RecipeListData data) {

		this(syncId, playerInventory, data.visibleRPGCraftingRecipeList);
	}

	public RecipeListScreenHandler(int syncId, Inventory playerInventory, List<VisibleRPGCraftingRecipeListEntry> visibleRPGCraftingRecipeList) {
		super(RPGCraftingMenuTypes.CRAFTING_LIST_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
		this.world = playerInventory.player.level();
		this.input = new RecipeListInputInventory(1, this);
//		this.craftingResultInventory = new SimpleContainer(1);
//		this.craftingResultIngredientsInventory = new SimpleContainer(8);

		this.visibleRPGCraftingRecipeList.addAll(visibleRPGCraftingRecipeList);


//		this.updateRPGCraftingRecipesList();

		int i;
		// hotbar 0 - 8
		for (i = 0; i < 9; ++i) {
			this.addSlot(new Slot(playerInventory, i, 62 + i * 18, 209));
		}
		// main inventory 9 - 35
		for (i = 0; i < 3; ++i) {
			for (int j = 0; j < 9; ++j) {
				this.addSlot(new Slot(playerInventory, j + (i + 1) * 9, 62 + j * 18, 151 + i * 18));
			}
		}
		// input 36
		this.addSlot(new Slot(this.input, 0, 22, 62));

//		// crafting result slots 37
//		this.addSlot(new RPGCraftingResultSlot(this.craftingResultInventory, 0, 135, 22));
//
//		// crafting ingredient slots 38 - 45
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

		this.addDataSlot(this.selectedRecipe);
		this.selectedRecipe.set(-1);
		this.addDataSlot(this.shouldScreenCalculateRecipeList);
		this.shouldScreenCalculateRecipeList.set(0);
		this.populateRecipeLists();
	}

	public void slotsChanged(Container inventory) {
		if (inventory.equals(this.input)) {
			this.shouldScreenCalculateRecipeList.set(1);
			this.selectedRecipe.set(-1);
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		ItemStack itemStack = ItemStack.EMPTY;
		Slot slot2 = this.slots.get(slot);
		if (slot2 != null && slot2.hasItem()) {
			ItemStack itemStack2 = slot2.getItem();
			itemStack = itemStack2.copy();
			if (slot < 9) {
				if (!this.moveItemStackTo(itemStack2, 36, 37, false) && !this.slots.get(36).hasItem()) {
					return ItemStack.EMPTY;
				}
				if (!this.moveItemStackTo(itemStack2, 9, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slot < 36) {
				if (!this.moveItemStackTo(itemStack2, 36, 37, false) && !this.slots.get(36).hasItem()) {
					return ItemStack.EMPTY;
				}
				if (!this.moveItemStackTo(itemStack2, 0, 9, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(itemStack2, 0, 36, false)) {
				return ItemStack.EMPTY;
			}

			if (itemStack2.isEmpty()) {
				slot2.setByPlayer(ItemStack.EMPTY);
			} else {
				slot2.setChanged();
			}
		}

		return itemStack;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		this.selectedRecipe.set(id);
		return true;
	}

	public int getSelectedRecipe() {
		return this.selectedRecipe.get();
	}

	public void setSelectedRecipe(int newSelectedRecipe) {
		this.selectedRecipe.set(newSelectedRecipe);
	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	public RecipeListInputInventory getInput() {
		return input;
	}

//	public SimpleContainer getCraftingResultInventory() {
//		return this.craftingResultInventory;
//	}

//	public SimpleContainer getCraftingResultIngredientsInventory() {
//		return this.craftingResultIngredientsInventory;
//	}

	public MultipleStackRecipeInput getRecipeListInputInventory() {

		int inputSize = this.getInput().getContainerSize();

		SimpleContainer craftingInputInventory = new SimpleContainer(
				inputSize
		);

		for (int j = 0; j < inputSize; j++) {
			craftingInputInventory.setItem(j, this.getInput().getItem(j).copy());
		}
		return new MultipleStackRecipeInput(craftingInputInventory.getItems(), craftingInputInventory.getContainerSize());
	}

	public List<VisibleRPGCraftingRecipeListEntry> getVisibleRPGCraftingRecipeList() {
		return this.visibleRPGCraftingRecipeList;
	}

//	public List<RecipeHolder<RPGCraftingRecipe>> getCurrentCraftingRecipesList() {
//		return this.craftingListRecipesIdentifierList;
//	}

	public int shouldScreenCalculateRecipeList() {
		return this.shouldScreenCalculateRecipeList.get();
	}

	public void setShouldScreenCalculateRecipeList(int shouldScreenCalculateRecipeList) {
		this.shouldScreenCalculateRecipeList.set(shouldScreenCalculateRecipeList);
	}

//	public void updateRPGCraftingRecipesList() {
//		this.rpgCraftingRecipesList.clear();
//		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = this.world.recipeAccess().getSynchronizedRecipes().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();
//		this.rpgCraftingRecipesList.addAll(newRecipeEntryList);
//	}

	public void populateRecipeLists() {
		this.craftingListRecipesIdentifierList.clear();
		this.craftingListRecipesIdentifierList.addAll(this.rpgCraftingRecipesList);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.input);
		}
	}

	public record RecipeListData(
			List<VisibleRPGCraftingRecipeListEntry> visibleRPGCraftingRecipeList
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, RecipeListData> STREAM_CODEC = StreamCodec.ofMember(RecipeListData::write, RecipeListData::new);

		public RecipeListData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					VisibleRPGCraftingRecipeListEntry.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			VisibleRPGCraftingRecipeListEntry.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.visibleRPGCraftingRecipeList);
		}
	}
}