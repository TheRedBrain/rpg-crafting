package com.github.theredbrain.rpgcrafting.registry;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

public class RPGCraftingDataAttachments {
	public static AttachmentType<Boolean> USE_STASH_FOR_CRAFTING;

	public static void init() {
	}

	static {
		USE_STASH_FOR_CRAFTING = AttachmentRegistry.create(RPGCrafting.identifier("use_stash_for_crafting"), builder -> builder
				.persistent(Codec.BOOL)
				.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
		);
	}
}
