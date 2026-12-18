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

/** Junction block: links to every face neighbour. */
public class GearboxBlock extends PowerBlock {
	private static final MapCodec<GearboxBlock> CODEC = simpleCodec(GearboxBlock::new);

	public GearboxBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<GearboxBlock> codec() {
		return CODEC;
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		return isFaceNeighbour(selfPos, otherPos);
	}
}
