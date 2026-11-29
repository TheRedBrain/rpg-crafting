package com.github.theredbrain.rpgcrafting.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CauldronShapedCraftingTabProviderBlock extends AbstractCraftingTabProviderBlock {
	public static final MapCodec<CauldronShapedCraftingTabProviderBlock> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(Codec.INT.fieldOf("openedTab").forGetter((block) -> {
			return block.openedTab;
		}), propertiesCodec()).apply(instance, CauldronShapedCraftingTabProviderBlock::new);
	});
	private static final VoxelShape RAYCAST_SHAPE = box(2.0, 4.0, 2.0, 14.0, 16.0, 14.0);
	protected static final VoxelShape OUTLINE_SHAPE = Shapes.join(
			Shapes.block(),
			Shapes.or(
					box(0.0, 0.0, 4.0, 16.0, 3.0, 12.0),
					box(4.0, 0.0, 0.0, 12.0, 3.0, 16.0),
					box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
					RAYCAST_SHAPE
			),
			BooleanOp.ONLY_FIRST
	);

	public CauldronShapedCraftingTabProviderBlock(int openedTab, Properties settings) {
		super(openedTab, settings);
	}

	@Override
	protected MapCodec<CauldronShapedCraftingTabProviderBlock> codec() {
		return CODEC;
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return OUTLINE_SHAPE;
	}

	@Override
	protected VoxelShape getInteractionShape(BlockState state, BlockGetter world, BlockPos pos) {
		return RAYCAST_SHAPE;
	}
}
