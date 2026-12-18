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

/** Small cogwheel. Meshes with small cogwheels beside it and large cogwheels diagonally. */
public class GearBlock extends AxisPowerBlock {
	private static final MapCodec<GearBlock> CODEC = simpleCodec(GearBlock::new);
	private static final VoxelShape[] SHAPES = combine(axisShapes(6, 0, 6, 10, 16, 10), axisShapes(1, 6, 1, 15, 10, 15));

	public GearBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends GearBlock> codec() {
		return CODEC;
	}

	public boolean isLarge() {
		return false;
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		Direction.Axis axis = self.getValue(AXIS);
		if (onAxisEnd(axis, selfPos, otherPos)) {
			return true;
		}
		if (!(other.getBlock() instanceof GearBlock otherGear) || other.getValue(AXIS) != axis) {
			return false;
		}
		BlockPos d = otherPos.subtract(selfPos);
		if (d.get(axis) != 0) {
			return false;
		}
		int dist = d.distManhattan(BlockPos.ZERO);
		if (dist == 1) {
			return otherGear.isLarge() == isLarge();
		}
		return dist == 2 && otherGear.isLarge() != isLarge();
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
