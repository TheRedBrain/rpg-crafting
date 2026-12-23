package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.block.AnvilShapedBlock;
import com.github.theredbrain.rpgcrafting.block.CampfireShapedLitBlock;
import com.github.theredbrain.rpgcrafting.block.CauldronShapedBlock;
import com.github.theredbrain.rpgcrafting.block.FacingFullClosableBlock;
import com.github.theredbrain.rpgcrafting.block.GrindstoneShapedBlock;
import com.github.theredbrain.rpgcrafting.block.HorizontalFacingFullBlock;
import com.github.theredbrain.rpgcrafting.block.HorizontalFacingLitFullBlock;
import com.github.theredbrain.rpgcrafting.block.StonecutterShapedBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;
import java.util.function.ToIntFunction;

public class RPGCraftingBlocks {

	public static final ToIntFunction<BlockState> STATE_TO_LUMINANCE_15 = state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0;
	public static final ToIntFunction<BlockState> STATE_TO_LUMINANCE_13 = state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0;
	public static final ToIntFunction<BlockState> STATE_TO_LUMINANCE_10 = state -> state.getValue(BlockStateProperties.LIT) ? 10 : 0;

	// crafting blocks
	public static ResourceKey<Block> FAKE_BARREL_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_barrel"));
	public static ResourceKey<Item> FAKE_BARREL_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_barrel"));
	public static final Block FAKE_BARREL = registerBlock(FAKE_BARREL_BLOCK_KEY, FAKE_BARREL_ITEM_KEY, new FacingFullClosableBlock(SoundEvents.BARREL_OPEN, SoundEvents.BARREL_CLOSE, BlockBehaviour.Properties.of()
			.setId(FAKE_BARREL_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_CAMPFIRE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_campfire"));
	public static ResourceKey<Item> FAKE_CAMPFIRE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_campfire"));
	public static final Block FAKE_CAMPFIRE = registerBlock(FAKE_CAMPFIRE_BLOCK_KEY, FAKE_CAMPFIRE_ITEM_KEY, new CampfireShapedLitBlock(true, 1, RPGCraftingTags.FAKE_CAMPFIRE_SMOKE_SOURCES, BlockBehaviour.Properties.of()
			.setId(FAKE_CAMPFIRE_BLOCK_KEY)
			.mapColor(MapColor.PODZOL)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.lightLevel(STATE_TO_LUMINANCE_15)
			.noOcclusion()), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_SOUL_CAMPFIRE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_soul_campfire"));
	public static ResourceKey<Item> FAKE_SOUL_CAMPFIRE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_soul_campfire"));
	public static final Block FAKE_SOUL_CAMPFIRE = registerBlock(FAKE_SOUL_CAMPFIRE_BLOCK_KEY, FAKE_SOUL_CAMPFIRE_ITEM_KEY, new CampfireShapedLitBlock(true, 1, RPGCraftingTags.FAKE_SOUL_CAMPFIRE_SMOKE_SOURCES, BlockBehaviour.Properties.of()
			.setId(FAKE_SOUL_CAMPFIRE_BLOCK_KEY)
			.mapColor(MapColor.PODZOL)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.lightLevel(STATE_TO_LUMINANCE_10)
			.noOcclusion()), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_CRAFTING_TABLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_crafting_table"));
	public static ResourceKey<Item> FAKE_CRAFTING_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_crafting_table"));
	public static final Block FAKE_CRAFTING_TABLE = registerBlock(FAKE_CRAFTING_TABLE_BLOCK_KEY, FAKE_CRAFTING_TABLE_ITEM_KEY, new HorizontalFacingFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_CRAFTING_TABLE_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_LOOM_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_loom"));
	public static ResourceKey<Item> FAKE_LOOM_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_loom"));
	public static final Block FAKE_LOOM = registerBlock(FAKE_LOOM_BLOCK_KEY, FAKE_LOOM_ITEM_KEY, new HorizontalFacingFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_LOOM_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_CARTOGRAPHY_TABLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_cartography_table"));
	public static ResourceKey<Item> FAKE_CARTOGRAPHY_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_cartography_table"));
	public static final Block FAKE_CARTOGRAPHY_TABLE = registerBlock(FAKE_CARTOGRAPHY_TABLE_BLOCK_KEY, FAKE_CARTOGRAPHY_TABLE_ITEM_KEY, new HorizontalFacingFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_CARTOGRAPHY_TABLE_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_FLETCHING_TABLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_fletching_table"));
	public static ResourceKey<Item> FAKE_FLETCHING_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_fletching_table"));
	public static final Block FAKE_FLETCHING_TABLE = registerBlock(FAKE_FLETCHING_TABLE_BLOCK_KEY, FAKE_FLETCHING_TABLE_ITEM_KEY, new HorizontalFacingFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_FLETCHING_TABLE_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_SMITHING_TABLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_smithing_table"));
	public static ResourceKey<Item> FAKE_SMITHING_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_smithing_table"));
	public static final Block FAKE_SMITHING_TABLE = registerBlock(FAKE_SMITHING_TABLE_BLOCK_KEY, FAKE_SMITHING_TABLE_ITEM_KEY, new HorizontalFacingFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_SMITHING_TABLE_BLOCK_KEY)
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.5F)
			.sound(SoundType.WOOD)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_ANVIL_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_anvil"));
	public static ResourceKey<Item> FAKE_ANVIL_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_anvil"));
	public static final Block FAKE_ANVIL = registerBlock(FAKE_ANVIL_BLOCK_KEY, FAKE_ANVIL_ITEM_KEY, new AnvilShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_ANVIL_BLOCK_KEY)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(5.0F, 1200.0F)
			.sound(SoundType.ANVIL)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_CHIPPED_ANVIL_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_chipped_anvil"));
	public static ResourceKey<Item> FAKE_CHIPPED_ANVIL_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_chipped_anvil"));
	public static final Block FAKE_CHIPPED_ANVIL = registerBlock(FAKE_CHIPPED_ANVIL_BLOCK_KEY, FAKE_CHIPPED_ANVIL_ITEM_KEY, new AnvilShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_CHIPPED_ANVIL_BLOCK_KEY)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(5.0F, 1200.0F)
			.sound(SoundType.ANVIL)
			.pushReaction(PushReaction.BLOCK)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_DAMAGED_ANVIL_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_damaged_anvil"));
	public static ResourceKey<Item> FAKE_DAMAGED_ANVIL_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_damaged_anvil"));
	public static final Block FAKE_DAMAGED_ANVIL = registerBlock(FAKE_DAMAGED_ANVIL_BLOCK_KEY, FAKE_DAMAGED_ANVIL_ITEM_KEY, new AnvilShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_DAMAGED_ANVIL_BLOCK_KEY)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(5.0F, 1200.0F)
			.sound(SoundType.ANVIL)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_GRINDSTONE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_grindstone"));
	public static ResourceKey<Item> FAKE_GRINDSTONE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_grindstone"));
	public static final Block FAKE_GRINDSTONE = registerBlock(FAKE_GRINDSTONE_BLOCK_KEY, FAKE_GRINDSTONE_ITEM_KEY, new GrindstoneShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_GRINDSTONE_BLOCK_KEY)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.strength(2.0F, 6.0F)
			.sound(SoundType.STONE)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_FURNACE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_furnace"));
	public static ResourceKey<Item> FAKE_FURNACE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_furnace"));
	public static final Block FAKE_FURNACE = registerBlock(FAKE_FURNACE_BLOCK_KEY, FAKE_FURNACE_ITEM_KEY, new HorizontalFacingLitFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_FURNACE_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
			.lightLevel(STATE_TO_LUMINANCE_13)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_BLAST_FURNACE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_blast_furnace"));
	public static ResourceKey<Item> FAKE_BLAST_FURNACE_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_blast_furnace"));
	public static final Block FAKE_BLAST_FURNACE = registerBlock(FAKE_BLAST_FURNACE_BLOCK_KEY, FAKE_BLAST_FURNACE_ITEM_KEY, new HorizontalFacingLitFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_BLAST_FURNACE_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
			.lightLevel(STATE_TO_LUMINANCE_13)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_SMOKER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_smoker"));
	public static ResourceKey<Item> FAKE_SMOKER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_smoker"));
	public static final Block FAKE_SMOKER = registerBlock(FAKE_SMOKER_BLOCK_KEY, FAKE_SMOKER_ITEM_KEY, new HorizontalFacingLitFullBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_SMOKER_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
			.lightLevel(STATE_TO_LUMINANCE_13)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_STONECUTTER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_stonecutter"));
	public static ResourceKey<Item> FAKE_STONECUTTER_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_stonecutter"));
	public static final Block FAKE_STONECUTTER = registerBlock(FAKE_STONECUTTER_BLOCK_KEY, FAKE_STONECUTTER_ITEM_KEY, new StonecutterShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_STONECUTTER_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)), List.of(RPGCraftingItemGroups.RPG_CRAFTING_BLOCKS));
	public static ResourceKey<Block> FAKE_CAULDRON_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RPGCrafting.identifier("fake_cauldron"));
	public static ResourceKey<Item> FAKE_CAULDRON_ITEM_KEY = ResourceKey.create(Registries.ITEM, RPGCrafting.identifier("fake_cauldron"));
	public static final Block FAKE_CAULDRON = registerBlock(FAKE_CAULDRON_BLOCK_KEY, FAKE_CAULDRON_ITEM_KEY, new CauldronShapedBlock(BlockBehaviour.Properties.of()
			.setId(FAKE_CAULDRON_BLOCK_KEY)
			.mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops()
			.strength(2.0F)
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
