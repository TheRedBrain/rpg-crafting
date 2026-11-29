package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingScreenHandler;
import com.github.theredbrain.rpgcrafting.screen.RecipeListScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ScreenHandlerTypesRegistry {
	public static final ExtendedScreenHandlerType<CraftingBenchBlockScreenHandler, CraftingBenchBlockScreenHandler.CraftingBenchBlockData> CRAFTING_BENCH_BLOCK_SCREEN_HANDLER = new ExtendedScreenHandlerType<>(CraftingBenchBlockScreenHandler::new, CraftingBenchBlockScreenHandler.CraftingBenchBlockData.PACKET_CODEC);
	public static final MenuType<RecipeListScreenHandler> CRAFTING_LIST_SCREEN_HANDLER = new MenuType<>(RecipeListScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA));
	public static final MenuType<HandCraftingScreenHandler> HAND_CRAFTING_SCREEN_HANDLER = new MenuType<>(HandCraftingScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA));

	public static void registerAll() {
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_bench"), CRAFTING_BENCH_BLOCK_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_list"), CRAFTING_LIST_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("hand_crafting"), HAND_CRAFTING_SCREEN_HANDLER);
	}
}
