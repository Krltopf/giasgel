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

public class ShaftBlock extends AxisPowerBlock {
	private static final MapCodec<ShaftBlock> CODEC = simpleCodec(ShaftBlock::new);
	private static final VoxelShape[] SHAPES = axisShapes(6, 0, 6, 10, 16, 10);

	public ShaftBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<ShaftBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}
}
