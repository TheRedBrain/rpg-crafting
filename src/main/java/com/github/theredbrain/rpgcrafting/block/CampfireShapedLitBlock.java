package com.github.theredbrain.rpgcrafting.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class CampfireShapedLitBlock extends Block implements RPGCraftingCategoryProvider, SimpleWaterloggedBlock {
	public static final MapCodec<CampfireShapedLitBlock> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
							Codec.BOOL.fieldOf("spawn_particles").forGetter(b -> b.spawnParticles),
							Codec.intRange(0, 1000).fieldOf("fire_damage").forGetter(b -> b.fireDamage),
							TagKey.codec(Registries.BLOCK).fieldOf("smoke_sources").forGetter(b -> b.smokeSources),
							propertiesCodec()
					)
					.apply(i, CampfireShapedLitBlock::new)
	);
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 7.0);
	private final boolean spawnParticles;
	private final int fireDamage;
	private final TagKey<Block> smokeSources;

	public CampfireShapedLitBlock(final boolean spawnParticles, final int fireDamage, final TagKey<Block> smokeSources, final Properties properties) {
		super(properties);
		this.spawnParticles = spawnParticles;
		this.fireDamage = fireDamage;
		this.smokeSources = smokeSources;
		this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(BlockStateProperties.LIT, false).setValue(BlockStateProperties.SIGNAL_FIRE, false).setValue(BlockStateProperties.WATERLOGGED, false));
	}

	@Override
	protected MapCodec<CampfireShapedLitBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.LIT, BlockStateProperties.SIGNAL_FIRE, BlockStateProperties.WATERLOGGED);
	}

	@Override
	protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
		if (state.getValue(BlockStateProperties.LIT) && entity instanceof LivingEntity) {
			entity.hurt(level.damageSources().campfire(), this.fireDamage);
		}

		super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		LevelAccessor level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		return this.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection())
				.setValue(BlockStateProperties.SIGNAL_FIRE, this.isSmokeSource(level.getBlockState(pos.below())))
				.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
	}

	@Override
	protected BlockState updateShape(
			final BlockState state,
			final LevelReader level,
			final ScheduledTickAccess ticks,
			final BlockPos pos,
			final Direction directionToNeighbour,
			final BlockPos neighbourPos,
			final BlockState neighbourState,
			final RandomSource random
	) {
		if (state.getValue(BlockStateProperties.WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		return directionToNeighbour == Direction.DOWN
				? state.setValue(BlockStateProperties.SIGNAL_FIRE, this.isSmokeSource(neighbourState))
				: super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	private boolean isSmokeSource(final BlockState blockState) {
		return blockState.is(this.smokeSources);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {

		if (state.getValue(BlockStateProperties.LIT)) {
			if (random.nextInt(10) == 0) {
				level.playLocalSound(
						pos.getX() + 0.5,
						pos.getY() + 0.5,
						pos.getZ() + 0.5,
						SoundEvents.CAMPFIRE_CRACKLE,
						SoundSource.BLOCKS,
						0.5F + random.nextFloat(),
						random.nextFloat() * 0.7F + 0.6F,
						false
				);
			}

			if (this.spawnParticles && random.nextInt(5) == 0) {
				for (int i = 0; i < random.nextInt(1) + 1; i++) {
					level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, random.nextFloat() / 2.0F, 5.0E-5, random.nextFloat() / 2.0F);
				}
			}

			if (random.nextFloat() < 0.11F) {
				for (int i = 0; i < random.nextInt(2) + 2; i++) {
					makeParticles(level, pos, state.getValue(BlockStateProperties.SIGNAL_FIRE), false);
				}
			}
		}
	}

	public static void dowse(final @Nullable Entity source, final LevelAccessor level, final BlockPos pos, final BlockState state) {
		if (level.isClientSide()) {
			for (int j = 0; j < 20; j++) {
				makeParticles((Level)level, pos, state.getValue(BlockStateProperties.SIGNAL_FIRE), true);
			}
		}

		level.gameEvent(source, GameEvent.BLOCK_CHANGE, pos);
	}

	@Override
	public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		if (!state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.is(Fluids.WATER)) {
			boolean isLit = state.getValue(BlockStateProperties.LIT);
			if (isLit) {
				if (!level.isClientSide()) {
					level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
				}

				dowse(null, level, pos, state);
			}

			level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, true).setValue(BlockStateProperties.LIT, false), 3);
			level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
			return true;
		} else {
			return false;
		}
	}

	public static void makeParticles(final Level level, final BlockPos pos, final boolean isSignalFire, final boolean smoking) {
		RandomSource random = level.getRandom();
		SimpleParticleType smokeParticle = isSignalFire ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
		level.addAlwaysVisibleParticle(
				smokeParticle,
				true,
				pos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
				pos.getY() + random.nextDouble() + random.nextDouble(),
				pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
				0.0,
				0.07,
				0.0
		);
		if (smoking) {
			level.addParticle(
					ParticleTypes.SMOKE,
					pos.getX() + 0.5 + random.nextDouble() / 4.0 * (random.nextBoolean() ? 1 : -1),
					pos.getY() + 0.4,
					pos.getZ() + 0.5 + random.nextDouble() / 4.0 * (random.nextBoolean() ? 1 : -1),
					0.0,
					0.005,
					0.0
			);
		}
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}

	@Override
	public boolean isActive(Level world, BlockState blockState) {
		return blockState.getValue(BlockStateProperties.LIT);
	}
}
