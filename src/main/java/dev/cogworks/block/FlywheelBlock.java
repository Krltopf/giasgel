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

/** Keeps spinning for a few seconds after its input stops. */
public class FlywheelBlock extends AxisPowerBlock {
	private static final MapCodec<FlywheelBlock> CODEC = simpleCodec(FlywheelBlock::new);
	private static final VoxelShape[] SHAPES = combine(axisShapes(6, 0, 6, 10, 16, 10), axisShapes(0, 5, 0, 16, 11, 16));

	public FlywheelBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<FlywheelBlock> codec() {
		return CODEC;
	}

	@Override
	protected int fallChance() {
		return 5;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
