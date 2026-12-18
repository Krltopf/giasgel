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

/** Fixed rotation-speed source: spinning water wheel next to flowing water. */
public class WaterWheelBlock extends AxisPowerBlock {
	private static final MapCodec<WaterWheelBlock> CODEC = simpleCodec(WaterWheelBlock::new);
	private static final VoxelShape[] SHAPES = combine(axisShapes(6, 0, 6, 10, 16, 10), axisShapes(0, 4, 0, 16, 12, 16));

	public WaterWheelBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<WaterWheelBlock> codec() {
		return CODEC;
	}

	@Override
	protected int sourcePower(ServerLevel level, BlockPos pos, BlockState state) {
		Direction.Axis axis = state.getValue(AXIS);
		int flowing = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dy == 0 && dz == 0) {
						continue;
					}
					BlockPos p = pos.offset(dx, dy, dz);
					if (p.subtract(pos).get(axis) != 0) {
						continue;
					}
					FluidState fluid = level.getFluidState(p);
					if (fluid.is(FluidTags.WATER) && !fluid.isSource()) {
						flowing++;
					}
				}
			}
		}
		return Math.min(MAX_POWER, flowing * 8);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
