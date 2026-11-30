package com.github.theredbrain.rpgcrafting.entity;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingDataAttachments;
import net.minecraft.world.entity.player.Player;

public class DataAttachmentHelper {

	public static boolean getUseStashForCraftingDataAttachment(Player player) {
		return player.getAttachedOrElse(RPGCraftingDataAttachments.USE_STASH_FOR_CRAFTING, true);
	}

	public static void setUseStashForCraftingDataAttachment(Player player, boolean useStashForCrafting) {
		player.setAttached(RPGCraftingDataAttachments.USE_STASH_FOR_CRAFTING, useStashForCrafting);
	}

}
