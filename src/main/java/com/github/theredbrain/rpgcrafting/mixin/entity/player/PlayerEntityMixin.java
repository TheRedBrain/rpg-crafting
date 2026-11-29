package com.github.theredbrain.rpgcrafting.mixin.entity.player;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.config.ServerConfig;
import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import com.github.theredbrain.rpgcrafting.entity.player.PlayerHelper;
import com.github.theredbrain.rpgcrafting.inventory.StashInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity implements DuckPlayerEntityMixin {

	@Shadow
	public abstract ItemStack getItemBySlot(EquipmentSlot slot);

	@Unique
	private static final EntityDataAccessor<Boolean> USE_STASH_FOR_CRAFTING = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);

	@Unique
	protected StashInventory stashInventory = new StashInventory(34, ((Player) (Object) this));

	protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
		super(entityType, world);
	}

	@Inject(method = "defineSynchedData", at = @At("RETURN"))
	protected void rpgcrafting$initDataTracker(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(USE_STASH_FOR_CRAFTING, true);

	}

	@Inject(method = "dropEquipment", at = @At("TAIL"))
	protected void rpgcrafting$dropInventory(CallbackInfo ci) {
		ServerConfig serverConfig = RPGCrafting.SERVER_CONFIG;
		if (!serverConfig.keep_stash_inventory_on_death.get()) {
			if (serverConfig.clear_stash_inventory_on_death.get()) {
				this.stashInventory.clearContent();
			} else {
				this.stashInventory.dropAll();
			}
		}

	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	public void rpgcrafting$readCustomDataFromNbt(CompoundTag nbt, CallbackInfo ci) {

		if (nbt.contains("stash_items", Tag.TAG_LIST)) {
			this.stashInventory.readNbtList(nbt.getList("stash_items", Tag.TAG_COMPOUND), this.registryAccess());
		}

		if (nbt.contains("use_stash_for_crafting", Tag.TAG_BYTE)) {
			this.rpgcrafting$setUseStashForCrafting(nbt.getBoolean("use_stash_for_crafting"));
		}
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	public void rpgcrafting$writeCustomDataToNbt(CompoundTag nbt, CallbackInfo ci) {

		nbt.put("stash_items", this.stashInventory.toNbtList(this.registryAccess()));

		nbt.putBoolean("use_stash_for_crafting", this.rpgcrafting$useStashForCrafting());
	}

	@Inject(method = "tick", at = @At("TAIL"))
	public void staminaattributes$tick(CallbackInfo ci) {
		if (!this.level().isClientSide()) {
			this.getAttributes().addTransientAttributeModifiers(PlayerHelper.getNaturalAttributeModifiers());
		}
	}

	@Override
	public boolean rpgcrafting$useStashForCrafting() {
		return this.entityData.get(USE_STASH_FOR_CRAFTING);
	}

	@Override
	public void rpgcrafting$setUseStashForCrafting(boolean useStashForCrafting) {
		this.entityData.set(USE_STASH_FOR_CRAFTING, useStashForCrafting);
	}

	@Override
	public StashInventory rpgcrafting$getStashInventory() {
		return this.stashInventory;
	}

	@Override
	public void rpgcrafting$setStashInventory(StashInventory stashInventory) {
		this.stashInventory = stashInventory;
	}

	@Override
	public int rpgcrafting$getHandCraftingLevel() {
		return (int) this.getAttributeValue(RPGCrafting.HAND_CRAFTING_LEVEL);
	}

	@Override
	public int rpgcrafting$getCraftingTab1Level() {
		return (int) this.getAttributeValue(RPGCrafting.CRAFTING_TAB_1_LEVEL);
	}

	@Override
	public int rpgcrafting$getCraftingTab2Level() {
		return (int) this.getAttributeValue(RPGCrafting.CRAFTING_TAB_2_LEVEL);
	}

	@Override
	public int rpgcrafting$getCraftingTab3Level() {
		return (int) this.getAttributeValue(RPGCrafting.CRAFTING_TAB_3_LEVEL);
	}

	@Override
	public int rpgcrafting$getCraftingTab4Level() {
		return (int) this.getAttributeValue(RPGCrafting.CRAFTING_TAB_4_LEVEL);
	}

}
