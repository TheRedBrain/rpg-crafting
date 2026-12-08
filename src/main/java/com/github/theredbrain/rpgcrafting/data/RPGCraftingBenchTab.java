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
		boolean specialCraftingEnabled,
		Optional<Identifier> tabLevelAttribute,
		HolderSet<Block> tabProviderBlocks,
		HolderSet<Block> levelProviderBlocks,
		boolean enableUpgradeItemSlot
) {
	public static final Codec<RPGCraftingBenchTab> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			Codec.BOOL.optionalFieldOf("special_crafting_enabled", true).forGetter(x -> x.specialCraftingEnabled),
			Identifier.CODEC.optionalFieldOf("tab_level_attribute").forGetter(x -> x.tabLevelAttribute),
			RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("tab_provider_blocks").forGetter(x -> x.tabProviderBlocks),
			RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("level_provider_blocks").forGetter(x -> x.levelProviderBlocks),
			Codec.BOOL.optionalFieldOf("enable_upgrade_item_slot", false).forGetter(x -> x.enableUpgradeItemSlot)
	).apply(instance, RPGCraftingBenchTab::new));

	public record Display(
			ItemStackTemplate displayStack,
			Label title,
			Label tabButtonTooltipLabel,
			Label toggleStandardCraftingLabel,
			Label toggleSpecialCraftingLabel,
			Label standardCraftingButtonLabel,
			Label specialCraftingButtonLabel,
			String recipeListCraftButtonMessage,
			Identifier backgroundTextureIdentifier,
			Identifier isolatedBackgroundTextureIdentifier
	) {
		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("display_stack").forGetter(x -> x.displayStack),
				Label.CODEC.fieldOf("title").forGetter(x -> x.title),
				Label.CODEC.fieldOf("tab_button_tooltip_label").forGetter(x -> x.tabButtonTooltipLabel),
				Label.CODEC.fieldOf("toggle_standard_crafting_label").forGetter(x -> x.toggleStandardCraftingLabel),
				Label.CODEC.fieldOf("toggle_special_crafting_label").forGetter(x -> x.toggleSpecialCraftingLabel),
				Label.CODEC.fieldOf("standard_crafting_button_label").forGetter(x -> x.standardCraftingButtonLabel),
				Label.CODEC.fieldOf("special_crafting_button_label").forGetter(x -> x.specialCraftingButtonLabel),
				Codec.STRING.fieldOf("recipe_list_craft_button_message").forGetter(x -> x.recipeListCraftButtonMessage),
				Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier),
				Identifier.CODEC.fieldOf("isolated_background_texture_identifier").forGetter(x -> x.isolatedBackgroundTextureIdentifier)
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
					ByteBufCodecs.STRING_UTF8.decode(registryByteBuf),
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
			ByteBufCodecs.STRING_UTF8.encode(registryByteBuf, this.recipeListCraftButtonMessage);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.backgroundTextureIdentifier);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.isolatedBackgroundTextureIdentifier);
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
					this.recipeListCraftButtonMessage,
					this.backgroundTextureIdentifier,
					this.isolatedBackgroundTextureIdentifier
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
					component = component.withoutShadow();
				}
				return component;
			}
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
