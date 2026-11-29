package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.ScreenHandlerTypesRegistry;
import com.github.theredbrain.rpgcrafting.screen.slot.RPGCraftingResultSlot;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
import com.mojang.serialization.Codec;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class HandCraftingScreenHandler extends ScreenHandler {

	private final Property selectedRecipe = Property.create();
	private final Property shouldScreenCalculateCraftingStatus = Property.create();
	private final World world;
	private List<RecipeEntry<RPGCraftingRecipe>> rpgCraftingRecipesList = new ArrayList<>(List.of());
	private List<RecipeEntry<RPGCraftingRecipe>> handCraftingRecipesIdentifierList = new ArrayList<>(List.of());
	private final PlayerInventory playerInventory;
	private final SimpleInventory upgradedItemInventory;
	private final SimpleInventory craftingResultInventory;
	private final SimpleInventory craftingResultIngredientsInventory;

	public HandCraftingScreenHandler(int syncId, PlayerInventory playerInventory) {
		super(ScreenHandlerTypesRegistry.HAND_CRAFTING_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
		this.world = playerInventory.player.getEntityWorld();
		this.upgradedItemInventory = new SimpleInventory(1);
		this.craftingResultInventory = new SimpleInventory(1);
		this.craftingResultIngredientsInventory = new SimpleInventory(8);

		this.updateRPGCraftingRecipesList();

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

		// crafting result slots 36
		this.addSlot(new RPGCraftingResultSlot(this.craftingResultInventory, 0, 135, 22));

		// crafting ingredient slots 37 - 44
		for (i = 0; i < this.craftingResultIngredientsInventory.size(); ++i) {
			this.addSlot(new RPGCraftingResultSlot(this.craftingResultIngredientsInventory, i, 135 + (i * 18), 92));
		}

		// upgraded item slot 45
		this.addSlot(new RPGCraftingResultSlot(this.upgradedItemInventory, 0, 131, 117));

		// Inventory Size Attributes compatibility
		int activeHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}

		this.addProperty(this.selectedRecipe);
		this.selectedRecipe.set(-1);
		this.addProperty(this.shouldScreenCalculateCraftingStatus);
		this.shouldScreenCalculateCraftingStatus.set(0);
		this.populateRecipeLists();
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slot) {
		ItemStack itemStack = ItemStack.EMPTY;
		Slot slot2 = this.slots.get(slot);
		if (slot2 != null && slot2.hasStack()) {
			ItemStack itemStack2 = slot2.getStack();
			itemStack = itemStack2.copy();
			if (slot < 9) {
				if (!this.insertItem(itemStack2, 9, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slot < 36) {
				if (!this.insertItem(itemStack2, 0, 9, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.insertItem(itemStack2, 0, 36, false)) {
				return ItemStack.EMPTY;
			}

			if (itemStack2.isEmpty()) {
				slot2.setStack(ItemStack.EMPTY);
			} else {
				slot2.markDirty();
			}
		}

		return itemStack;
	}

	@Override
	public void onContentChanged(Inventory inventory) {
		if (inventory == this.upgradedItemInventory && !this.upgradedItemInventory.getStack(0).isEmpty()) {
			this.shouldScreenCalculateCraftingStatus.set(1);
		}
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return true;
	}

	@Override
	public boolean onButtonClick(PlayerEntity player, int id) {
		this.selectedRecipe.set(id);
		return true;
	}

	@Override
	public void onClosed(PlayerEntity player) {
		super.onClosed(player);
		if (!player.getEntityWorld().isClient()) {
			this.dropInventory(player, this.getUpgradedItemInventory());
		}
	}

	public int getSelectedRecipe() {
		return this.selectedRecipe.get();
	}

	public void setSelectedRecipe(int newSelectedRecipe) {
		this.selectedRecipe.set(newSelectedRecipe);
	}

	public PlayerInventory getPlayerInventory() {
		return this.playerInventory;
	}

	public SimpleInventory getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public SimpleInventory getCraftingResultInventory() {
		return this.craftingResultInventory;
	}

	public SimpleInventory getCraftingResultIngredientsInventory() {
		return this.craftingResultIngredientsInventory;
	}

	public List<RecipeEntry<RPGCraftingRecipe>> getCurrentCraftingRecipesList() {
		return this.handCraftingRecipesIdentifierList;
	}

	public int shouldScreenCalculateCraftingStatus() {
		return this.shouldScreenCalculateCraftingStatus.get();
	}

	public void setShouldScreenCalculateCraftingStatus(int shouldScreenCalculateCraftingStatus) {
		this.shouldScreenCalculateCraftingStatus.set(shouldScreenCalculateCraftingStatus);
	}

	public MultipleStackRecipeInput getCraftingInputInventory() {

		int playerHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);

		int playerInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);

		SimpleInventory craftingInputInventory = new SimpleInventory(
				1
						+ playerHotbarSize
						+ playerInventorySize
		);

		craftingInputInventory.setStack(0, this.getUpgradedItemInventory().getStack(0).copy());
		int k = 1;
		int j;
		for (j = 0; j < playerHotbarSize; j++) {
			craftingInputInventory.setStack(k + j, this.getPlayerInventory().getStack(j).copy());
		}
		k = k + playerHotbarSize;

		for (j = 0; j < playerInventorySize; j++) {
			craftingInputInventory.setStack(k + j, this.getPlayerInventory().getStack(9 + j).copy());
		}

		return new MultipleStackRecipeInput(craftingInputInventory.getHeldStacks(), craftingInputInventory.size());
	}

	public void updateRPGCraftingRecipesList() {
		this.rpgCraftingRecipesList.clear();
		List<RecipeEntry<RPGCraftingRecipe>> newRecipeEntryList = this.world.getRecipeManager().getSynchronizedRecipes().getAllOfType(RPGCraftingRecipe.Type.INSTANCE).stream().toList();
//		for (RecipeEntry<RPGCraftingRecipe> entry : newRecipeEntryList) {
//			this.playerInventory. entry
//		}
		this.rpgCraftingRecipesList.addAll(newRecipeEntryList);
	}

	public void populateRecipeLists() {

		this.handCraftingRecipesIdentifierList.clear();
		int handCraftingLevel = ((DuckPlayerEntityMixin) this.playerInventory.player).rpgcrafting$getHandCraftingLevel();

		for (RecipeEntry<RPGCraftingRecipe> rpgCraftingRecipeEntry : this.rpgCraftingRecipesList) {
			if (rpgCraftingRecipeEntry.value().tab == 0 && handCraftingLevel >= rpgCraftingRecipeEntry.value().level) {
				this.handCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
			}
		}
	}

//	public record CraftingBenchBlockData(
//			BlockPos blockPos,
//			int initialTab,
//			byte tabProvidersInReach,
//			byte storageProvidersInReach,
//			int[] tabLevels
//	) {
//
//		public static final PacketCodec<RegistryByteBuf, CraftingBenchBlockScreenHandler.CraftingBenchBlockData> PACKET_CODEC = PacketCodec.of(CraftingBenchBlockScreenHandler.CraftingBenchBlockData::write, CraftingBenchBlockScreenHandler.CraftingBenchBlockData::new);
//
//		public CraftingBenchBlockData(RegistryByteBuf registryByteBuf) {
//			this(registryByteBuf.readBlockPos(), registryByteBuf.readInt(), registryByteBuf.readByte(), registryByteBuf.readByte(), registryByteBuf.readIntArray());
//		}
//
//		private void write(RegistryByteBuf registryByteBuf) {
//			registryByteBuf.writeBlockPos(blockPos);
//			registryByteBuf.writeInt(initialTab);
//			registryByteBuf.writeByte(tabProvidersInReach);
//			registryByteBuf.writeByte(storageProvidersInReach);
//			registryByteBuf.writeIntArray(tabLevels);
//		}
//	}
}
