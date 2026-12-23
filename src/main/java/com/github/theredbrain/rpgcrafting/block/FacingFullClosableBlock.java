package com.github.theredbrain.rpgcrafting.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

public class FacingFullClosableBlock extends Block implements RPGCraftingCategoryProvider {
	public static final MapCodec<FacingFullClosableBlock> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
							SoundEvent.DIRECT_CODEC.fieldOf("sound_event_open").forGetter(b -> b.soundEventOpen),
							SoundEvent.DIRECT_CODEC.fieldOf("sound_event_open").forGetter(b -> b.soundEventClose),
							propertiesCodec()
					)
					.apply(i, FacingFullClosableBlock::new)
	);

	private final SoundEvent soundEventOpen;
	private final SoundEvent soundEventClose;

	public FacingFullClosableBlock(SoundEvent soundEventOpen, SoundEvent soundEventClose, Properties properties) {
		super(properties);
		this.soundEventOpen = soundEventOpen;
		this.soundEventClose = soundEventClose;
		this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.NORTH).setValue(BlockStateProperties.OPEN, false));
	}

	@Override
	protected MapCodec<FacingFullClosableBlock> codec() {
		return CODEC;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (player.isSecondaryUseActive()) {
			return this.triggerState(state, level, pos);
		}
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}

	private InteractionResult triggerState(BlockState state, final Level level, final BlockPos pos) {
		state = state.cycle(BlockStateProperties.OPEN);

		level.setBlock(pos, state, Block.UPDATE_ALL);
		if (state.getValue(BlockStateProperties.OPEN)) {
			this.playSound(level, state, pos, this.soundEventClose);
		} else {
			this.playSound(level, state, pos, this.soundEventOpen);
		}
		return InteractionResult.SUCCESS;
	}

	private void playSound(final Level level, final BlockState state, final BlockPos blockPos, final SoundEvent event) {
		Vec3i direction = state.getValue(BarrelBlock.FACING).getUnitVec3i();
		double x = blockPos.getX() + 0.5 + direction.getX() / 2.0;
		double y = blockPos.getY() + 0.5 + direction.getY() / 2.0;
		double z = blockPos.getZ() + 0.5 + direction.getZ() / 2.0;
		level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(BlockStateProperties.FACING, rotation.rotate(state.getValue(BlockStateProperties.FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.FACING)));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.FACING, BlockStateProperties.OPEN);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return this.defaultBlockState().setValue(BlockStateProperties.FACING, ctx.getNearestLookingDirection().getOpposite());
	}

	@Override
	public boolean isActive(Level world, BlockState blockState) {
		return blockState.getValue(BlockStateProperties.OPEN);
	}

	@Override
	public void onInteractionWhenInactive(Player player, Level world, BlockState blockState) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(Component.translatable("hud.message.facing_full_closable_block.inactive"), true);
		}
	}
}
