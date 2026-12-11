package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

public class RPGCraftingDataAttachments {
	private static final AttachmentType<Boolean> REVERSE_RECIPE_LIST_SORTING;
	private static final AttachmentType<Boolean> SHOW_UNAFFORDABLE_RECIPES;
	private static final AttachmentType<Boolean> USE_STASH_FOR_CRAFTING;

	public static boolean getReverseRecipeListSortingDataAttachment(Player player) {
		return player.getAttachedOrElse(REVERSE_RECIPE_LIST_SORTING, false);
	}

	public static void setReverseRecipeListSortingDataAttachment(Player player, boolean reverseRecipeListSorting) {
		player.setAttached(REVERSE_RECIPE_LIST_SORTING, reverseRecipeListSorting);
	}

	public static boolean getShowUnaffordableRecipesDataAttachment(Player player) {
		return player.getAttachedOrElse(SHOW_UNAFFORDABLE_RECIPES, true);
	}

	public static void setShowUnaffordableRecipesDataAttachment(Player player, boolean showUnaffordableRecipes) {
		player.setAttached(SHOW_UNAFFORDABLE_RECIPES, showUnaffordableRecipes);
	}

	public static boolean getUseStashForCraftingDataAttachment(Player player) {
		return player.getAttachedOrElse(USE_STASH_FOR_CRAFTING, true);
	}

	public static void setUseStashForCraftingDataAttachment(Player player, boolean useStashForCrafting) {
		player.setAttached(USE_STASH_FOR_CRAFTING, useStashForCrafting);
	}

	public static void bootstrap() {
	}

	static {
		REVERSE_RECIPE_LIST_SORTING = AttachmentRegistry.create(RPGCrafting.identifier("reverse_recipe_list_sorting"), builder -> builder
				.persistent(Codec.BOOL)
				.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly())
		);
		SHOW_UNAFFORDABLE_RECIPES = AttachmentRegistry.create(RPGCrafting.identifier("show_unaffordable_recipes"), builder -> builder
				.persistent(Codec.BOOL)
				.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly())
		);
		USE_STASH_FOR_CRAFTING = AttachmentRegistry.create(RPGCrafting.identifier("use_stash_for_crafting"), builder -> builder
				.persistent(Codec.BOOL)
				.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly())
		);
	}
}
