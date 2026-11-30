package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.component.type.OpensRPGCraftingScreenComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public class RPGCraftingDataComponents {
	public static final DataComponentType<OpensRPGCraftingScreenComponent> OPENS_RPG_CRAFTING_SCREEN_COMPONENT = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			RPGCrafting.identifier("opens_rpg_crafting_screen"),
			DataComponentType.<OpensRPGCraftingScreenComponent>builder().persistent(OpensRPGCraftingScreenComponent.CODEC).networkSynchronized(OpensRPGCraftingScreenComponent.PACKET_CODEC).cacheEncoding().build()
	);

	public static void init() {
	}
}
