package com.github.theredbrain.rpgcrafting.compatibility;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;

public class ModCompatibilityHelper {

	public static final boolean isInventorySizeAttributesLoaded = FabricLoader.getInstance().isModLoaded("inventorysizeattributes");

	public static int getActiveInventorySize(Player player) {
		return isInventorySizeAttributesLoaded ? InventorySizeAttributesCompat.getActiveInventorySize(player) : 27;
	}

	public static int getActiveHotbarSize(Player player) {
		return isInventorySizeAttributesLoaded ? InventorySizeAttributesCompat.getActiveHotbarSize(player) : 9;
	}

}
