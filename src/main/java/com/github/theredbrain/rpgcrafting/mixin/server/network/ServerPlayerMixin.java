package com.github.theredbrain.rpgcrafting.mixin.server.network;

import com.github.theredbrain.rpgcrafting.entity.player.DuckPlayerMixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

	@Inject(method = "restoreFrom", at = @At("TAIL"))
	public void rpgcrafting$restoreFrom(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
		((DuckPlayerMixin) this).rpgcrafting$setStashContainer(((DuckPlayerMixin) oldPlayer).rpgcrafting$getStashContainer());
	}
}
