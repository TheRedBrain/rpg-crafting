package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.block.AnvilShapedCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.CauldronShapedCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.FullBlockCraftingTabProviderBlock;
import com.github.theredbrain.rpgcrafting.block.HorizontalFacingFullBlockCraftingTabProviderBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;

public class RPGCraftingBlocks {

	// crafting blocks
	public static ResourceKey<Block> STORAGE_AREA_0_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("storage_area_0_provider_block"));
	public static ResourceKey<Item> STORAGE_AREA_0_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("storage_area_0_provider_block"));
	public static final Block STORAGE_AREA_0_PROVIDER_BLOCK = registerBlock(STORAGE_AREA_0_PROVIDER_BLOCK_KEY, STORAGE_AREA_0_PROVIDER_ITEM_KEY, new FullBlockCraftingTabProviderBlock(-1, BlockBehaviour.Properties.of()
			.setId(STORAGE_AREA_0_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> STORAGE_AREA_1_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("storage_area_1_provider_block"));
	public static ResourceKey<Item> STORAGE_AREA_1_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("storage_area_1_provider_block"));
	public static final Block STORAGE_AREA_1_PROVIDER_BLOCK = registerBlock(STORAGE_AREA_1_PROVIDER_BLOCK_KEY, STORAGE_AREA_1_PROVIDER_ITEM_KEY, new FullBlockCraftingTabProviderBlock(-1, BlockBehaviour.Properties.of()
			.setId(STORAGE_AREA_1_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> STORAGE_AREA_2_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("storage_area_2_provider_block"));
	public static ResourceKey<Item> STORAGE_AREA_2_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("storage_area_2_provider_block"));
	public static final Block STORAGE_AREA_2_PROVIDER_BLOCK = registerBlock(STORAGE_AREA_2_PROVIDER_BLOCK_KEY, STORAGE_AREA_2_PROVIDER_ITEM_KEY, new FullBlockCraftingTabProviderBlock(-1, BlockBehaviour.Properties.of()
			.setId(STORAGE_AREA_2_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> STORAGE_AREA_3_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("storage_area_3_provider_block"));
	public static ResourceKey<Item> STORAGE_AREA_3_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("storage_area_3_provider_block"));
	public static final Block STORAGE_AREA_3_PROVIDER_BLOCK = registerBlock(STORAGE_AREA_3_PROVIDER_BLOCK_KEY, STORAGE_AREA_3_PROVIDER_ITEM_KEY, new FullBlockCraftingTabProviderBlock(-1, BlockBehaviour.Properties.of()
			.setId(STORAGE_AREA_3_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> STORAGE_AREA_4_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("storage_area_4_provider_block"));
	public static ResourceKey<Item> STORAGE_AREA_4_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("storage_area_4_provider_block"));
	public static final Block STORAGE_AREA_4_PROVIDER_BLOCK = registerBlock(STORAGE_AREA_4_PROVIDER_BLOCK_KEY, STORAGE_AREA_4_PROVIDER_ITEM_KEY, new FullBlockCraftingTabProviderBlock(-1, BlockBehaviour.Properties.of()
			.setId(STORAGE_AREA_4_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> CRAFTING_TAB_1_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("crafting_tab_1_provider_block"));
	public static ResourceKey<Item> CRAFTING_TAB_1_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("crafting_tab_1_provider_block"));
	public static final Block CRAFTING_TAB_1_PROVIDER_BLOCK = registerBlock(CRAFTING_TAB_1_PROVIDER_BLOCK_KEY, CRAFTING_TAB_1_PROVIDER_ITEM_KEY, new HorizontalFacingFullBlockCraftingTabProviderBlock(1, BlockBehaviour.Properties.of()
			.setId(CRAFTING_TAB_1_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.strength(2.5F)
			.sound(SoundType.WOOD)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> CRAFTING_TAB_2_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("crafting_tab_2_provider_block"));
	public static ResourceKey<Item> CRAFTING_TAB_2_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("crafting_tab_2_provider_block"));
	public static final Block CRAFTING_TAB_2_PROVIDER_BLOCK = registerBlock(CRAFTING_TAB_2_PROVIDER_BLOCK_KEY, CRAFTING_TAB_2_PROVIDER_ITEM_KEY, new AnvilShapedCraftingTabProviderBlock(2, BlockBehaviour.Properties.of()
			.setId(CRAFTING_TAB_2_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(5.0F, 1200.0F)
			.sound(SoundType.ANVIL)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> CRAFTING_TAB_3_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("crafting_tab_3_provider_block"));
	public static ResourceKey<Item> CRAFTING_TAB_3_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("crafting_tab_3_provider_block"));
	public static final Block CRAFTING_TAB_3_PROVIDER_BLOCK = registerBlock(CRAFTING_TAB_3_PROVIDER_BLOCK_KEY, CRAFTING_TAB_3_PROVIDER_ITEM_KEY, new HorizontalFacingFullBlockCraftingTabProviderBlock(3, BlockBehaviour.Properties.of()
			.setId(CRAFTING_TAB_3_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> CRAFTING_TAB_4_PROVIDER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("crafting_tab_4_provider_block"));
	public static ResourceKey<Item> CRAFTING_TAB_4_PROVIDER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("crafting_tab_4_provider_block"));
	public static final Block CRAFTING_TAB_4_PROVIDER_BLOCK = registerBlock(CRAFTING_TAB_4_PROVIDER_BLOCK_KEY, CRAFTING_TAB_4_PROVIDER_ITEM_KEY, new CauldronShapedCraftingTabProviderBlock(4, BlockBehaviour.Properties.of()
			.setId(CRAFTING_TAB_4_PROVIDER_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops()
			.strength(2.0F)
			.pushReaction(PushReaction.BLOCK)
			.noOcclusion()), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));

	private static Block registerBlock(ResourceKey<Block> block_key, ResourceKey<Item> item_key, Block block, List<ResourceKey<CreativeModeTab>> creativeModeTabList, Block... alternatives) {
		Item blockItem = Registry.register(BuiltInRegistries.ITEM, item_key, new BlockItem(block, new Item.Properties().setId(item_key)));
		for (ResourceKey<CreativeModeTab> creativeModeTab : creativeModeTabList) {
			CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(content -> content.accept(block));
		}
		for (Block alternative : alternatives) {
			Item.BY_BLOCK.put(alternative, blockItem);
		}
		return Registry.register(BuiltInRegistries.BLOCK, block_key, block);
	}

	public static void init() {
	}
}
