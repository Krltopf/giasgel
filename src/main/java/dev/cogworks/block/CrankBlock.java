package dev.cogworks.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Right-click to power the attached block for about 6 seconds. */
public class CrankBlock extends PowerBlock {
	private static final MapCodec<CrankBlock> CODEC = simpleCodec(CrankBlock::new);
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 30);
	private static final VoxelShape[] SHAPES = {
			Block.box(0, 6, 6, 16, 10, 10), Block.box(6, 0, 6, 10, 16, 10), Block.box(6, 6, 0, 10, 10, 16)
	};

	public CrankBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(CHARGE, 0));
	}

	@Override
	protected MapCodec<CrankBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, CHARGE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getClickedFace());
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		return otherPos.equals(selfPos.relative(self.getValue(FACING).getOpposite()));
	}

	@Override
	protected int sourcePower(ServerLevel level, BlockPos pos, BlockState state) {
		return state.getValue(CHARGE) > 0 ? 24 : 0;
	}

	@Override
	protected BlockState afterTick(BlockState state) {
		int charge = state.getValue(CHARGE);
		return charge > 0 ? state.setValue(CHARGE, charge - 1) : state;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(CHARGE, 30), Block.UPDATE_ALL);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(FACING).getAxis().ordinal()];
	}
}
