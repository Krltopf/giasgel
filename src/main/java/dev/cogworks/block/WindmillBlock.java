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

/** Power source that needs open sky. Output grows with height. */
public class WindmillBlock extends AxisPowerBlock {
	private static final MapCodec<WindmillBlock> CODEC = simpleCodec(WindmillBlock::new);
	private static final VoxelShape[] SHAPES = combine(axisShapes(6, 0, 6, 10, 16, 10), axisShapes(0, 6, 0, 16, 10, 16));

	public WindmillBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<WindmillBlock> codec() {
		return CODEC;
	}

	@Override
	protected int sourcePower(ServerLevel level, BlockPos pos, BlockState state) {
		if (!level.canSeeSky(pos)) {
			return 0;
		}
		return Math.max(0, Math.min(MAX_POWER, (pos.getY() - 40) / 2));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
