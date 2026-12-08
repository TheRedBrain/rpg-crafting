package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class RPGCraftingRecipeTypes {

	public static final RecipeSerializer<RPGCraftingRecipe> RPG_CRAFTING_RECIPE_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			RPGCrafting.identifier("rpg_crafting_recipe"),
			new RecipeSerializer<>(RPGCraftingRecipe.MAP_CODEC, RPGCraftingRecipe.STREAM_CODEC)
	);

	public static final RecipeType<RPGCraftingRecipe> RPG_CRAFTING_RECIPE_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			RPGCrafting.identifier("rpg_crafting_recipe"),
			new RecipeType<RPGCraftingRecipe>() {
			}
	);

	public static void init() {
		RecipeSynchronization.synchronizeRecipeSerializer(RPG_CRAFTING_RECIPE_SERIALIZER);
	}
}
