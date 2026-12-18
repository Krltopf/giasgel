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

/** Consumer. Glows brighter the more power it receives and passes nothing on. */
public class LampBlock extends PowerBlock {
	private static final MapCodec<LampBlock> CODEC = simpleCodec(LampBlock::new);

	public LampBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<LampBlock> codec() {
		return CODEC;
	}

	@Override
	public boolean relays() {
		return false;
	}

	@Override
	public boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos) {
		return isFaceNeighbour(selfPos, otherPos);
	}
}
