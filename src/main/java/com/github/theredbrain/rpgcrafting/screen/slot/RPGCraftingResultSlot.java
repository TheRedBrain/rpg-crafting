package com.github.theredbrain.rpgcrafting.screen.slot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RPGCraftingResultSlot extends Slot {
	public RPGCraftingResultSlot(Container inventory, int i, int j, int k) {
		super(inventory, i, j, k);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return false;
	}

	@Override
	public boolean mayPickup(Player playerEntity) {
		return false;
	}

	@Override
	public boolean isHighlightable() {
		return false;
	}

	@Override
	public boolean isFake() {
		return true;
	}
}