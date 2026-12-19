package com.github.theredbrain.rpgcrafting.screen;

import com.github.theredbrain.rpgcrafting.compatibility.ModCompatibilityHelper;
import com.github.theredbrain.rpgcrafting.data.ActiveCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.RPGCraftingCategory;
import com.github.theredbrain.rpgcrafting.data.RPGStashTab;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingMenuTypes;
import com.github.theredbrain.slotcustomizationapi.api.SlotCustomization;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RPGCraftingMenu extends AbstractContainerMenu {

	private final Map<Identifier, ActiveCraftingCategoryData> activeTabsData = new HashMap<>();
	private final Map<Identifier, ActiveStashTabData> activeStashTabsData = new HashMap<>();
	private final List<MutablePair<Identifier, ActiveStashTabData>> visibleStashTabList = new ArrayList<>();
	private final boolean isolated;
//	private final DataSlot categoryTabIndex = DataSlot.standalone();
	private final DataSlot stashTabIndex = DataSlot.standalone();
	private final DataSlot shouldScreenCalculateCraftingStatus = DataSlot.standalone();
	private final Identifier initialTab;
	private final Inventory playerInventory;
	private final SimpleContainer upgradedItemInventory;

	public RPGCraftingMenu(int syncId, Inventory playerInventory, CraftingBenchBlockData data) {
		this(syncId, playerInventory, data.initialTab, data.activeTabsData, data.activeStashTabsData, data.isolated);
	}

	public RPGCraftingMenu(int syncId, Inventory playerInventory, Identifier initialTab, Map<Identifier, ActiveCraftingCategoryData> activeTabsData, Map<Identifier, ActiveStashTabData> activeStashTabsData, boolean isolated) {
		super(RPGCraftingMenuTypes.CRAFTING_BENCH_BLOCK_SCREEN_HANDLER, syncId);
		this.playerInventory = playerInventory;
		this.initialTab = initialTab;
		this.activeTabsData.putAll(activeTabsData);
		this.activeStashTabsData.putAll(activeStashTabsData);
		this.visibleStashTabList.addAll(getOrderedStashTabList());
		this.isolated = isolated;
		this.upgradedItemInventory = new SimpleContainer(1) {
			@Override
			public void setChanged() {
				RPGCraftingMenu.this.slotsChanged(this);
			}
		};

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

		for (i = 0; i < this.visibleStashTabList.size(); i++) {
			MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
			RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
			if (rpgStashTab != null) {
				Container stashContainer = rpgStashTab.getContainer(this.playerInventory.player);
				for (int j = 0; j < pair.right.containerSize; j++) {
					int m = (j / 9);
					this.addSlot(new Slot(stashContainer, j, 62 + (j - (m * 9)) * 18, 38 + (m * 18)));
				}
			}
		}

		// Inventory Size Attributes compatibility
		int activeHotbarSize = ModCompatibilityHelper.getActiveHotbarSize(playerInventory.player);
		int activeInventorySize = ModCompatibilityHelper.getActiveInventorySize(playerInventory.player);
		for (i = 0; i < 9; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= activeHotbarSize);
		}
		for (i = 9; i < 36; i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(i >= 9 + activeInventorySize);
		}

//		this.addDataSlot(this.categoryTabIndex);
		this.addDataSlot(this.stashTabIndex);
		this.addDataSlot(this.shouldScreenCalculateCraftingStatus);
		this.updateSlots(
				this.playerInventory.player,
				initialTab.equals(RPGCraftingCategory.STASH_TAB_IDENTIFIER) ? 0 : -1,
				initialTab.equals(RPGCraftingCategory.STASH_TAB_IDENTIFIER) ? Optional.empty() : this.activeTabsData.get(initialTab).activeCraftingCategory.standardUpgradeItemSlot(),
				true
		);
	}

