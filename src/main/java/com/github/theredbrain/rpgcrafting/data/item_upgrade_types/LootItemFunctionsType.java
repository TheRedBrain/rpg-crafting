package com.github.theredbrain.rpgcrafting.data.item_upgrade_types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;
import java.util.Optional;

public record LootItemFunctionsType(
		List<LootItemFunction> lootItemFunctions,
		Optional<Identifier> randomSequence
) implements ItemUpgradeType {
	public static final MapCodec<LootItemFunctionsType> MAP_CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
							LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(x -> x.lootItemFunctions),
							Identifier.CODEC.optionalFieldOf("random_sequence").forGetter(x -> x.randomSequence)
					)
					.apply(instance, LootItemFunctionsType::new)
	);

	@Override
	public MapCodec<? extends ItemUpgradeType> codec() {
		return MAP_CODEC;
	}

	@Override
	public ItemStack apply(final ServerLevel serverLevel, final ServerPlayer serverPlayer, ItemStack upgradedItemStack) {
		LootContext context = new LootContext.Builder(
				new LootParams.Builder(serverLevel)
						.withParameter(LootContextParams.THIS_ENTITY, serverPlayer)
						.withParameter(LootContextParams.ORIGIN, serverPlayer.position())
						.create(LootContextParamSets.ADVANCEMENT_REWARD)
		).create(this.randomSequence);
		for (LootItemFunction lootItemFunction : this.lootItemFunctions) {
			upgradedItemStack = lootItemFunction.apply(
					upgradedItemStack,
					context
			);
		}
		return upgradedItemStack;
	}
}
