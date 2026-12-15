package com.github.theredbrain.rpgcrafting.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

public class CommonDataStructures {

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
