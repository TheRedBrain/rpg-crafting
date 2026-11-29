package com.github.theredbrain.rpgcrafting.mixin.entity.attribute;

import com.github.theredbrain.rpgcrafting.RPGCrafting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Attributes.class)
public class EntityAttributesMixin {
	static {
		RPGCrafting.HAND_CRAFTING_LEVEL = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, RPGCrafting.identifier("generic.hand_crafting_level"), new RangedAttribute("attribute.name.generic.hand_crafting_level", 0.0, -64.0, 64.0).setSyncable(true));
		RPGCrafting.CRAFTING_TAB_1_LEVEL = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, RPGCrafting.identifier("generic.crafting_tab_1_level"), new RangedAttribute("attribute.name.generic.crafting_tab_1_level", 0.0, -64.0, 64.0).setSyncable(true));
		RPGCrafting.CRAFTING_TAB_2_LEVEL = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, RPGCrafting.identifier("generic.crafting_tab_2_level"), new RangedAttribute("attribute.name.generic.crafting_tab_1_level", 0.0, -64.0, 64.0).setSyncable(true));
		RPGCrafting.CRAFTING_TAB_3_LEVEL = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, RPGCrafting.identifier("generic.crafting_tab_3_level"), new RangedAttribute("attribute.name.generic.crafting_tab_1_level", 0.0, -64.0, 64.0).setSyncable(true));
		RPGCrafting.CRAFTING_TAB_4_LEVEL = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, RPGCrafting.identifier("generic.crafting_tab_4_level"), new RangedAttribute("attribute.name.generic.crafting_tab_1_level", 0.0, -64.0, 64.0).setSyncable(true));
	}
}
