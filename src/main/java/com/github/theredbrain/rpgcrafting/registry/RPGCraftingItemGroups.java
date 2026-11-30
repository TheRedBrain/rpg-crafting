package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RPGCraftingItemGroups {
	public static final ResourceKey<CreativeModeTab> RPG_CRAFTING_BLOCKS = ResourceKey.create(Registries.CREATIVE_MODE_TAB, RPGCrafting.identifier("rpg_crafting_block"));

	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RPG_CRAFTING_BLOCKS, FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(Items.CRAFTING_TABLE))
				.title(Component.translatable("itemGroup.rpgcrafting.rpg_crafting_blocks"))
				.build());
	}
}
