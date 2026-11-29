package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.block.AnvilShapedCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.CauldronShapedCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.FullBlockCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.HorizontalFacingFullBlockCraftingTabProviderBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class BlockRegistry {

	// crafting blocks
	public static final Block STORAGE_AREA_0_PROVIDER_BLOCK = registerBlock("storage_area_0_provider_block", new FullBlockCraftingTabProviderBlock(-1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block STORAGE_AREA_1_PROVIDER_BLOCK = registerBlock("storage_area_1_provider_block", new FullBlockCraftingTabProviderBlock(-1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block STORAGE_AREA_2_PROVIDER_BLOCK = registerBlock("storage_area_2_provider_block", new FullBlockCraftingTabProviderBlock(-1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block STORAGE_AREA_3_PROVIDER_BLOCK = registerBlock("storage_area_3_provider_block", new FullBlockCraftingTabProviderBlock(-1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block STORAGE_AREA_4_PROVIDER_BLOCK = registerBlock("storage_area_4_provider_block", new FullBlockCraftingTabProviderBlock(-1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block CRAFTING_TAB_1_PROVIDER_BLOCK = registerBlock("crafting_tab_1_provider_block", new HorizontalFacingFullBlockCraftingTabProviderBlock(1, Block.Settings.of()
			.mapColor(MapColor.WOOD)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block CRAFTING_TAB_2_PROVIDER_BLOCK = registerBlock("crafting_tab_2_provider_block", new AnvilShapedCraftingTabProviderBlock(2, Block.Settings.of()
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(5.0F, 1200.0F)
			.sound(SoundType.ANVIL)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block CRAFTING_TAB_3_PROVIDER_BLOCK = registerBlock("crafting_tab_3_provider_block", new HorizontalFacingFullBlockCraftingTabProviderBlock(3, Block.Settings.of()
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
			.pushReaction(PushReaction.BLOCK)), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);
	public static final Block CRAFTING_TAB_4_PROVIDER_BLOCK = registerBlock("crafting_tab_4_provider_block", new CauldronShapedCraftingTabProviderBlock(4, Block.Settings.of()
			.mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops()
			.strength(2.0F)
			.pushReaction(PushReaction.BLOCK)
			.noOcclusion()), ItemGroupRegistry.RPG_CRAFTING_BLOCKS);

	private static Block registerBlock(String name, Block block, ResourceKey<CreativeModeTab> itemGroup) {
		Registry.register(BuiltInRegistries.ITEM, RPGCrafting.identifier(name), new BlockItem(block, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(itemGroup).register(content -> content.accept(block));
		return Registry.register(BuiltInRegistries.BLOCK, RPGCrafting.identifier(name), block);
	}

	public static void init() {
	}
}