//	private int getCurrentTabFromIdentifier(Identifier identifier) {
//		for (int i = 0; i < this.activeCraftingTabList.size(); i++) {
//			if (this.activeCraftingTabList.get(i).left.equals(identifier)) {
//				return i;
//			}
//		}
//		return -1;
//	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		ItemStack itemStack = ItemStack.EMPTY;
//		Slot slot2 = this.slots.get(slot);
//		if (slot2 != null && slot2.hasItem()) {
//			ItemStack itemStack2 = slot2.getItem();
//			itemStack = itemStack2.copy();
//			if (slot < 36) {
//				boolean bl = true;
//				if (this.isStorageArea0ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 36, 42, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea1ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 42, 50, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea2ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 50, 62, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea3ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 62, 76, false)) {
//						bl = false;
//					}
//				}
//				if (this.isStorageArea4ProviderInReach) {
//					if (this.moveItemStackTo(itemStack2, 76, 97, false)) {
//						bl = false;
//					}
//				}
//				if (bl) {
//					return ItemStack.EMPTY;
//				}
//			} else if (!this.moveItemStackTo(itemStack2, 0, 36, false)) {
//				return ItemStack.EMPTY;
//			}
//
//			if (itemStack2.isEmpty()) {
//				slot2.setByPlayer(ItemStack.EMPTY);
//			} else {
//				slot2.setChanged();
//			}
//		}

		return itemStack;
	}

	@Override
	public void slotsChanged(final Container container) {
		super.slotsChanged(container);
		if (container == this.upgradedItemInventory) {
			this.shouldScreenCalculateCraftingStatus.set(1);
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.getUpgradedItemInventory());
		}
	}

	public void updateSlots(final Player player, final int stashTabIndex, final Optional<RPGCraftingCategory.UpgradedItemSlot> upgradedItemSlot, boolean initialize) {
		boolean isClientSide = player.level().isClientSide();

		int slotIndex = 36;
		for (int i = slotIndex; i < this.slots.size(); i++) {
			((SlotCustomization) this.slots.get(i)).slotcustomizationapi$setDisabledOverride(true);
		}

		if ((stashTabIndex >= 0 && stashTabIndex < this.visibleStashTabList.size() || upgradedItemSlot.isEmpty()) && !isClientSide) {
			this.clearContainer(player, this.getUpgradedItemInventory());
		}

		slotIndex = 37;
		if (stashTabIndex >= 0 && stashTabIndex < this.visibleStashTabList.size()) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {

				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					if (stashTabIndex == i) {
						for (int j = 0; j < Math.min(pair.right.visibleSlots, pair.right.containerSize); j++) {
							if (slotIndex + j < this.slots.size()) {

								((SlotCustomization) this.slots.get(slotIndex + j)).slotcustomizationapi$setDisabledOverride(false);
							}
						}
						break;
					} else {
						slotIndex += pair.right.containerSize;
					}
				}
			}
			if (!isClientSide) {
				this.stashTabIndex.set(stashTabIndex);
			}
		} else {
			if (!isClientSide) {
				this.stashTabIndex.set(-1);
			}

			((SlotCustomization) this.slots.get(36)).slotcustomizationapi$setDisabledOverride(upgradedItemSlot.isEmpty());
			List<Component> tooltipText = new ArrayList<>();
			if (upgradedItemSlot.isPresent()) {
				for (String tooltipLine : upgradedItemSlot.get().tooltipLines()) {
					tooltipText.add(Component.translatable(tooltipLine));
				}
			}
			((SlotCustomization) this.slots.get(36)).slotcustomizationapi$setSlotTooltipText(tooltipText);
		}
		if (!isClientSide) {
			this.shouldScreenCalculateCraftingStatus.set(initialize ? 0 : 1);
		}
	}

	//region getter/setter
	public SimpleContainer getUpgradedItemInventory() {
		return this.upgradedItemInventory;
	}

	public Inventory getPlayerInventory() {
		return this.playerInventory;
	}

	public boolean isolated() {
		return this.isolated;
	}

	public Identifier getInitialTab() {
		return this.initialTab;
	}
	//endregion getter/setter

	public List<MutablePair<Identifier, ActiveCraftingCategoryData>> getActiveCraftingTabList() {
		List<MutablePair<Identifier, ActiveCraftingCategoryData>> activeCraftingTabList = new ArrayList<>();
		List<Identifier> sortedKeyList = this.activeTabsData.keySet().stream().sorted(Comparator.naturalOrder()).toList();
		for (Identifier identifier : sortedKeyList) {
			if (this.activeTabsData.containsKey(identifier)) {
				activeCraftingTabList.add(new MutablePair<>(identifier, this.activeTabsData.get(identifier)));
			}
		}
		return activeCraftingTabList;
	}

	public List<MutablePair<Identifier, ActiveStashTabData>> getOrderedStashTabList() {
		List<MutablePair<Identifier, ActiveStashTabData>> visibleStashTabList = new ArrayList<>();
		List<Identifier> sortedKeyList = this.activeStashTabsData.keySet().stream().sorted(Comparator.naturalOrder()).toList();
		for (Identifier identifier : sortedKeyList) {
			if (this.activeStashTabsData.containsKey(identifier)) {
				visibleStashTabList.add(new MutablePair<>(identifier, this.activeStashTabsData.get(identifier)));
			}
		}
		return visibleStashTabList;
	}

	public List<MutablePair<Identifier, ActiveStashTabData>> getVisibleStashTabList() {
		return this.visibleStashTabList;
	}

	public int getStashTabIndex() {
		return this.stashTabIndex.get();
	}

	public int shouldScreenCalculateCraftingStatus() {
		return this.shouldScreenCalculateCraftingStatus.get();
	}

	public void setShouldScreenCalculateCraftingStatus(int shouldScreenCalculateCraftingStatus) {
		this.shouldScreenCalculateCraftingStatus.set(shouldScreenCalculateCraftingStatus);
	}

	public MultipleStackRecipeInput getCraftingInputInventory() {

		int playerHotbarSize = ModCompatibilityHelper.getActiveHotbarSize(this.playerInventory.player);

		int playerInventorySize = ModCompatibilityHelper.getActiveInventorySize(this.playerInventory.player);

		boolean useStashForCrafting = RPGCraftingDataAttachments.getUseStashForCraftingDataAttachment(this.playerInventory.player);

		int stashSize = 0;

		if (useStashForCrafting) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {
				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					stashSize += pair.right.containerSize;
				}
			}
		}

		SimpleContainer craftingInputInventory = new SimpleContainer(
				1
						+ playerHotbarSize
						+ playerInventorySize
						+ stashSize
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
		k = k + playerInventorySize;

		if (useStashForCrafting) {
			for (int i = 0; i < this.visibleStashTabList.size(); i++) {
				MutablePair<Identifier, ActiveStashTabData> pair = this.visibleStashTabList.get(i);
				RPGStashTab rpgStashTab = RPGStashTab.getRPGStashTab(pair.left);
				if (rpgStashTab != null) {
					Container stashContainer = rpgStashTab.getContainer(this.playerInventory.player);
					for (j = 0; j < pair.right.containerSize; j++) {
						craftingInputInventory.setItem(k + j, stashContainer.getItem(j).copy());
					}
					k = k + pair.right.containerSize;
				}
			}
		}

		return new MultipleStackRecipeInput(craftingInputInventory.getItems(), craftingInputInventory.getContainerSize());
	}

	public record ActiveCraftingCategoryData(

			ActiveCraftingCategory activeCraftingCategory,
			List<VisibleRPGCraftingRecipe> standardVisibleRPGCraftingRecipeList,
			List<VisibleRPGCraftingRecipe> specialVisibleRPGCraftingRecipeList
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, ActiveCraftingCategoryData> STREAM_CODEC = StreamCodec.ofMember(ActiveCraftingCategoryData::write, ActiveCraftingCategoryData::new);

		public ActiveCraftingCategoryData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ActiveCraftingCategory.STREAM_CODEC.decode(registryByteBuf),
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf),
					VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			ActiveCraftingCategory.STREAM_CODEC.encode(registryByteBuf, this.activeCraftingCategory);
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.standardVisibleRPGCraftingRecipeList);
			VisibleRPGCraftingRecipe.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.specialVisibleRPGCraftingRecipeList);
		}

	}

	public record ActiveStashTabData(
			RPGStashTab.Display display,
			int containerSize,
			int visibleSlots
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, ActiveStashTabData> STREAM_CODEC = StreamCodec.ofMember(ActiveStashTabData::write, ActiveStashTabData::new);

		public ActiveStashTabData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					RPGStashTab.Display.STREAM_CODEC.decode(registryByteBuf),
					ByteBufCodecs.INT.decode(registryByteBuf),
					ByteBufCodecs.INT.decode(registryByteBuf)
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			RPGStashTab.Display.STREAM_CODEC.encode(registryByteBuf, this.display);
			ByteBufCodecs.INT.encode(registryByteBuf, this.containerSize);
			ByteBufCodecs.INT.encode(registryByteBuf, this.visibleSlots);
		}

	}

	public record CraftingBenchBlockData(
			Identifier initialTab,
			Object2ObjectOpenHashMap<Identifier, ActiveCraftingCategoryData> activeTabsData,
			Object2ObjectOpenHashMap<Identifier, ActiveStashTabData> activeStashTabsData,
			boolean isolated
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, CraftingBenchBlockData> STREAM_CODEC = StreamCodec.ofMember(CraftingBenchBlockData::write, CraftingBenchBlockData::new);

		public CraftingBenchBlockData(RegistryFriendlyByteBuf registryByteBuf) {
			this(
					Identifier.STREAM_CODEC.decode(registryByteBuf),
					ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveCraftingCategoryData.STREAM_CODEC).decode(registryByteBuf),
					ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveStashTabData.STREAM_CODEC).decode(registryByteBuf),
					registryByteBuf.readBoolean()
			);
		}

		private void write(RegistryFriendlyByteBuf registryByteBuf) {
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.initialTab);
			ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveCraftingCategoryData.STREAM_CODEC).encode(registryByteBuf, this.activeTabsData);
			ByteBufCodecs.map(Object2ObjectOpenHashMap::new, Identifier.STREAM_CODEC, ActiveStashTabData.STREAM_CODEC).encode(registryByteBuf, this.activeStashTabsData);
			registryByteBuf.writeBoolean(this.isolated);
		}

	}
}
