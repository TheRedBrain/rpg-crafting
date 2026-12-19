package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.compatibility.ModCompatibilityHelper;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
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

public class HandCraftingMenu extends AbstractContainerMenu {

	private final DataSlot shouldScreenCalculateCraftingStatus = DataSlot.standalone();
	private final Inventory playerInventory;
	private final SimpleContainer upgradedItemInventory;
	private final List<VisibleRPGCraftingRecipe> activeRPGCraftingRecipeList = new ArrayList<>();
	private final int handCraftingLevel;

	public HandCraftingMenu(int syncId, Inventory playerInventory, HandCraftingMenu.HandCraftingMenuData data) {
		this(syncId, playerInventory, data.activeHandCraftingRecipeList, data.level);
	}

	public HandCraftingMenu(int syncId, Inventory playerInventory, List<VisibleRPGCraftingRecipe> list, int handCraftingLevel) {
		super(RPGCraftingMenuTypes.HAND_CRAFTING_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
		this.upgradedItemInventory = new SimpleContainer(1);
		this.activeRPGCraftingRecipeList.addAll(list);
		this.handCraftingLevel = handCraftingLevel;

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

		// upgraded item slot 36
		this.addSlot(new Slot(this.upgradedItemInventory, 0, 132, 127));

		// Inventory Size Attributes compatibility
		int activeHotbarSize = ModCompatibilityHelper.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = ModCompatibilityHelper.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}
		((SlotCustomization) this.slots.get(36)).slotcustomizationapi$setDisabledOverride(!RPGCraftingConfigs.SERVER_CONFIG.enable_upgraded_item_slot_for_hand_crafting.get());

		this.addDataSlot(this.shouldScreenCalculateCraftingStatus);
		this.shouldScreenCalculateCraftingStatus.set(0);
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

	@Override
	public void slotsChanged(Container inventory) {
		if (inventory == this.upgradedItemInventory && !this.upgradedItemInventory.getItem(0).isEmpty()) {
			this.shouldScreenCalculateCraftingStatus.set(1);
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	public SimpleContainer getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public int getHandCraftingLevel() {
		return this.handCraftingLevel;
	}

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

		int playerHotbarSize = ModCompatibilityHelper.getActiveHotbarSize(playerInventory.player);

		int playerInventorySize = ModCompatibilityHelper.getActiveInventorySize(playerInventory.player);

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
}
