package com.github.theredbrain.rpgcrafting.data.item_upgrade_types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record ApplyComponentsType(
		DataComponentPatch components
) implements ItemUpgradeType {
	public static final MapCodec<ApplyComponentsType> MAP_CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
							DataComponentPatch.CODEC.fieldOf("components").forGetter(s -> s.components)
					)
					.apply(instance, ApplyComponentsType::new)
	);

	@Override
	public MapCodec<? extends ItemUpgradeType> codec() {
		return MAP_CODEC;
	}

	@Override
	public ItemStack apply(final ServerLevel serverLevel, final ServerPlayer serverPlayer, ItemStack upgradedItemStack) {
		upgradedItemStack.applyComponents(this.components);
		return upgradedItemStack;
	}
}
