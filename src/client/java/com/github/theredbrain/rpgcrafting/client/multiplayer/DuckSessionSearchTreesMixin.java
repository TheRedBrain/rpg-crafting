package com.github.theredbrain.rpgcrafting.client.multiplayer;

import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.level.Level;

import java.util.List;

public interface DuckSessionSearchTreesMixin {

	void rpgcrafting$updateVisibleRPGCraftingRecipes(final List<VisibleRPGCraftingRecipe> recipes, final Level level);

	SearchTree<VisibleRPGCraftingRecipe> rpgcrafting$getVisibleRPGCraftingRecipeSearchTree();
}
