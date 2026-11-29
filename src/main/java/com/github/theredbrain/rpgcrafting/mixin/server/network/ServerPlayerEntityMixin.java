package com.github.theredbrain.rpgcrafting.mixin.server.network;

import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerEntityMixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerEntityMixin {

	@Inject(method = "restoreFrom", at = @At("TAIL"))
	public void rpgcrafting$copyFrom(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
		((DuckPlayerEntityMixin) this).rpgcrafting$setStashInventory(((DuckPlayerEntityMixin) oldPlayer).rpgcrafting$getStashInventory());
	}
}
