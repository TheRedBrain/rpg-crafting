package com.github.theredbrain.rpgcrafting.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class StashInventory extends SimpleContainer {
	public final Player player;

	public StashInventory(int size, Player player) {
		super(size);
		this.player = player;
	}

	@Override
	public void readNbtList(ListTag list, HolderLookup.Provider registries) {
		for (int i = 0; i < this.getContainerSize(); ++i) {
			this.setItem(i, ItemStack.EMPTY);
		}

		for (int i = 0; i < list.size(); ++i) {
			CompoundTag nbtCompound = list.getCompound(i);
			int j = nbtCompound.getByte("Slot") & 255;
			if (j >= 0 && j < this.getContainerSize()) {
				this.setItem(j, (ItemStack) ItemStack.fromNbt(registries, nbtCompound).orElse(ItemStack.EMPTY));
			}
		}
	}

	@Override
	public ListTag toNbtList(HolderLookup.Provider registries) {
		ListTag nbtList = new ListTag();

		for (int i = 0; i < this.getContainerSize(); ++i) {
			ItemStack itemStack = this.getItem(i);
			if (!itemStack.isEmpty()) {
				CompoundTag nbtCompound = new CompoundTag();
				nbtCompound.putByte("Slot", (byte) i);
				nbtList.add(itemStack.encode(registries, nbtCompound));
			}
		}

		return nbtList;
	}

	public void dropAll() {
		for (int i = 0; i < this.getContainerSize(); ++i) {
			ItemStack itemStack = this.getItem(i);
			if (itemStack.isEmpty()) continue;
			this.player.drop(itemStack, true, false);
			this.setItem(i, ItemStack.EMPTY);
		}
	}
}
