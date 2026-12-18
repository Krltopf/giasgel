package dev.cogworks.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cuts the line while it receives a redstone signal. */
public class ClutchBlock extends AxisPowerBlock {
	private static final MapCodec<ClutchBlock> CODEC = simpleCodec(ClutchBlock::new);
	private static final VoxelShape[] SHAPES = combine(axisShapes(6, 0, 6, 10, 16, 10), axisShapes(4, 5, 4, 12, 11, 12));

	public ClutchBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<ClutchBlock> codec() {
		return CODEC;
	}

	@Override
	protected boolean isBlocked(ServerLevel level, BlockPos pos, BlockState state) {
		return level.hasNeighborSignal(pos);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
