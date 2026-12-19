package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public abstract class RPGStashTab {
	protected final Display display;
	protected final Optional<ResourceKey<Attribute>> stashTabSizeAttribute;
	protected final TagKey<Block> tabProviderBlocks;

	public RPGStashTab(Display display, Optional<ResourceKey<Attribute>> stashTabSizeAttribute, TagKey<Block> tabProviderBlocks) {
		this.display = display;
		this.stashTabSizeAttribute = stashTabSizeAttribute;
		this.tabProviderBlocks = tabProviderBlocks;
	}

	public abstract Codec<? extends RPGStashTab> getCodec();

	public record Display(
			ItemStackTemplate displayStack,
			CommonDataStructures.Label title,
			CommonDataStructures.Label tabButtonTooltipLabel,
			Identifier backgroundTextureIdentifier
	) {
		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("display_stack").forGetter(x -> x.displayStack),
				CommonDataStructures.Label.CODEC.fieldOf("title").forGetter(x -> x.title),
				CommonDataStructures.Label.CODEC.fieldOf("tab_button_tooltip_label").forGetter(x -> x.tabButtonTooltipLabel),
				Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier)
		).apply(instance, Display::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Display> STREAM_CODEC = StreamCodec.ofMember(Display::write, Display::new);

		public Display(final RegistryFriendlyByteBuf registryByteBuf) {
			this(
					ItemStackTemplate.STREAM_CODEC.decode(registryByteBuf),
					CommonDataStructures.Label.STREAM_CODEC.decode(registryByteBuf),
					CommonDataStructures.Label.STREAM_CODEC.decode(registryByteBuf),
					Identifier.STREAM_CODEC.decode(registryByteBuf)
			);
		}

		private void write(final FriendlyByteBuf registryByteBuf) {
			ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.displayStack);
			CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.title);
			CommonDataStructures.Label.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.tabButtonTooltipLabel);
			Identifier.STREAM_CODEC.encode(registryByteBuf, this.backgroundTextureIdentifier);
		}

		public Display copy() {
			return new Display(
					ItemStackTemplate.fromNonEmptyStack(this.displayStack.create()),
					this.title.copy(),
					this.tabButtonTooltipLabel.copy(),
					this.backgroundTextureIdentifier
			);
		}

	}

	public Display getDisplay() {
		return this.display;
	}

	public Optional<ResourceKey<Attribute>> getStashTabSizeAttribute() {
		return this.stashTabSizeAttribute;
	}

	public TagKey<Block> getTabProviderBlocks() {
		return this.tabProviderBlocks;
	}

//	@Nullable
//	public static RPGStashTab getRPGStashTab(final RegistryAccess registryAccess, final Identifier identifier) {
//		RPGStashTab rpgStashTab = null;
//		Optional<Registry<RPGStashTab>> optionalRPGStashTabRegistry = registryAccess.lookup(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY);
//		if (optionalRPGStashTabRegistry.isPresent()) {
//			Optional<Holder.Reference<RPGStashTab>> optionalRPGStashTabReference = optionalRPGStashTabRegistry.get().get(identifier);
//			if (optionalRPGStashTabReference.isPresent()) {
//				rpgStashTab = optionalRPGStashTabReference.get().value();
//			}
//		}
//		return rpgStashTab;
//	}

	@Nullable
	public static RPGStashTab getRPGStashTab(final Identifier identifier) {
		RPGStashTab rpgStashTab = null;
		Optional<Holder.Reference<RPGStashTab>> optionalRPGStashTabReference = RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY.get(identifier);
		if (optionalRPGStashTabReference.isPresent()) {
			rpgStashTab = optionalRPGStashTabReference.get().value();
		}
		return rpgStashTab;
	}

	public static Set<Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab>> getRPGStashTabEntrySet(final RegistryAccess registryAccess) {
		Set<Map.Entry<ResourceKey<RPGStashTab>, RPGStashTab>> rpgCraftingBenchTabEntrySet = new HashSet<>();
		Optional<Registry<RPGStashTab>> optionalRPGCraftingBenchTabRegistry = registryAccess.lookup(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY);
		if (optionalRPGCraftingBenchTabRegistry.isPresent()) {
			rpgCraftingBenchTabEntrySet.addAll(optionalRPGCraftingBenchTabRegistry.get().entrySet());
		}
		return rpgCraftingBenchTabEntrySet;
	}

	public abstract Container getContainer(Player player);

}
