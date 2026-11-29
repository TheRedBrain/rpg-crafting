package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class RecipeRegistry {
	public static void init() {

		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, RPGCraftingRecipe.Serializer.ID,
				RPGCraftingRecipe.Serializer.INSTANCE);
		Registry.register(BuiltInRegistries.RECIPE_TYPE, RPGCrafting.identifier(RPGCraftingRecipe.Type.ID), RPGCraftingRecipe.Type.INSTANCE);

		RecipeSynchronization.synchronizeRecipeSerializer(RPGCraftingRecipe.Serializer.INSTANCE);
	}
}
