package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.compatibility.ModCompatibilityHelper;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.inventory.RecipeListInputInventory;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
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

import java.util.ArrayList;
import java.util.List;

public class RecipeListMenu extends AbstractContainerMenu {

	private final DataSlot shouldScreenCalculateRecipeList = DataSlot.standalone();
	private final List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList = new ArrayList<>(List.of());
	private final RecipeListInputInventory input;

	public RecipeListMenu(int syncId, Inventory playerInventory, RecipeListData data) {

		this(syncId, playerInventory, data.activeRPGCraftingRecipeList);
	}

	public RecipeListMenu(int syncId, Inventory playerInventory, List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList) {
		super(RPGCraftingMenuTypes.CRAFTING_LIST_SCREEN_HANDLER, syncId);
		this.input = new RecipeListInputInventory(1, this);
		this.activeRPGCraftingRecipeList.addAll(activeRPGCraftingRecipeList);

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
		// input 36
		this.addSlot(new Slot(this.input, 0, 132, 127));

		// Inventory Size Attributes compatibility
		int activeHotbarSize = ModCompatibilityHelper.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = ModCompatibilityHelper.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}

		this.addDataSlot(this.shouldScreenCalculateRecipeList);
		this.shouldScreenCalculateRecipeList.set(0);
	}

	public void slotsChanged(Container inventory) {
		if (inventory.equals(this.input)) {
			this.shouldScreenCalculateRecipeList.set(1);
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

	public MultipleStackRecipeInput getRecipeListInputInventory() {

		int inputSize = this.input.getContainerSize();

		SimpleContainer craftingInputInventory = new SimpleContainer(
				inputSize
		);

		for (int j = 0; j < inputSize; j++) {
			craftingInputInventory.setItem(j, this.input.getItem(j).copy());
		}
		return new MultipleStackRecipeInput(craftingInputInventory.getItems(), craftingInputInventory.getContainerSize());
	}

	public List<VisibleRPGCraftingRecipe> getActiveRPGCraftingRecipeList() {
		return this.activeRPGCraftingRecipeList;
	}

	public int shouldScreenCalculateRecipeList() {
		return this.shouldScreenCalculateRecipeList.get();
	}

	public void setShouldScreenCalculateRecipeList(int shouldScreenCalculateRecipeList) {
		this.shouldScreenCalculateRecipeList.set(shouldScreenCalculateRecipeList);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.input);
		}
	}

	public record RecipeListData(
			List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, RecipeListData> STREAM_CODEC = StreamCodec.ofMember(RecipeListData::write, RecipeListData::new);

		public RecipeListData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.activeRPGCraftingRecipeList);
		}
	}
}