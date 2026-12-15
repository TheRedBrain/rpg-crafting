package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record RPGCraftingBenchTab(
		Display display,
		Optional<SpecialCrafting> specialCrafting,
		Optional<Identifier> tabLevelAttribute,
		HolderSet<Block> tabProviderBlocks,
		HolderSet<Block> levelProviderBlocks,
		Optional<UpgradedItemSlot> standardUpgradeItemSlot
) {
	public static final Codec<RPGCraftingBenchTab> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			SpecialCrafting.CODEC.optionalFieldOf("special_crafting").forGetter(x -> x.specialCrafting),
			Identifier.CODEC.optionalFieldOf("tab_level_attribute").forGetter(x -> x.tabLevelAttribute),
			RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("tab_provider_blocks").forGetter(x -> x.tabProviderBlocks),
			RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("level_provider_blocks").forGetter(x -> x.levelProviderBlocks),
			UpgradedItemSlot.CODEC.optionalFieldOf("standard_upgraded_item_slot").forGetter(x -> x.standardUpgradeItemSlot)
	).apply(instance, RPGCraftingBenchTab::new));

	public record Display(
			ItemStackTemplate displayStack,
			CommonDataStructures.Label title,
			CommonDataStructures.Label tabButtonTooltipLabel,
			CommonDataStructures.Label standardCraftingButtonLabel,
			Identifier backgroundTextureIdentifier,
			Identifier recipeListBackgroundSprite
	) {
		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("display_stack").forGetter(x -> x.displayStack),
				CommonDataStructures.Label.CODEC.fieldOf("title").forGetter(x -> x.title),
				CommonDataStructures.Label.CODEC.fieldOf("tab_button_tooltip_label").forGetter(x -> x.tabButtonTooltipLabel),
				CommonDataStructures.Label.CODEC.fieldOf("standard_crafting_button_label").forGetter(x -> x.standardCraftingButtonLabel),
				Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier),
				Identifier.CODEC.fieldOf("recipe_list_background_sprite").forGetter(x -> x.recipeListBackgroundSprite)
		).apply(instance, Display::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Display> STREAM_CODEC = StreamCodec.ofMember(Display::write, Display::new);

		public Display(final RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ItemStackTemplate.STREAM_CODEC.decode(registryByteBuf),
					CommonDataStructures.Label.STREAM_CODEC.decode(registryByteBuf),
					CommonDataStructures.Label.STREAM_CODEC.decode(registryByteBuf),
					CommonDataStructures.Label.STREAM_CODEC.decode(registryByteBuf),
					Identifier.STREAM_CODEC.decode(registryByteBuf),
					Identifier.STREAM_CODEC.decode(registryByteBuf)
			);
		}

		private void write(final FriendlyByteBuf registryByteBuf) {
			ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.displayStack);
			CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.title);
			CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.tabButtonTooltipLabel);
			CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.standardCraftingButtonLabel);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.backgroundTextureIdentifier);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.recipeListBackgroundSprite);
		}

		public Display copy() {
			return new Display(
					ItemStackTemplate.fromNonEmptyStack(this.displayStack.create()),
					this.title.copy(),
					this.tabButtonTooltipLabel.copy(),
					this.standardCraftingButtonLabel.copy(),
					this.backgroundTextureIdentifier,
					this.recipeListBackgroundSprite
			);
		}

	}

	public record SpecialCrafting(
			Display display,
			Optional<UpgradedItemSlot> upgradedItemSlot
	) {

		public static final Codec<SpecialCrafting> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Display.CODEC.fieldOf("display").forGetter(x -> x.display),
				UpgradedItemSlot.CODEC.optionalFieldOf("upgraded_item_slot").forGetter(x -> x.upgradedItemSlot)
		).apply(instance, SpecialCrafting::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, SpecialCrafting> STREAM_CODEC = StreamCodec.ofMember(SpecialCrafting::write, SpecialCrafting::new);

		public SpecialCrafting(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
			this(
					Display.STREAM_CODEC.decode(registryFriendlyByteBuf),
					ByteBufCodecs.optional(UpgradedItemSlot.STREAM_CODEC).decode(registryFriendlyByteBuf)
			);
		}

		private void write(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
			Display.STREAM_CODEC.encode(registryFriendlyByteBuf, this.display);
			ByteBufCodecs.optional(UpgradedItemSlot.STREAM_CODEC).encode(registryFriendlyByteBuf, this.upgradedItemSlot);
		}

		public SpecialCrafting copy() {
			return new SpecialCrafting(
					this.display.copy(),
					this.upgradedItemSlot.isPresent() ? Optional.of(this.upgradedItemSlot.get().copy()) : Optional.empty()
			);
		}

		public record Display(
				CommonDataStructures.Label toggleStandardCraftingLabel,
				CommonDataStructures.Label toggleSpecialCraftingLabel,
				CommonDataStructures.Label specialCraftingButtonLabel,
				Identifier backgroundTextureIdentifier,
				Identifier recipeListBackgroundSprite
		) {
			public static final Codec<RPGCraftingBenchTab.SpecialCrafting.Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
					CommonDataStructures.Label.CODEC.fieldOf("toggle_standard_crafting_label").forGetter(x -> x.toggleStandardCraftingLabel),
					CommonDataStructures.Label.CODEC.fieldOf("toggle_special_crafting_label").forGetter(x -> x.toggleSpecialCraftingLabel),
					CommonDataStructures.Label.CODEC.fieldOf("special_crafting_button_label").forGetter(x -> x.specialCraftingButtonLabel),
					Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier),
					Identifier.CODEC.fieldOf("recipe_list_background_sprite").forGetter(x -> x.recipeListBackgroundSprite)
			).apply(instance, RPGCraftingBenchTab.SpecialCrafting.Display::new));

			public static final StreamCodec<RegistryFriendlyByteBuf, RPGCraftingBenchTab.SpecialCrafting.Display> STREAM_CODEC = StreamCodec.ofMember(RPGCraftingBenchTab.SpecialCrafting.Display::write, RPGCraftingBenchTab.SpecialCrafting.Display::new);

			public Display(final FriendlyByteBuf friendlyByteBuf) {
				this(
						CommonDataStructures.Label.STREAM_CODEC.decode((RegistryFriendlyByteBuf) friendlyByteBuf),
						CommonDataStructures.Label.STREAM_CODEC.decode((RegistryFriendlyByteBuf) friendlyByteBuf),
						CommonDataStructures.Label.STREAM_CODEC.decode((RegistryFriendlyByteBuf) friendlyByteBuf),
						Identifier.STREAM_CODEC.decode(friendlyByteBuf),
						Identifier.STREAM_CODEC.decode(friendlyByteBuf)
				);
			}

			private void write(final FriendlyByteBuf friendlyByteBuf) {
				CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.toggleStandardCraftingLabel);
				CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.toggleSpecialCraftingLabel);
				CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) friendlyByteBuf, this.specialCraftingButtonLabel);
				Identifier.STREAM_CODEC.encode(friendlyByteBuf, this.backgroundTextureIdentifier);
				Identifier.STREAM_CODEC.encode(friendlyByteBuf, this.recipeListBackgroundSprite);
			}

			public RPGCraftingBenchTab.SpecialCrafting.Display copy() {
				return new RPGCraftingBenchTab.SpecialCrafting.Display(
						this.toggleStandardCraftingLabel.copy(),
						this.toggleSpecialCraftingLabel.copy(),
						this.specialCraftingButtonLabel.copy(),
						this.backgroundTextureIdentifier,
						this.recipeListBackgroundSprite
				);
			}

		}

	}

	public record UpgradedItemSlot(
			Optional<Identifier> slotIcon,
			List<String> tooltipLines
	) {

		public static final Codec<UpgradedItemSlot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.optionalFieldOf("slot_icon").forGetter(x -> x.slotIcon),
				Codec.STRING.listOf().optionalFieldOf("tooltip_lines", List.of()).forGetter(x -> x.tooltipLines)
		).apply(instance, UpgradedItemSlot::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, UpgradedItemSlot> STREAM_CODEC = StreamCodec.ofMember(UpgradedItemSlot::write, UpgradedItemSlot::new);

		public UpgradedItemSlot(final RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ByteBufCodecs.optional(Identifier.STREAM_CODEC).decode(registryByteBuf),
					ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(registryByteBuf)
			);
		}

		private void write(final FriendlyByteBuf registryByteBuf) {
			ByteBufCodecs.optional(Identifier.STREAM_CODEC).encode(registryByteBuf, this.slotIcon);
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(registryByteBuf, this.tooltipLines);
		}

		public UpgradedItemSlot copy() {
			return new UpgradedItemSlot(
					this.slotIcon,
					new ArrayList<>(this.tooltipLines)
			);
		}

	}

	public static final Identifier STASH_TAB_IDENTIFIER = RPGCrafting.identifier("stash_tab");

	@Nullable
	public static RPGCraftingBenchTab getRPGCraftingBenchTab(final RegistryAccess registryAccess, final Identifier identifier) {
		RPGCraftingBenchTab rpgCraftingBenchTab = null;
		if (identifier.equals(STASH_TAB_IDENTIFIER)) {
			return rpgCraftingBenchTab;
		}
		Optional<Registry<RPGCraftingBenchTab>> optionalRPGCraftingBenchTabRegistry = registryAccess.lookup(RPGCraftingRegistries.RPG_CRAFTING_BENCH_TAB_REGISTRY_KEY);
		if (optionalRPGCraftingBenchTabRegistry.isPresent()) {
			Optional<Holder.Reference<RPGCraftingBenchTab>> optionalRPGCraftingBenchTabReference = optionalRPGCraftingBenchTabRegistry.get().get(identifier);
			if (optionalRPGCraftingBenchTabReference.isPresent()) {
				rpgCraftingBenchTab = optionalRPGCraftingBenchTabReference.get().value();
			}
		}
		return rpgCraftingBenchTab;
	}

	public static Set<Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab>> getRPGCraftingBenchTabEntrySet(final RegistryAccess registryAccess) {
		Set<Map.Entry<ResourceKey<RPGCraftingBenchTab>, RPGCraftingBenchTab>> rpgCraftingBenchTabEntrySet = new HashSet<>();
		Optional<Registry<RPGCraftingBenchTab>> optionalRPGCraftingBenchTabRegistry = registryAccess.lookup(RPGCraftingRegistries.RPG_CRAFTING_BENCH_TAB_REGISTRY_KEY);
		if (optionalRPGCraftingBenchTabRegistry.isPresent()) {
			rpgCraftingBenchTabEntrySet.addAll(optionalRPGCraftingBenchTabRegistry.get().entrySet());
		}
		rpgCraftingBenchTabEntrySet.removeIf((resourceKeyRPGCraftingBenchTabEntry -> resourceKeyRPGCraftingBenchTabEntry.getKey().identifier().equals(STASH_TAB_IDENTIFIER)));
		return rpgCraftingBenchTabEntrySet;
	}

}
