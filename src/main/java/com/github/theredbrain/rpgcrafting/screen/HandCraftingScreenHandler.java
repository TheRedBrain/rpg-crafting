package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerMixin;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.screen.slot.RPGCraftingResultSlot;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class HandCraftingScreenHandler extends AbstractContainerMenu {

	//	private final DataSlot selectedRecipe = DataSlot.standalone();
	private final DataSlot shouldScreenCalculateCraftingStatus = DataSlot.standalone();
	private final Level world;
	//	private List<RecipeHolder<RPGCraftingRecipe>> handCraftingRecipesIdentifierList = new ArrayList<>(List.of());
	private final Inventory playerInventory;
	private final SimpleContainer upgradedItemInventory;
	//	private final SimpleContainer upgradedItemInventory;
//	private final SimpleContainer craftingResultInventory;
//	private final SimpleContainer craftingResultIngredientsInventory;
	private final List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList = new ArrayList<>();
	private final int handCraftingLevel;

	public HandCraftingScreenHandler(int syncId, Inventory playerInventory, HandCraftingScreenHandler.HandCraftingMenuData data) {
		this(syncId, playerInventory, data.activeHandCraftingRecipeList, data.level);
	}

	public HandCraftingScreenHandler(int syncId, Inventory playerInventory, List<VisibleRPGCraftingRecipe> list, int handCraftingLevel) {
		super(RPGCraftingMenuTypes.HAND_CRAFTING_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
		this.world = playerInventory.player.level();
		this.upgradedItemInventory = new SimpleContainer(1);
		this.activeRPGCraftingRecipeList.addAll(list);
		this.handCraftingLevel = handCraftingLevel;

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

//		// crafting result slots 36
//		this.addSlot(new RPGCraftingResultSlot(this.craftingResultInventory, 0, 135, 22));
//
//		// crafting ingredient slots 37 - 44
//		for (i = 0; i < this.craftingResultIngredientsInventory.getContainerSize(); ++i) {
//			this.addSlot(new RPGCraftingResultSlot(this.craftingResultIngredientsInventory, i, 135 + (i * 18), 92));
//		}
//
		// upgraded item slot 36
		this.addSlot(new Slot(this.upgradedItemInventory, 0, 132, 127));

		// Inventory Size Attributes compatibility
		int activeHotbarSize = RPGCrafting.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = RPGCrafting.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}
		((SlotCustomization) this.slots.get(36)).slotcustomizationapi$setDisabledOverride(!RPGCrafting.SERVER_CONFIG.enable_upgraded_item_slot_for_hand_crafting.get());

		RPGCrafting.info("upgraded item slot is active: " + this.slots.get(36).isActive());
//		this.addDataSlot(this.selectedRecipe);
//		this.selectedRecipe.set(-1);
		this.addDataSlot(this.shouldScreenCalculateCraftingStatus);
		this.shouldScreenCalculateCraftingStatus.set(0);
//		this.populateRecipeLists();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		ItemStack itemStack = ItemStack.EMPTY;
		Slot slot2 = this.slots.get(slot);
		if (slot2 != null && slot2.hasItem()) {
			ItemStack itemStack2 = slot2.getItem();
			itemStack = itemStack2.copy();
			if (slot < 9) {
				if (!this.moveItemStackTo(itemStack2, 9, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slot < 36) {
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

//	@Override
//	public void slotsChanged(Container inventory) {
//		if (inventory == this.upgradedItemInventory && !this.upgradedItemInventory.getItem(0).isEmpty()) {
//			this.shouldScreenCalculateCraftingStatus.set(1);
//		}
//	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

//	@Override
//	public boolean clickMenuButton(Player player, int id) {
//		this.selectedRecipe.set(id);
//		return true;
//	}

//	@Override
//	public void removed(Player player) {
//		super.removed(player);
//		if (!player.level().isClientSide()) {
//			this.clearContainer(player, this.getUpgradedItemInventory());
//		}
//	}

//	public int getSelectedRecipe() {
//		return this.selectedRecipe.get();
//	}
//
//	public void setSelectedRecipe(int newSelectedRecipe) {
//		this.selectedRecipe.set(newSelectedRecipe);
//	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	public SimpleContainer getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public int getHandCraftingLevel() {
		return this.handCraftingLevel;
	}

	//
//	public SimpleContainer getCraftingResultInventory() {
//		return this.craftingResultInventory;
//	}
//
//	public SimpleContainer getCraftingResultIngredientsInventory() {
//		return this.craftingResultIngredientsInventory;
//	}
//
//	public List<RecipeHolder<RPGCraftingRecipe>> getCurrentCraftingRecipesList() {
//		return this.handCraftingRecipesIdentifierList;
//	}


	public List<VisibleRPGCraftingRecipe> getActiveRPGCraftingRecipeList() {
		return this.activeRPGCraftingRecipeList;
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

		SimpleContainer craftingInputInventory = new SimpleContainer(
				1
						+ playerHotbarSize
						+ playerInventorySize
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

		return new MultipleStackRecipeInput(craftingInputInventory.getItems(), craftingInputInventory.getContainerSize());
	}

//	public void updateRPGCraftingRecipesList() {
//		this.rpgCraftingRecipesList.clear();
//		List<RecipeHolder<RPGCraftingRecipe>> newRecipeEntryList = this.world.recipeAccess().getSynchronizedRecipes().getAllOfType(RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE).stream().toList();
//		for (RecipeEntry<RPGCraftingRecipe> entry : newRecipeEntryList) {
//			this.playerInventory. entry
//		}
//		this.rpgCraftingRecipesList.addAll(newRecipeEntryList);
//	}

//	public void populateRecipeLists() {
//
//		this.handCraftingRecipesIdentifierList.clear();
//		int handCraftingLevel = ((DuckPlayerMixin) this.playerInventory.player).rpgcrafting$getHandCraftingLevel();
//
//		for (RecipeHolder<RPGCraftingRecipe> rpgCraftingRecipeEntry : this.rpgCraftingRecipesList) {
//			if (rpgCraftingRecipeEntry.value().recipeCategory.isEmpty() && handCraftingLevel >= rpgCraftingRecipeEntry.value().level) {
//				this.handCraftingRecipesIdentifierList.add(rpgCraftingRecipeEntry);
//			}
//		}
//	}

	public record HandCraftingMenuData(
			List<VisibleRPGCraftingRecipe> activeHandCraftingRecipeList,
			int level
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, HandCraftingMenuData> STREAM_CODEC = StreamCodec.ofMember(HandCraftingMenuData::write, HandCraftingMenuData::new);

		public HandCraftingMenuData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf),
					ByteBufCodecs.INT.decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.activeHandCraftingRecipeList);
			ByteBufCodecs.INT.encode(registryByteBuf, this.level);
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
