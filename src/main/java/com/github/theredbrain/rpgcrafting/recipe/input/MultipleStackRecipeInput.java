package com.github.theredbrain.rpgcrafting.recipe.input;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record MultipleStackRecipeInput(List<ItemStack> ingredients, int size) implements RecipeInput {
	@Override
	public ItemStack getItem(int slot) {

		if (slot >= this.ingredients.size() || slot >= this.size) {
			return ItemStack.EMPTY;
		}
		return this.ingredients.get(slot);
	}

	@Override
	public int size() {
		return this.size;
	}
}
