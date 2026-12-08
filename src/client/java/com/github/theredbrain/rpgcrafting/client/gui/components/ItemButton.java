package com.github.theredbrain.rpgcrafting.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ItemButton extends Button {

	private Optional<ItemStackTemplate> itemStack;

	ItemButton(int x, int y, int width, int height, Optional<ItemStackTemplate> itemStack, OnPress onPress) {
		super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
		this.itemStack = itemStack;
	}

	public static Builder builder(Optional<ItemStackTemplate> itemStack, OnPress onPress) {
		return new Builder(itemStack, onPress);
	}

	public void setItemStack(Optional<ItemStackTemplate> itemStack) {
		this.itemStack = itemStack;
	}

	@Override
	protected void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {

		this.extractDefaultSprite(graphics);

		int i = this.getX() + this.getWidth() / 2 - 8;
		int j = this.getY() + this.getHeight() / 2 - 8;
		if (this.itemStack.isPresent()) {
			graphics.item(this.itemStack.get().create(), i, j);
		}
	}

	@Environment(EnvType.CLIENT)
	public static class Builder {
		private final Optional<ItemStackTemplate> itemStack;
		private final OnPress onPress;
		@Nullable
		private Tooltip tooltip;
		private int x;
		private int y;
		private int width = 150;
		private int height = 20;

		public Builder(Optional<ItemStackTemplate> itemStack, OnPress onPress) {
			this.itemStack = itemStack;
			this.onPress = onPress;
		}

		public Builder position(int x, int y) {
			this.x = x;
			this.y = y;
			return this;
		}

		public Builder width(int width) {
			this.width = width;
			return this;
		}

		public Builder size(int width, int height) {
			this.width = width;
			this.height = height;
			return this;
		}

		public Builder dimensions(int x, int y, int width, int height) {
			return this.position(x, y).size(width, height);
		}

		public ItemButton build() {
			ItemButton itemButton = new ItemButton(this.x, this.y, this.width, this.height, this.itemStack, this.onPress);
			itemButton.setTooltip(this.tooltip);
			return itemButton;
		}
	}
}
