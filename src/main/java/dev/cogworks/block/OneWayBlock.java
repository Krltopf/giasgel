package dev.cogworks.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Power only flows from the back to the front (the direction it was placed facing). */
public class OneWayBlock extends PowerBlock {
	private static final MapCodec<OneWayBlock> CODEC = simpleCodec(OneWayBlock::new);
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	private static final VoxelShape[] SHAPES = {
			Block.box(0, 6, 6, 16, 10, 10), Block.box(6, 0, 6, 10, 16, 10), Block.box(6, 6, 0, 10, 10, 16)
	};

	public OneWayBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
	}

	@Override
	protected MapCodec<OneWayBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		Direction f = self.getValue(FACING);
		return otherPos.equals(selfPos.relative(f)) || otherPos.equals(selfPos.relative(f.getOpposite()));
	}

	@Override
	public boolean flowsTo(BlockState self, BlockPos selfPos, BlockPos otherPos) {
		return otherPos.equals(selfPos.relative(self.getValue(FACING)));
	}

	@Override
	public boolean acceptsFrom(BlockState self, BlockPos selfPos, BlockPos otherPos) {
		return otherPos.equals(selfPos.relative(self.getValue(FACING).getOpposite()));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(FACING).getAxis().ordinal()];
	}
}
