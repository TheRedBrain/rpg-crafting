package com.github.theredbrain.rpgcrafting.data.item_upgrade_types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public record ChangeBaseItemType(
		Holder<Item> newBaseItem
) implements ItemUpgradeType {
	public static final MapCodec<ChangeBaseItemType> MAP_CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
							Item.CODEC.fieldOf("new_base_item").forGetter(x -> x.newBaseItem)
					)
					.apply(instance, ChangeBaseItemType::new)
	);

	@Override
	public MapCodec<? extends ItemUpgradeType> codec() {
		return MAP_CODEC;
	}

	@Override
	public ItemStack apply(final ServerLevel serverLevel, final ServerPlayer serverPlayer, ItemStack upgradedItemStack) {
		return upgradedItemStack.transmuteCopy(this.newBaseItem.value());
	}
}
