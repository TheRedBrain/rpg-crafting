package com.github.theredbrain.rpgcrafting.data.item_upgrade_types;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record NoChangesType() implements ItemUpgradeType {
	public static final MapCodec<NoChangesType> MAP_CODEC = MapCodec.unit(new NoChangesType());

	@Override
	public MapCodec<? extends ItemUpgradeType> codec() {
		return null;
	}

	@Override
	public ItemStack apply(final ServerLevel serverLevel, final ServerPlayer serverPlayer, final ItemStack upgradedItemStack) {
		return upgradedItemStack;
	}
}
