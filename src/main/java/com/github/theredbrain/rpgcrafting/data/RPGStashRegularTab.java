package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerMixin;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

public class RPGStashRegularTab extends RPGStashTab {

	public RPGStashRegularTab(Display display, Optional<ResourceKey<Attribute>> stashTabSizeAttribute, TagKey<Block> tabProviderBlocks) {
		super(display, stashTabSizeAttribute, tabProviderBlocks);
	}

	public static final Codec<RPGStashRegularTab> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Display.CODEC.fieldOf("display").forGetter(x -> x.display),
			ResourceKey.codec(Registries.ATTRIBUTE).optionalFieldOf("stash_tab_size_attribute").forGetter(x -> x.stashTabSizeAttribute),
			TagKey.codec(Registries.BLOCK).fieldOf("tab_provider_blocks").forGetter(x -> x.tabProviderBlocks)
	).apply(instance, RPGStashRegularTab::new));

	@Override
	public Codec<? extends RPGStashTab> getCodec() {
		return CODEC;
	}

	@Override
	public Container getContainer(Player player) {
		return ((DuckPlayerMixin) player).rpgcrafting$getStashContainer();
	}
}
