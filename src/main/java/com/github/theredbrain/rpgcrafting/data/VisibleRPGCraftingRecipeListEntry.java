package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.List;

public record VisibleRPGCraftingRecipeListEntry(
		ItemStackTemplate result,
		List<RPGCraftingRecipe.RPGItemStackIngredient> rpgItemStackIngredients,
		List<RPGCraftingRecipe.RPGIngredient> rpgIngredients,
		int level,
		String craftButtonMessage,
		String craftingResultDescriptionString
) {

	public static final StreamCodec<RegistryFriendlyByteBuf, VisibleRPGCraftingRecipeListEntry> STREAM_CODEC = StreamCodec.ofMember(VisibleRPGCraftingRecipeListEntry::write, VisibleRPGCraftingRecipeListEntry::new);

	public VisibleRPGCraftingRecipeListEntry(final FriendlyByteBuf registryByteBuf) {
		this(
				ItemStackTemplate.STREAM_CODEC.decode((RegistryFriendlyByteBuf) registryByteBuf),
				registryByteBuf.readList(RPGCraftingRecipe.RPGItemStackIngredient.STREAM_CODEC),
				registryByteBuf.readList(RPGCraftingRecipe.RPGIngredient.STREAM_CODEC),
				registryByteBuf.readInt(),
				registryByteBuf.readUtf(),
				registryByteBuf.readUtf()
		);
	}

	private void write(final FriendlyByteBuf registryByteBuf) {
		ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.result);
		registryByteBuf.writeCollection(this.rpgItemStackIngredients, RPGCraftingRecipe.RPGItemStackIngredient.STREAM_CODEC);
		registryByteBuf.writeCollection(this.rpgIngredients, RPGCraftingRecipe.RPGIngredient.STREAM_CODEC);
		registryByteBuf.writeInt(this.level);
		registryByteBuf.writeUtf(this.craftButtonMessage);
		registryByteBuf.writeUtf(this.craftingResultDescriptionString);
	}

	public boolean hasIngredient(MultipleStackRecipeInput input) {
		int inputSize = input.size();
		Container inputCopy = new SimpleContainer(inputSize);
		int j;
		for (j = 0; j < inputSize; j++) {
			inputCopy.setItem(j, input.getItem(j).copy());
		}

		for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : this.rpgItemStackIngredients) {
			for (j = 0; j < inputSize; j++) {
				if (RPGCraftingRecipe.checkItemStackIngredient(itemStackIngredient, inputCopy.getItem(j))) {
					return true;
				}
			}
		}
		for (RPGCraftingRecipe.RPGIngredient rpgIngredient : this.rpgIngredients) {
			for (j = 0; j < inputSize; j++) {
				if (rpgIngredient.ingredient().test(inputCopy.getItem(j))) {
					return true;
				}
			}
		}
		return false;
	}

}
