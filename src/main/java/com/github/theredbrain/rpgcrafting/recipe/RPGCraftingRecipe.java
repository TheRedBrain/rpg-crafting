package com.github.theredbrain.rpgcrafting.recipe;

import com.github.theredbrain.rpgcrafting.data.item_upgrade_types.ItemUpgradeType;
import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class RPGCraftingRecipe implements Recipe<MultipleStackRecipeInput> {
	public final Optional<RPGUpgradedItemStack> upgradedItemStack;
	public final List<RPGItemStackIngredient> rpgItemStackIngredients;
	public final List<RPGIngredient> rpgIngredients;
	public final ItemStackTemplate result;
	public int level;
	public Optional<RPGRecipeCategory> recipeCategory;
	public final boolean showNotification;
	public final boolean requiresUnlockAdvancement;

	public RPGCraftingRecipe(
			Optional<RPGUpgradedItemStack> upgradedItemStack,
			List<RPGItemStackIngredient> rpgItemStackIngredients,
			List<RPGIngredient> rpgIngredients,
			ItemStackTemplate result,
			int level,
			Optional<RPGRecipeCategory> recipeCategory,
			boolean showNotification,
			boolean requiresUnlockAdvancement
	) {
		this.upgradedItemStack = upgradedItemStack;
		this.rpgItemStackIngredients = rpgItemStackIngredients;
		this.rpgIngredients = rpgIngredients;
		this.result = result;
		this.level = level;
		this.recipeCategory = recipeCategory;
		this.showNotification = showNotification;
		this.requiresUnlockAdvancement = requiresUnlockAdvancement;
	}

	public static final MapCodec<RPGCraftingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					RPGUpgradedItemStack.CODEC.optionalFieldOf("upgraded_item_stack").forGetter(recipe -> recipe.upgradedItemStack),
					RPGItemStackIngredient.CODEC.listOf().fieldOf("rpg_item_stack_ingredients").forGetter(recipe -> recipe.rpgItemStackIngredients),
					RPGIngredient.CODEC.listOf().fieldOf("rpg_ingredients").forGetter(recipe -> recipe.rpgIngredients),
					ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
					Codec.INT.optionalFieldOf("level", 0).forGetter(recipe -> recipe.level),
					RPGRecipeCategory.CODEC.optionalFieldOf("category").forGetter(recipe -> recipe.recipeCategory),
					Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(recipe -> recipe.showNotification),
					Codec.BOOL.optionalFieldOf("requires_unlock_advancement", false).forGetter(recipe -> recipe.requiresUnlockAdvancement)
			).apply(instance, RPGCraftingRecipe::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, RPGCraftingRecipe> STREAM_CODEC = StreamCodec.of(
			RPGCraftingRecipe::write, RPGCraftingRecipe::new
	);

	private RPGCraftingRecipe(RegistryFriendlyByteBuf buf) {
		this(
				RPGUpgradedItemStack.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
				RPGItemStackIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
				RPGIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
				ItemStackTemplate.STREAM_CODEC.decode(buf),
				buf.readInt(),
				RPGRecipeCategory.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
				buf.readBoolean(),
				buf.readBoolean()
		);
	}

	private static void write(RegistryFriendlyByteBuf buf, RPGCraftingRecipe recipe) {
		RPGUpgradedItemStack.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buf, recipe.upgradedItemStack);
		RPGItemStackIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.rpgItemStackIngredients);
		RPGIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.rpgIngredients);
		ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
		buf.writeInt(recipe.level);
		RPGRecipeCategory.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buf, recipe.recipeCategory);
		buf.writeBoolean(recipe.showNotification);
		buf.writeBoolean(recipe.requiresUnlockAdvancement);
	}

	@Override
	public boolean matches(MultipleStackRecipeInput input, Level level) {
		boolean bl = true;
		ItemStack itemStack;
		int inputSize = input.size();
		Container playerInventoryCopy = new SimpleContainer(inputSize);
		int j;

		for (j = 0; j < inputSize; j++) {
			playerInventoryCopy.setItem(j, input.getItem(j).copy());
		}

		if ((this.upgradedItemStack.isPresent() && !checkItemStackIngredient(this.upgradedItemStack.get().rpgItemStackIngredient, playerInventoryCopy.getItem(0)))
				|| (this.upgradedItemStack.isEmpty() && !playerInventoryCopy.getItem(0).isEmpty())) {
			return false;
		}

		for (RPGItemStackIngredient itemStackIngredient : this.rpgItemStackIngredients) {
			int ingredientCount = itemStackIngredient.itemStack.count();
			for (j = 1; j < inputSize; j++) {
				bl = false;
				if (checkItemStackIngredient(itemStackIngredient, playerInventoryCopy.getItem(j))) {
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
		for (RPGIngredient rpgIngredient : this.rpgIngredients) {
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

	@Override
	public ItemStack assemble(MultipleStackRecipeInput input) {
		return this.result.create().copy();
	}

	public boolean hasIngredient(MultipleStackRecipeInput input) {
		int inputSize = input.size();
		Container inputCopy = new SimpleContainer(inputSize);
		int j;
		for (j = 0; j < inputSize; j++) {
			inputCopy.setItem(j, input.getItem(j).copy());
		}

		for (RPGItemStackIngredient itemStackIngredient : this.rpgItemStackIngredients) {
			for (j = 0; j < inputSize; j++) {
				if (checkItemStackIngredient(itemStackIngredient, inputCopy.getItem(j))) {
					return true;
				}
			}
		}
		for (RPGIngredient rpgIngredient : this.rpgIngredients) {
			for (j = 0; j < inputSize; j++) {
				if (rpgIngredient.ingredient().test(inputCopy.getItem(j))) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public RecipeSerializer<RPGCraftingRecipe> getSerializer() {
		return RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_SERIALIZER;
	}

	@Override
	public RecipeType<RPGCraftingRecipe> getType() {
		return RPGCraftingRecipeTypes.RPG_CRAFTING_RECIPE_TYPE;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return null;
	}

	public static boolean checkItemStackIngredient(RPGItemStackIngredient rpgItemStackIngredient, ItemStack itemStack) {
		if (rpgItemStackIngredient.completeComponentMatch) {
			return ItemStack.isSameItemSameComponents(rpgItemStackIngredient.itemStack.create(), itemStack);
		} else {
			if (!rpgItemStackIngredient.itemStack.is(itemStack.getItem())) {
				return false;
			} else {
				return (rpgItemStackIngredient.itemStack.create().isEmpty() && itemStack.isEmpty()) || itemStack.getComponentsPatch().entrySet().containsAll(rpgItemStackIngredient.itemStack.create().getComponentsPatch().entrySet());
			}
		}
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return this.showNotification;
	}

	@Override
	public String group() {
		return "";
	}

	public record RPGUpgradedItemStack(
			RPGItemStackIngredient rpgItemStackIngredient,
			Optional<ItemUpgradeType> upgradeType
	) {

		public static final Codec<RPGUpgradedItemStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				RPGItemStackIngredient.CODEC.fieldOf("rpg_item_stack_ingredient").forGetter(x -> x.rpgItemStackIngredient),
				ItemUpgradeType.CODEC.optionalFieldOf("upgrade_type").forGetter(x -> x.upgradeType)
		).apply(instance, RPGUpgradedItemStack::new));

		public static final StreamCodec<FriendlyByteBuf, RPGUpgradedItemStack> STREAM_CODEC = new StreamCodec<>() {
			public RPGUpgradedItemStack decode(FriendlyByteBuf registryByteBuf) {
				return new RPGUpgradedItemStack(
						RPGItemStackIngredient.STREAM_CODEC.decode(registryByteBuf),
						ByteBufCodecs.fromCodec(ItemUpgradeType.CODEC).apply(ByteBufCodecs::optional).decode(registryByteBuf)
				);
			}

			public void encode(FriendlyByteBuf registryByteBuf, RPGUpgradedItemStack rpgUpgradedItemStack) {
				RPGItemStackIngredient.STREAM_CODEC.encode(registryByteBuf, rpgUpgradedItemStack.rpgItemStackIngredient);
				ByteBufCodecs.fromCodec(ItemUpgradeType.CODEC).apply(ByteBufCodecs::optional).encode(registryByteBuf, rpgUpgradedItemStack.upgradeType);
			}
		};

	}

	public record RPGItemStackIngredient(
			ItemStackTemplate itemStack,
			boolean completeComponentMatch,
			boolean isConsumed
	) {

		public static final StreamCodec<FriendlyByteBuf, RPGItemStackIngredient> STREAM_CODEC = new StreamCodec<>() {
			public RPGItemStackIngredient decode(FriendlyByteBuf registryByteBuf) {
				ItemStackTemplate itemStack = ItemStackTemplate.STREAM_CODEC.decode((RegistryFriendlyByteBuf) registryByteBuf);
				boolean compareAllComponents = ByteBufCodecs.BOOL.decode(registryByteBuf);
				boolean isConsumed = ByteBufCodecs.BOOL.decode(registryByteBuf);
				return new RPGItemStackIngredient(itemStack, compareAllComponents, isConsumed);
			}

			public void encode(FriendlyByteBuf registryByteBuf, RPGItemStackIngredient itemStackIngredient) {
				ItemStackTemplate.STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, itemStackIngredient.itemStack);
				ByteBufCodecs.BOOL.encode(registryByteBuf, itemStackIngredient.completeComponentMatch);
				ByteBufCodecs.BOOL.encode(registryByteBuf, itemStackIngredient.isConsumed);
			}
		};

		public static final Codec<RPGItemStackIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStackTemplate.CODEC.fieldOf("item_stack").forGetter(x -> x.itemStack),
				Codec.BOOL.optionalFieldOf("complete_component_match", true).forGetter(x -> x.completeComponentMatch),
				Codec.BOOL.optionalFieldOf("is_consumed", true).forGetter(x -> x.isConsumed)
		).apply(instance, RPGItemStackIngredient::new));

	}

	public record RPGIngredient(
			Ingredient ingredient,
			boolean isConsumed
	) {

		public static final StreamCodec<FriendlyByteBuf, RPGIngredient> STREAM_CODEC = new StreamCodec<>() {
			public RPGIngredient decode(FriendlyByteBuf registryByteBuf) {
				Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode((RegistryFriendlyByteBuf) registryByteBuf);
				boolean isConsumed = ByteBufCodecs.BOOL.decode(registryByteBuf);
				return new RPGIngredient(ingredient, isConsumed);
			}

			public void encode(FriendlyByteBuf registryByteBuf, RPGIngredient itemStackIngredient) {
				Ingredient.CONTENTS_STREAM_CODEC.encode((RegistryFriendlyByteBuf) registryByteBuf, itemStackIngredient.ingredient);
				ByteBufCodecs.BOOL.encode(registryByteBuf, itemStackIngredient.isConsumed);
			}
		};

		public static final Codec<RPGIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
				Codec.BOOL.optionalFieldOf("is_consumed", true).forGetter(x -> x.isConsumed)
		).apply(instance, RPGIngredient::new));

	}

	public record RPGRecipeCategory(
			Identifier identifier,
			boolean isSpecial
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, RPGRecipeCategory> STREAM_CODEC = new StreamCodec<>() {
			public RPGRecipeCategory decode(RegistryFriendlyByteBuf registryByteBuf) {
				return new RPGRecipeCategory(
						Identifier.STREAM_CODEC.decode(registryByteBuf),
						ByteBufCodecs.BOOL.decode(registryByteBuf)
				);
			}

			public void encode(RegistryFriendlyByteBuf registryByteBuf, RPGRecipeCategory itemStackIngredient) {
				Identifier.STREAM_CODEC.encode(registryByteBuf, itemStackIngredient.identifier);
				ByteBufCodecs.BOOL.encode(registryByteBuf, itemStackIngredient.isSpecial);
			}
		};

		public static final Codec<RPGRecipeCategory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("identifier").forGetter(recipe -> recipe.identifier),
				Codec.BOOL.optionalFieldOf("is_special", false).forGetter(x -> x.isSpecial)
		).apply(instance, RPGRecipeCategory::new));

	}

	// TODO rework into a registry similar to rogue loot table entry components
	public enum UpgradeType implements StringRepresentable {
		NONE("none"),
		COPY_COMPONENTS("copy_components");

		private final String name;

		UpgradeType(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}

		public static final Codec<UpgradeType> CODEC = Codec.STRING.xmap(UpgradeType::valueOf, Enum::name);

		public static UpgradeType byName(String name) {
			return Arrays.stream(UpgradeType.values()).filter(upgradeType -> upgradeType.getSerializedName().equals(name)).findFirst().orElse(NONE);
		}

		public Component asText() {
			return Component.translatable("gui.rpg_crafting_recipe.upgradeType." + this.name);
		}
	}
}
