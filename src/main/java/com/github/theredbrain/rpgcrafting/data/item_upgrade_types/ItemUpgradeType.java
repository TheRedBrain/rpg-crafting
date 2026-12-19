package com.github.theredbrain.rpgcrafting.data.item_upgrade_types;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public interface ItemUpgradeType {
	Codec<ItemUpgradeType> CODEC = RPGCraftingRegistries.RPG_CRAFTING_ITEM_UPGRADE_TYPE_REGISTRY.byNameCodec().dispatch(ItemUpgradeType::codec, c -> c);

	MapCodec<? extends ItemUpgradeType> codec();

	ItemStack apply(final ServerLevel serverLevel, final ServerPlayer serverPlayer, final ItemStack upgradedItemStack);
}
