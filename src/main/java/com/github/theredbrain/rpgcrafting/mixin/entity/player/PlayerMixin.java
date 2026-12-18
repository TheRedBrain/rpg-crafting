package com.github.theredbrain.rpgcrafting.mixin.entity.player;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.config.ServerConfig;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerMixin;
import com.github.theredbrain.rpgcrafting.entity.player.PlayerHelper;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingConfigs;
import com.github.theredbrain.rpgcrafting.world.inventory.StashContainer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements DuckPlayerMixin {

	@Unique
	protected StashContainer stashContainer = new StashContainer(54, ((Player) (Object) this));

	protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(method = "dropEquipment", at = @At("TAIL"))
	protected void rpgcrafting$dropEquipment(CallbackInfo ci) {
		ServerConfig serverConfig = RPGCraftingConfigs.SERVER_CONFIG;
		if (!serverConfig.keep_stash_inventory_on_death.get()) {
			if (serverConfig.clear_stash_inventory_on_death.get()) {
				this.stashContainer.clearContent();
			} else {
				this.stashContainer.dropAll();
			}
		}

	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	public void rpgcrafting$readAdditionalSaveData(ValueInput input, CallbackInfo ci) {

		this.stashContainer.readData(input.listOrEmpty("stash_items", ItemStackWithSlot.CODEC));

	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	public void rpgcrafting$addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {

		this.stashContainer.writeData(output.list("stash_items", ItemStackWithSlot.CODEC));

	}

	@Inject(method = "tick", at = @At("TAIL"))
	public void rpgcrafting$tick(CallbackInfo ci) {
		if (!this.level().isClientSide()) {
			this.getAttributes().addTransientAttributeModifiers(PlayerHelper.getNaturalAttributeModifiers());
		}
	}

	@Override
	public StashContainer rpgcrafting$getStashContainer() {
		return this.stashContainer;
	}

	@Override
	public void rpgcrafting$setStashContainer(StashContainer stashContainer) {
		this.stashContainer = stashContainer;
	}

	@Override
	public int rpgcrafting$getHandCraftingLevel() {
		return (int) this.getAttributeValue(RPGCrafting.HAND_CRAFTING_LEVEL);
	}

}
