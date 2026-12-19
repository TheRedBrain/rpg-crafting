package com.github.theredbrain.rpgcrafting.mixin.entity;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.github.theredbrain.rpgcrafting.registry.RPGCraftingAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

	@Inject(method = "createLivingAttributes", at = @At("RETURN"))
	private static void rpgcrafting$createLivingAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
		cir.getReturnValue()
				.add(RPGCraftingAttributes.HAND_CRAFTING_LEVEL)
				.add(RPGCraftingAttributes.CRAFTING_TAB_1_LEVEL)
				.add(RPGCraftingAttributes.CRAFTING_TAB_2_LEVEL)
				.add(RPGCraftingAttributes.CRAFTING_TAB_3_LEVEL)
				.add(RPGCraftingAttributes.CRAFTING_TAB_4_LEVEL)
		;
	}
}
