package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.RecipeListScreenHandler;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class RPGCraftingMenuTypes {
	public static final ExtendedMenuType<CraftingBenchBlockScreenHandler, CraftingBenchBlockScreenHandler.CraftingBenchBlockData> CRAFTING_BENCH_BLOCK_SCREEN_HANDLER = new ExtendedMenuType<>(CraftingBenchBlockScreenHandler::new, CraftingBenchBlockScreenHandler.CraftingBenchBlockData.STREAM_CODEC);
	public static final ExtendedMenuType<RecipeListScreenHandler, RecipeListScreenHandler.RecipeListData> CRAFTING_LIST_SCREEN_HANDLER = new ExtendedMenuType<>(RecipeListScreenHandler::new, RecipeListScreenHandler.RecipeListData.STREAM_CODEC);
	public static final MenuType<HandCraftingScreenHandler> HAND_CRAFTING_SCREEN_HANDLER = new MenuType<>(HandCraftingScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA));

	public static void registerAll() {
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_bench"), CRAFTING_BENCH_BLOCK_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_list"), CRAFTING_LIST_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("hand_crafting"), HAND_CRAFTING_SCREEN_HANDLER);
	}
}
