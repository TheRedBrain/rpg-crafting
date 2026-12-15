package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
			Label title,
			Label tabButtonTooltipLabel,
			Label toggleStandardCraftingLabel,
			Label toggleSpecialCraftingLabel,
			Label standardCraftingButtonLabel,
			Label specialCraftingButtonLabel,
			Identifier backgroundTextureIdentifier,
			Identifier recipeListBackgroundSprite
	) {
		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("display_stack").forGetter(x -> x.displayStack),
				Label.CODEC.fieldOf("title").forGetter(x -> x.title),
				Label.CODEC.fieldOf("tab_button_tooltip_label").forGetter(x -> x.tabButtonTooltipLabel),
				Label.CODEC.fieldOf("toggle_standard_crafting_label").forGetter(x -> x.toggleStandardCraftingLabel),
				Label.CODEC.fieldOf("toggle_special_crafting_label").forGetter(x -> x.toggleSpecialCraftingLabel),
				Label.CODEC.fieldOf("standard_crafting_button_label").forGetter(x -> x.standardCraftingButtonLabel),
				Label.CODEC.fieldOf("special_crafting_button_label").forGetter(x -> x.specialCraftingButtonLabel),
				Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier),
				Identifier.CODEC.fieldOf("recipe_list_background_sprite").forGetter(x -> x.recipeListBackgroundSprite)
		).apply(instance, Display::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Display> STREAM_CODEC = StreamCodec.ofMember(Display::write, Display::new);

		public Display(final RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ItemStackTemplate.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Label.STREAM_CODEC.decode(registryByteBuf),
					Identifier.STREAM_CODEC.decode(registryByteBuf),
					Identifier.STREAM_CODEC.decode(registryByteBuf)
			);
		}

		private void write(final FriendlyByteBuf registryByteBuf) {
			ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.displayStack);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.title);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.tabButtonTooltipLabel);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.toggleStandardCraftingLabel);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.toggleSpecialCraftingLabel);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.standardCraftingButtonLabel);
			Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.specialCraftingButtonLabel);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.backgroundTextureIdentifier);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.recipeListBackgroundSprite);
		}

		public Display copy() {
			return new Display(
					ItemStackTemplate.fromNonEmptyStack(this.displayStack.create()),
					this.title.copy(),
					this.tabButtonTooltipLabel.copy(),
					this.toggleStandardCraftingLabel.copy(),
					this.toggleSpecialCraftingLabel.copy(),
					this.standardCraftingButtonLabel.copy(),
					this.specialCraftingButtonLabel.copy(),
					this.backgroundTextureIdentifier,
					this.recipeListBackgroundSprite
			);
		}

		public record Label(
				String labelString,
				List<ChatFormatting> formatting,
				boolean hasShadow
		) {

			public static final Codec<Label> CODEC = RecordCodecBuilder.create(instance -> instance.group(
					Codec.STRING.fieldOf("label").forGetter(x -> x.labelString),
					ChatFormatting.CODEC.listOf().optionalFieldOf("formatting", List.of()).forGetter(x -> x.formatting),
					Codec.BOOL.optionalFieldOf("has_shadow", true).forGetter(x -> x.hasShadow)
			).apply(instance, Label::new));

			public static final StreamCodec<RegistryFriendlyByteBuf, Label> STREAM_CODEC = StreamCodec.ofMember(Label::write, Label::new);

			public Label(final RegistryFriendlyByteBuf registryByteBuf) {
				this(
						ByteBufCodecs.STRING_UTF8.decode(registryByteBuf),
						registryByteBuf.readList(ByteBufCodecs.fromCodec(ChatFormatting.CODEC)),
						ByteBufCodecs.BOOL.decode(registryByteBuf)
				);
			}

			private void write(final FriendlyByteBuf registryByteBuf) {
				ByteBufCodecs.STRING_UTF8.encode(registryByteBuf, this.labelString);
				registryByteBuf.writeCollection(this.formatting, ByteBufCodecs.fromCodec(ChatFormatting.CODEC));
				ByteBufCodecs.BOOL.encode(registryByteBuf, this.hasShadow);
			}

			public Label copy() {
				return new Label(
						this.labelString,
						new ArrayList<>(this.formatting),
						this.hasShadow
				);
			}

			public Component getStyledComponent() {
				ChatFormatting[] chatFormattings = new ChatFormatting[this.formatting.size()];
				for (int i = 0; i < this.formatting.size(); i++) {
					chatFormattings[i] = this.formatting.get(i);
				}
				MutableComponent component = Component.translatable(this.labelString).withStyle(chatFormattings);
				if (!this.hasShadow) {
					component.withoutShadow();
				}
				return component;
			}
		}

	}

	public record SpecialCrafting(
			Optional<UpgradedItemSlot> upgradedItemSlot
	) {

		public static final Codec<SpecialCrafting> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UpgradedItemSlot.CODEC.optionalFieldOf("upgraded_item_slot").forGetter(x -> x.upgradedItemSlot)
		).apply(instance, SpecialCrafting::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, SpecialCrafting> STREAM_CODEC = StreamCodec.ofMember(SpecialCrafting::write, SpecialCrafting::new);

		public SpecialCrafting(final RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ByteBufCodecs.optional(UpgradedItemSlot.STREAM_CODEC).decode(registryByteBuf)
			);
		}

		private void write(final FriendlyByteBuf registryByteBuf) {
			ByteBufCodecs.optional(UpgradedItemSlot.STREAM_CODEC).encode((RegistryFriendlyByteBuf) registryByteBuf, this.upgradedItemSlot);
		}

		public SpecialCrafting copy() {
			return new SpecialCrafting(
					this.upgradedItemSlot.isPresent() ? Optional.of(this.upgradedItemSlot.get().copy()) : Optional.empty()
			);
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
