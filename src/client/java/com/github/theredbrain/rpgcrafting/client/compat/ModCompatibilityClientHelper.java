package com.github.theredbrain.rpgcrafting.client.compat;

import com.github.theredbrain.rpgcrafting.compatibility.ModCompatibilityHelper;

public class ModCompatibilityClientHelper {

	public static boolean showInactiveInventorySlots() {
		return !ModCompatibilityHelper.isInventorySizeAttributesLoaded || InventorySizeAttributesClientCompat.showInactiveInventorySlots();
	}

}
