package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.screen.HandCraftingMenu;
import com.github.theredbrain.rpgcrafting.screen.RPGCraftingMenu;
import com.github.theredbrain.rpgcrafting.screen.RecipeListMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class RPGCraftingMenuTypes {
	public static final ExtendedMenuType<RPGCraftingMenu, RPGCraftingMenu.CraftingBenchBlockData> CRAFTING_BENCH_BLOCK_SCREEN_HANDLER = new ExtendedMenuType<>(RPGCraftingMenu::new, RPGCraftingMenu.CraftingBenchBlockData.STREAM_CODEC);
	public static final ExtendedMenuType<RecipeListMenu, RecipeListMenu.RecipeListData> CRAFTING_LIST_SCREEN_HANDLER = new ExtendedMenuType<>(RecipeListMenu::new, RecipeListMenu.RecipeListData.STREAM_CODEC);
	public static final ExtendedMenuType<HandCraftingMenu, HandCraftingMenu.HandCraftingMenuData> HAND_CRAFTING_SCREEN_HANDLER = new ExtendedMenuType<>(HandCraftingMenu::new, HandCraftingMenu.HandCraftingMenuData.STREAM_CODEC);

	public static void registerAll() {
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_bench"), CRAFTING_BENCH_BLOCK_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("crafting_list"), CRAFTING_LIST_SCREEN_HANDLER);
		Registry.register(BuiltInRegistries.MENU, RPGCrafting.identifier("hand_crafting"), HAND_CRAFTING_SCREEN_HANDLER);
	}
}
