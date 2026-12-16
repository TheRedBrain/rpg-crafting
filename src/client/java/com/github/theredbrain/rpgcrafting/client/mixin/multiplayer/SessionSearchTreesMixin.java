package com.github.theredbrain.rpgcrafting.client.mixin.multiplayer;

import com.github.theredbrain.rpgcrafting.client.multiplayer.DuckSessionSearchTreesMixin;
import com.github.theredbrain.rpgcrafting.data.VisibleRPGCraftingRecipe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Environment(EnvType.CLIENT)
@Mixin(SessionSearchTrees.class)
public abstract class SessionSearchTreesMixin implements DuckSessionSearchTreesMixin {

	@Shadow
	protected abstract void register(SessionSearchTrees.Key location, Runnable updater);

	@Unique
	private static final SessionSearchTrees.Key VISIBLE_RPG_CRAFTING_RECIPES = new SessionSearchTrees.Key();

	@Unique
	private CompletableFuture<SearchTree<VisibleRPGCraftingRecipe>> visibleRPGCraftingRecipeSearch = CompletableFuture.completedFuture(SearchTree.empty());

	@Override
	public void rpgcrafting$updateVisibleRPGCraftingRecipes(final List<VisibleRPGCraftingRecipe> recipes, final Level level) {
		this.register(
				VISIBLE_RPG_CRAFTING_RECIPES,
				() -> {
					CompletableFuture<?> previous = this.visibleRPGCraftingRecipeSearch;
					this.visibleRPGCraftingRecipeSearch = CompletableFuture.supplyAsync(
							() -> new FullTextSearchTree<>(
									visibleRPGCraftingRecipe -> rpgcrafting$getRecipeName(visibleRPGCraftingRecipe).stream()
											.map(l -> ChatFormatting.stripFormatting(l.getString()).trim())
											.filter(s -> !s.isEmpty()),
									visibleRPGCraftingRecipe -> Optional.of(visibleRPGCraftingRecipe.recipeIdentifier()).<Identifier>map(ResourceKey::identifier).stream(),
									recipes
							),
							Util.backgroundExecutor()
					);
					previous.cancel(true);
				}
		);
	}

	@Unique
	private static List<Component> rpgcrafting$getRecipeName(VisibleRPGCraftingRecipe visibleRPGCraftingRecipe) {
		ArrayList<Component> list = new ArrayList<>();
		Identifier recipeIdentifier = visibleRPGCraftingRecipe.recipeIdentifier().identifier();

		list.add(Component.translatable("recipe." + recipeIdentifier.getNamespace() + "." + recipeIdentifier.getPath().replace("/", ".") + ".display_name"));

		String craftingResultDescriptionString = "recipe." + recipeIdentifier.getNamespace() + "." + recipeIdentifier.getPath().replace("/", ".") + ".description";
		MutableComponent newCraftingResultDescription = Component.translatable(craftingResultDescriptionString);
		if (!newCraftingResultDescription.getString().equals(craftingResultDescriptionString)) {
			list.add(newCraftingResultDescription);
		}
		return list;
	}

	@Override
	public SearchTree<VisibleRPGCraftingRecipe> rpgcrafting$getVisibleRPGCraftingRecipeSearchTree() {
		return this.visibleRPGCraftingRecipeSearch.join();
	}

}
