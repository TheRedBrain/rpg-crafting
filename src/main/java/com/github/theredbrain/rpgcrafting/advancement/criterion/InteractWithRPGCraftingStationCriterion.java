package com.github.theredbrain.rpgcrafting.advancement.criterion;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingAdvancementCriteria;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class InteractWithRPGCraftingStationCriterion extends SimpleCriterionTrigger<InteractWithRPGCraftingStationCriterion.Conditions> {

	@Override
	public Codec<Conditions> codec() {
		return Conditions.CODEC;
	}

	public void trigger(ServerPlayer player, Identifier tab, int level) {
		this.trigger(player, conditions -> conditions.matches(tab, level));
	}

	// needed for data gen
	public static Criterion<Conditions> create(Identifier tab, int level) {
		return RPGCraftingAdvancementCriteria.INTERACTED_WITH_RPG_CRAFTING_STATION.createCriterion(new Conditions(Optional.empty(), Optional.of(tab), Optional.of(level)));
	}

	public record Conditions(Optional<ContextAwarePredicate> player, Optional<Identifier> tab,
							 Optional<Integer> level)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<Conditions> CODEC = RecordCodecBuilder.<Conditions>create(
				instance -> instance.group(
								EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
								Identifier.CODEC.optionalFieldOf("tab").forGetter(Conditions::tab),
								Codec.INT.optionalFieldOf("level").forGetter(Conditions::level)
						)
						.apply(instance, Conditions::new)
		);

		public boolean matches(Identifier tab, int level) {
			return this.tab.isPresent() && this.level.isPresent() && this.tab.get().equals(tab) && this.level.get() <= level;
		}
	}
}
