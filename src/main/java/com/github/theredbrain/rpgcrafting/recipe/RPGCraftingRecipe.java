package com.github.theredbrain.rpgcrafting.recipe;

import com.github.theredbrain.rpgcrafting.recipe.input.MultipleStackRecipeInput;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingRecipeTypes;
import com.github.theredbrain.rpgcrafting.screen.CraftingBenchBlockScreenHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class RPGCraftingRecipe implements Recipe<MultipleStackRecipeInput> {
	public final Optional<RPGUpgradedItemStack> upgradedItemStack;
	public final List<RPGItemStackIngredient> rpgItemStackIngredients;
	public final List<RPGIngredient> rpgIngredients;
	public final ItemStackTemplate result;
	public int level;
	public int tab;
	public Optional<RPGRecipeCategory> recipeCategory;
	public final String recipeType;
	public final boolean showNotification;
	public final boolean requiresUnlockAdvancement;

	public RPGCraftingRecipe(
			Optional<RPGUpgradedItemStack> upgradedItemStack,
			List<RPGItemStackIngredient> rpgItemStackIngredients,
			List<RPGIngredient> rpgIngredients,
			ItemStackTemplate result,
			int level,
			int tab,
			Optional<RPGRecipeCategory> recipeCategory,
			String recipeType,
			boolean showNotification,
			boolean requiresUnlockAdvancement
	) {
		this.upgradedItemStack = upgradedItemStack;
		this.rpgItemStackIngredients = rpgItemStackIngredients;
		this.rpgIngredients = rpgIngredients;
		this.result = result;
		this.level = level;
		this.tab = tab;
		this.recipeCategory = recipeCategory;
		this.recipeType = recipeType;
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
					Codec.INT.optionalFieldOf("tab", 0).forGetter(recipe -> recipe.tab),
					RPGRecipeCategory.CODEC.optionalFieldOf("category").forGetter(recipe -> recipe.recipeCategory),
					Codec.STRING.optionalFieldOf("recipe_type", "").forGetter(recipe -> recipe.recipeType),
					Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(recipe -> recipe.showNotification),
					Codec.BOOL.optionalFieldOf("requires_unlock_advancement", false).forGetter(recipe -> recipe.requiresUnlockAdvancement)
			).apply(instance, RPGCraftingRecipe::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, RPGCraftingRecipe> STREAM_CODEC = StreamCodec.of(
			RPGCraftingRecipe::write, RPGCraftingRecipe::new
	);

//	@Override
//	public MapCodec<RPGCraftingRecipe> codec() {
//		return MAP_CODEC;
//	}
//
//	@Override
//	public StreamCodec<RegistryFriendlyByteBuf, RPGCraftingRecipe> streamCodec() {
//		return PACKET_CODEC;
//	}

	private RPGCraftingRecipe(RegistryFriendlyByteBuf buf) {
		this(
				RPGUpgradedItemStack.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
				RPGItemStackIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
				RPGIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
				ItemStackTemplate.STREAM_CODEC.decode(buf),
				buf.readInt(),
				buf.readInt(),
				RPGRecipeCategory.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
				buf.readUtf(),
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
		buf.writeInt(recipe.tab);
		RPGRecipeCategory.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buf, recipe.recipeCategory);
		buf.writeUtf(recipe.recipeType);
		buf.writeBoolean(recipe.showNotification);
		buf.writeBoolean(recipe.requiresUnlockAdvancement);
	}

//	public static final RecipeSerializer<RPGCraftingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public boolean matches(MultipleStackRecipeInput input, Level world) {
		boolean bl = true;
		ItemStack itemStack;
		int inputSize = input.size();
		Container playerInventoryCopy = new SimpleContainer(inputSize);
		int j;

		for (j = 0; j < inputSize; j++) {
			playerInventoryCopy.setItem(j, input.getItem(j).copy());
		}

		Optional<RPGUpgradedItemStack> optionalRPGItemStackIngredient = this.upgradedItemStack;
		if (optionalRPGItemStackIngredient.isPresent() && !checkItemStackIngredient(optionalRPGItemStackIngredient.get().rpgItemStackIngredient, playerInventoryCopy.getItem(0))) {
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

//	@Override
//	public ItemStack craft(MultipleStackRecipeInput input, HolderLookup.Provider lookup) {
//		return this.result.copy();
//	}
//
//	@Override
//	public boolean fits(int width, int height) {
//		return false;
//	}
//
//	@Override
//	public ItemStack getResult(HolderLookup.Provider registriesLookup) {
//		return this.result.create();
//	}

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

	public interface RecipeFactory {
		RPGCraftingRecipe create(Optional<RPGItemStackIngredient> upgradedItemStackIngredient, String upgradeType, List<RPGItemStackIngredient> rpgItemStackIngredients, List<RPGIngredient> rpgIngredients, ItemStack result, int level, int tab, String recipeType, boolean showNotification, boolean requiresUnlockAdvancement);
	}

//	public static class Serializer implements RecipeSerializer<RPGCraftingRecipe> {
//
//		public static final Serializer INSTANCE = new Serializer();
//
//		public static final Identifier ID = RPGCrafting.identifier("rpg_crafting_recipe");
//
//		public static final MapCodec<RPGCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(
//				instance -> instance.group(
//						RPGItemStackIngredient.CODEC.optionalFieldOf("upgraded_item_stack_ingredient").forGetter(recipe -> recipe.upgradedItemStackIngredient),
//						Codec.STRING.optionalFieldOf("upgrade_type", "none").forGetter(recipe -> recipe.recipeType),
//						RPGItemStackIngredient.CODEC.listOf().fieldOf("rpg_item_stack_ingredients").forGetter(recipe -> recipe.rpgItemStackIngredients),
//						RPGIngredient.CODEC.listOf().fieldOf("rpg_ingredients").forGetter(recipe -> recipe.rpgIngredients),
//						ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
//						Codec.INT.optionalFieldOf("level", 0).forGetter(recipe -> recipe.level),
//						Codec.INT.optionalFieldOf("tab", 0).forGetter(recipe -> recipe.tab),
//						Codec.STRING.optionalFieldOf("recipe_type", "").forGetter(recipe -> recipe.recipeType),
//						Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(recipe -> recipe.showNotification),
//						Codec.BOOL.optionalFieldOf("requires_unlock_advancement", false).forGetter(recipe -> recipe.requiresUnlockAdvancement)
//				).apply(instance, RPGCraftingRecipe::new)
//		);
//		public static final StreamCodec<RegistryFriendlyByteBuf, RPGCraftingRecipe> PACKET_CODEC = StreamCodec.of(
//				Serializer::write, Serializer::read
//		);
//
//		@Override
//		public MapCodec<RPGCraftingRecipe> codec() {
//			return CODEC;
//		}
//
//		@Override
//		public StreamCodec<RegistryFriendlyByteBuf, RPGCraftingRecipe> streamCodec() {
//			return PACKET_CODEC;
//		}
//
//		private static RPGCraftingRecipe read(RegistryFriendlyByteBuf buf) {
//			Optional<RPGItemStackIngredient> upgradedItemStackIngredient = RPGItemStackIngredient.PACKET_CODEC.apply(ByteBufCodecs::optional).decode(buf);
//			String upgradeType = buf.readUtf();
//			int itemStackIngredientsSize = buf.readInt();
//			List<RPGItemStackIngredient> itemStackIngredients = new ArrayList<>();
//			for (int i = 0; i < itemStackIngredientsSize; i++) {
//				itemStackIngredients.add(RPGItemStackIngredient.PACKET_CODEC.decode(buf));
//			}
//			int rpgIngredientsSize = buf.readInt();
//			List<RPGIngredient> rpgIngredients = new ArrayList<>();
//			for (int i = 0; i < rpgIngredientsSize; i++) {
//				rpgIngredients.add(RPGIngredient.PACKET_CODEC.decode(buf));
//			}
//			ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
//			int level = buf.readInt();
//			int tab = buf.readInt();
//			String recipeType = buf.readUtf();
//			boolean showNotification = buf.readBoolean();
//			boolean requiresUnlockAdvancement = buf.readBoolean();
//			return new RPGCraftingRecipe(upgradedItemStackIngredient, upgradeType, itemStackIngredients, rpgIngredients, result, level, tab, recipeType, showNotification, requiresUnlockAdvancement);
//		}
//
//		private static void write(RegistryFriendlyByteBuf buf, RPGCraftingRecipe recipe) {
//			RPGItemStackIngredient.PACKET_CODEC.apply(ByteBufCodecs::optional).encode(buf, recipe.upgradedItemStackIngredient);
//			buf.writeUtf(recipe.upgradeType);
//			buf.writeInt(recipe.rpgItemStackIngredients.size());
//			for (RPGItemStackIngredient ingredient : recipe.rpgItemStackIngredients) {
//				RPGItemStackIngredient.PACKET_CODEC.encode(buf, ingredient);
//			}
//			buf.writeInt(recipe.rpgIngredients.size());
//			for (RPGIngredient rpgIngredient : recipe.rpgIngredients) {
//				RPGIngredient.PACKET_CODEC.encode(buf, rpgIngredient);
//			}
//			ItemStack.STREAM_CODEC.encode(buf, recipe.result);
//			buf.writeInt(recipe.level);
//			buf.writeInt(recipe.tab);
//			buf.writeUtf(recipe.recipeType);
//			buf.writeBoolean(recipe.showNotification);
//			buf.writeBoolean(recipe.requiresUnlockAdvancement);
//		}
//	}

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
			Optional<UpgradeType> upgradeType
	) {

		public static final Codec<RPGUpgradedItemStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				RPGItemStackIngredient.CODEC.fieldOf("rpg_item_stack_ingredient").forGetter(x -> x.rpgItemStackIngredient),
				UpgradeType.CODEC.optionalFieldOf("upgrade_type").forGetter(x -> x.upgradeType)
		).apply(instance, RPGUpgradedItemStack::new));

		public static final StreamCodec<FriendlyByteBuf, RPGUpgradedItemStack> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, RPGUpgradedItemStack>() {
			public RPGUpgradedItemStack decode(FriendlyByteBuf registryByteBuf) {
				return new RPGUpgradedItemStack(
						RPGItemStackIngredient.STREAM_CODEC.decode(registryByteBuf),
						ByteBufCodecs.fromCodec(UpgradeType.CODEC).apply(ByteBufCodecs::optional).decode(registryByteBuf)
						);
			}

			public void encode(FriendlyByteBuf registryByteBuf, RPGUpgradedItemStack rpgUpgradedItemStack) {
				RPGItemStackIngredient.STREAM_CODEC.encode(registryByteBuf, rpgUpgradedItemStack.rpgItemStackIngredient);
				ByteBufCodecs.fromCodec(UpgradeType.CODEC).apply(ByteBufCodecs::optional).encode(registryByteBuf, rpgUpgradedItemStack.upgradeType);
			}
		};

	}

	public record RPGItemStackIngredient(
			ItemStackTemplate itemStack,
			boolean completeComponentMatch,
			boolean isConsumed
	) {

		public static final StreamCodec<FriendlyByteBuf, RPGItemStackIngredient> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, RPGItemStackIngredient>() {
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

		public static final StreamCodec<FriendlyByteBuf, RPGIngredient> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, RPGIngredient>() {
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
			Identifier tabIdentifier,
			CraftingBenchBlockScreenHandler.RecipeType rpgRecipeType
	) {

		public static final StreamCodec<RegistryFriendlyByteBuf, RPGRecipeCategory> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, RPGRecipeCategory>() {
			public RPGRecipeCategory decode(RegistryFriendlyByteBuf registryByteBuf) {
				return new RPGRecipeCategory(
						Identifier.STREAM_CODEC.decode(registryByteBuf),
						ByteBufCodecs.fromCodec(CraftingBenchBlockScreenHandler.RecipeType.CODEC).decode(registryByteBuf)
				);
			}

			public void encode(RegistryFriendlyByteBuf registryByteBuf, RPGRecipeCategory itemStackIngredient) {
				Identifier.STREAM_CODEC.encode(registryByteBuf, itemStackIngredient.tabIdentifier);
				ByteBufCodecs.fromCodec(CraftingBenchBlockScreenHandler.RecipeType.CODEC).encode(registryByteBuf, itemStackIngredient.rpgRecipeType);
			}
		};

		public static final Codec<RPGRecipeCategory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("tab_identifier").forGetter(recipe -> recipe.tabIdentifier),
				CraftingBenchBlockScreenHandler.RecipeType.CODEC.optionalFieldOf("recipe_type", CraftingBenchBlockScreenHandler.RecipeType.STANDARD).forGetter(x -> x.rpgRecipeType)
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
