package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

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
			RPGCraftingBenchTab.Display.Label title,
			RPGCraftingBenchTab.Display.Label tabButtonLabel,
			Identifier backgroundTextureIdentifier,
			Identifier isolatedBackgroundTextureIdentifier
	) {
		public static final Codec<Display> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("display_stack").forGetter(x -> x.displayStack),
				RPGCraftingBenchTab.Display.Label.CODEC.fieldOf("title").forGetter(x -> x.title),
				RPGCraftingBenchTab.Display.Label.CODEC.fieldOf("tab_button_label").forGetter(x -> x.tabButtonLabel),
				Identifier.CODEC.fieldOf("background_texture_identifier").forGetter(x -> x.backgroundTextureIdentifier),
				Identifier.CODEC.fieldOf("isolated_background_texture_identifier").forGetter(x -> x.isolatedBackgroundTextureIdentifier)
		).apply(instance, Display::new));

	}

	public TagKey<Block> getTabProviderBlocks() {
		return this.tabProviderBlocks;
	}

	@Nullable
	public static RPGStashTab getRPGStashTab(final RegistryAccess registryAccess, final Identifier identifier) {
		RPGStashTab rpgCraftingBenchTab = null;
		Optional<Registry<RPGStashTab>> optionalRPGCraftingBenchTabRegistry = registryAccess.lookup(RPGCraftingRegistries.RPG_STASH_TAB_REGISTRY_KEY);
		if (optionalRPGCraftingBenchTabRegistry.isPresent()) {
			Optional<Holder.Reference<RPGStashTab>> optionalRPGCraftingBenchTabReference = optionalRPGCraftingBenchTabRegistry.get().get(identifier);
			if (optionalRPGCraftingBenchTabReference.isPresent()) {
				rpgCraftingBenchTab = optionalRPGCraftingBenchTabReference.get().value();
			}
		}
		return rpgCraftingBenchTab;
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
