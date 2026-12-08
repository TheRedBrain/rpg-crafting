package com.github.theredbrain.rpgcrafting.data;

import com.github.theredbrain.rpgcrafting.recipe.RPGCraftingRecipe;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record VisibleRPGCraftingRecipe(
		ResourceKey<Recipe<?>> recipeIdentifier,
		ItemStackTemplate result,
		Optional<RPGCraftingRecipe.RPGUpgradedItemStack> upgradedItemStack,
		List<RPGCraftingRecipe.RPGItemStackIngredient> rpgItemStackIngredients,
		List<RPGCraftingRecipe.RPGIngredient> rpgIngredients,
		int level,
		String craftButtonMessage,
		String craftingResultDescriptionString
) {

	public static final StreamCodec<RegistryFriendlyByteBuf, VisibleRPGCraftingRecipe> STREAM_CODEC = StreamCodec.ofMember(VisibleRPGCraftingRecipe::write, VisibleRPGCraftingRecipe::new);

	public VisibleRPGCraftingRecipe(final FriendlyByteBuf registryByteBuf) {
		this(
				ResourceKey.streamCodec(Registries.RECIPE).decode(registryByteBuf),
				ItemStackTemplate.STREAM_CODEC.decode((RegistryFriendlyByteBuf) registryByteBuf),
				RPGCraftingRecipe.RPGUpgradedItemStack.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(registryByteBuf),
				registryByteBuf.readList(RPGCraftingRecipe.RPGItemStackIngredient.STREAM_CODEC),
				registryByteBuf.readList(RPGCraftingRecipe.RPGIngredient.STREAM_CODEC),
				registryByteBuf.readInt(),
				registryByteBuf.readUtf(),
				registryByteBuf.readUtf()
		);
	}

	private void write(final FriendlyByteBuf registryByteBuf) {
		ResourceKey.streamCodec(Registries.RECIPE).encode(registryByteBuf, this.recipeIdentifier);
		ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, this.result);
		RPGCraftingRecipe.RPGUpgradedItemStack.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(registryByteBuf, this.upgradedItemStack);
		registryByteBuf.writeCollection(this.rpgItemStackIngredients, RPGCraftingRecipe.RPGItemStackIngredient.STREAM_CODEC);
		registryByteBuf.writeCollection(this.rpgIngredients, RPGCraftingRecipe.RPGIngredient.STREAM_CODEC);
		registryByteBuf.writeInt(this.level);
		registryByteBuf.writeUtf(this.craftButtonMessage);
		registryByteBuf.writeUtf(this.craftingResultDescriptionString);
	}

	public boolean matches(MultipleStackRecipeInput input) {
		boolean bl = true;
		ItemStack itemStack;
		int inputSize = input.size();
		Container playerInventoryCopy = new SimpleContainer(inputSize);
		int j;

		for (j = 0; j < inputSize; j++) {
			playerInventoryCopy.setItem(j, input.getItem(j).copy());
		}

		Optional<RPGCraftingRecipe.RPGUpgradedItemStack> optionalRPGItemStackIngredient = this.upgradedItemStack;
		if (optionalRPGItemStackIngredient.isPresent() && !RPGCraftingRecipe.checkItemStackIngredient(optionalRPGItemStackIngredient.get().rpgItemStackIngredient(), playerInventoryCopy.getItem(0))) {
			return false;
		}

		for (RPGCraftingRecipe.RPGItemStackIngredient itemStackIngredient : this.rpgItemStackIngredients) {
			int ingredientCount = itemStackIngredient.itemStack().count();
			for (j = 1; j < inputSize; j++) {
				bl = false;
				if (RPGCraftingRecipe.checkItemStackIngredient(itemStackIngredient, playerInventoryCopy.getItem(j))) {
					itemStack = playerInventoryCopy.getItem(j).copy();
					int stackCount = itemStack.getCount();
					if (stackCount > ingredientCount) {
						itemStack.setCount(stackCount - ingredientCount);
						ingredientCount = 0;
						playerInventoryCopy.setItem(j, itemStack);
					} else {
						ingredientCount -= stackCount;
						playerInventoryCopy.setItem(j, ItemStack.EMPTY);
					}
					if (ingredientCount <= 0) {
						bl = true;
						break;
					}
				}
			}
			if (!bl) {
				return false;
			}
		}
		for (RPGCraftingRecipe.RPGIngredient rpgIngredient : this.rpgIngredients) {
			for (j = 1; j < inputSize; j++) {
				bl = false;
				if (rpgIngredient.ingredient().test(playerInventoryCopy.getItem(j))) {
					itemStack = playerInventoryCopy.getItem(j).copy();
					int stackCount = itemStack.getCount();
					if (stackCount > 1) {
						itemStack.setCount(stackCount - 1);
						playerInventoryCopy.setItem(j, itemStack);
						bl = true;
						break;
					} else {
						playerInventoryCopy.setItem(j, ItemStack.EMPTY);
						bl = true;
						break;
					}
				}
			}
			if (!bl) {
				return false;
			}
		}
		return bl;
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
