package dev.cogworks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AxisPowerBlock extends PowerBlock {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

	protected AxisPowerBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(AXIS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		return onAxisEnd(self.getValue(AXIS), selfPos, otherPos);
	}

	protected static boolean onAxisEnd(Direction.Axis axis, BlockPos self, BlockPos other) {
		BlockPos d = other.subtract(self);
		return d.distManhattan(BlockPos.ZERO) == 1 && Math.abs(d.get(axis)) == 1;
	}

	/**
	 * Builds shapes for X, Y and Z axes from one box described in the Y-axis frame:
	 * a = first perpendicular, b = along the axis, c = second perpendicular.
	 */
	protected static VoxelShape[] axisShapes(double a1, double b1, double c1, double a2, double b2, double c2) {
		return new VoxelShape[] {
				Block.box(b1, a1, c1, b2, a2, c2),
				Block.box(a1, b1, c1, a2, b2, c2),
				Block.box(a1, c1, b1, a2, c2, b2)
		};
	}

	protected static VoxelShape[] combine(VoxelShape[] first, VoxelShape[] second) {
		return new VoxelShape[] {
				net.minecraft.world.phys.shapes.Shapes.or(first[0], second[0]),
				net.minecraft.world.phys.shapes.Shapes.or(first[1], second[1]),
				net.minecraft.world.phys.shapes.Shapes.or(first[2], second[2])
		};
	}
}
