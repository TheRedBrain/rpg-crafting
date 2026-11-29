package com.github.theredbrain.rpgcrafting.network.packet;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateCraftingBenchScreenHandlerSelectedRecipePacket(int newSelectedRecipe) implements CustomPacketPayload {
	public static final Type<UpdateCraftingBenchScreenHandlerSelectedRecipePacket> PACKET_ID = new Type<>(RPGCrafting.identifier("update_crafting_bench_screen_handler_selected_recipe"));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpdateCraftingBenchScreenHandlerSelectedRecipePacket> PACKET_CODEC = StreamCodec.ofMember(UpdateCraftingBenchScreenHandlerSelectedRecipePacket::write, UpdateCraftingBenchScreenHandlerSelectedRecipePacket::new);

	public UpdateCraftingBenchScreenHandlerSelectedRecipePacket(RegistryFriendlyByteBuf registryByteBuf) {
		this(registryByteBuf.readInt());
	}

	private void write(RegistryFriendlyByteBuf registryByteBuf) {
		registryByteBuf.writeInt(newSelectedRecipe);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return PACKET_ID;
	}
}
