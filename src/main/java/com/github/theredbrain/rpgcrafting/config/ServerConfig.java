package com.github.theredbrain.rpgcrafting.config;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.core.registries.BuiltInRegistries;

public class ServerConfig extends Config {

	public ServerConfig() {
		super(RPGCrafting.identifier("server"));
	}

	public ValidatedIdentifier storage_tab_display_item = ValidatedIdentifier.ofRegistry(RPGCrafting.identifier("storage_area_0_provider_block"), BuiltInRegistries.ITEM);
	public ValidatedIdentifier crafting_tab_1_display_item = ValidatedIdentifier.ofRegistry(RPGCrafting.identifier("crafting_tab_1_provider_block"), BuiltInRegistries.ITEM);
	public ValidatedIdentifier crafting_tab_2_display_item = ValidatedIdentifier.ofRegistry(RPGCrafting.identifier("crafting_tab_2_provider_block"), BuiltInRegistries.ITEM);
	public ValidatedIdentifier crafting_tab_3_display_item = ValidatedIdentifier.ofRegistry(RPGCrafting.identifier("crafting_tab_3_provider_block"), BuiltInRegistries.ITEM);
	public ValidatedIdentifier crafting_tab_4_display_item = ValidatedIdentifier.ofRegistry(RPGCrafting.identifier("crafting_tab_4_provider_block"), BuiltInRegistries.ITEM);
	public ValidatedInt crafting_bench_block_reach_radius = new ValidatedInt(10);
	public ValidatedBoolean show_locked_recipes_in_recipe_list = new ValidatedBoolean(true);
	public ValidatedBoolean show_locked_recipes_in_crafting_screens = new ValidatedBoolean(false);
	public ValidatedBoolean show_locked_recipes_in_hand_crafting_screen = new ValidatedBoolean(false);
	public ValidatedBoolean show_all_unlocked_special_recipes = new ValidatedBoolean(false);
	public ValidatedBoolean is_crafting_list_screen_hotkey_enabled = new ValidatedBoolean(true);
	public ValidatedBoolean is_hand_crafting_screen_hotkey_enabled = new ValidatedBoolean(true);
	public ValidatedBoolean hand_crafting_screen_requires_level_greater_zero = new ValidatedBoolean(false);
	public ValidatedBoolean enable_upgraded_item_slot_for_hand_crafting = new ValidatedBoolean(false);
	public ValidatedBoolean keep_stash_inventory_on_death = new ValidatedBoolean(false);
	public ValidatedBoolean clear_stash_inventory_on_death = new ValidatedBoolean(false);
	public ValidatedBoolean isolate_crafting_tabs_from_blocks = new ValidatedBoolean(false);
	public ValidatedEnum<CraftingLevelCalculation> crafting_bench_level_calculation = new ValidatedEnum<>(CraftingLevelCalculation.ADDITION);

	public NaturalPlayerAttributeValuesSection naturalPlayerAttributeValues = new NaturalPlayerAttributeValuesSection();

	public static class NaturalPlayerAttributeValuesSection extends ConfigSection {
		public float natural_hand_crafting_level = 0.0F;
		public float natural_crafting_tab_1_level = 0.0F;
		public float natural_crafting_tab_2_level = 0.0F;
		public float natural_crafting_tab_3_level = 0.0F;
		public float natural_crafting_tab_4_level = 0.0F;
	}

	public enum CraftingLevelCalculation {
		ADDITION,
		BLOCKS_REQUIRED,
		HIGHER_VALUE;

		CraftingLevelCalculation() {
		}
	}

}
