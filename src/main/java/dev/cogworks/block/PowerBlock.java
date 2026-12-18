package dev.cogworks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base of the power network. Every power block stores its current power in the POWER
 * property (0 to 31) and polls its linked neighbours a few times a second.
 * A block's power is max(own source output, strongest linked neighbour - 1).
 */
public abstract class PowerBlock extends Block {
	public static final int MAX_POWER = 31;
	public static final IntegerProperty POWER = IntegerProperty.create("power", 0, MAX_POWER);
	protected static final int POLL_TICKS = 4;

	protected PowerBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(POWER, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(POWER);
	}

	/** Does this block geometrically reach the other block? Both sides must agree for a link. */
	public abstract boolean canLink(BlockState self, BlockPos selfPos, BlockState other, BlockPos otherPos);

	public boolean flowsTo(BlockState self, BlockPos selfPos, BlockPos otherPos) {
		return true;
	}

	public boolean acceptsFrom(BlockState self, BlockPos selfPos, BlockPos otherPos) {
		return true;
	}

	/** Consumers return false so they never pass power on. */
	public boolean relays() {
		return true;
	}

	protected int sourcePower(ServerLevel level, BlockPos pos, BlockState state) {
		return 0;
	}

	protected boolean isBlocked(ServerLevel level, BlockPos pos, BlockState state) {
		return false;
	}

	/** If above 0, power falls by 1 only with a 1 in N chance per poll (used by the flywheel). */
	protected int fallChance() {
		return 0;
	}

	protected BlockState afterTick(BlockState state) {
		return state;
	}

	public static boolean linked(BlockState a, BlockPos aPos, BlockState b, BlockPos bPos) {
		return a.getBlock() instanceof PowerBlock pa && b.getBlock() instanceof PowerBlock pb
				&& pa.canLink(a, aPos, b, bPos) && pb.canLink(b, bPos, a, aPos);
	}

	private int computeTarget(ServerLevel level, BlockPos pos, BlockState state) {
		if (isBlocked(level, pos, state)) {
			return 0;
		}
		int best = sourcePower(level, pos, state);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					int dist = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
					if (dist == 0 || dist == 3) {
						continue;
					}
					BlockPos otherPos = pos.offset(dx, dy, dz);
					BlockState other = level.getBlockState(otherPos);
					if (!(other.getBlock() instanceof PowerBlock op) || !op.relays()) {
						continue;
					}
					if (!linked(state, pos, other, otherPos)) {
						continue;
					}
					if (!op.flowsTo(other, otherPos, pos) || !acceptsFrom(state, pos, otherPos)) {
						continue;
					}
					best = Math.max(best, other.getValue(POWER) - 1);
				}
			}
		}
		return Math.max(best, 0);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!oldState.is(this) && level instanceof ServerLevel serverLevel) {
			serverLevel.scheduleTick(pos, this, 1);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int current = state.getValue(POWER);
		int target = computeTarget(level, pos, state);
		int next = target;
		if (target < current && fallChance() > 0) {
			next = random.nextInt(fallChance()) == 0 ? current - 1 : current;
		}
		BlockState updated = afterTick(state);
		if (next != current) {
			updated = updated.setValue(POWER, next);
		}
		if (updated != state) {
			level.setBlock(pos, updated, Block.UPDATE_ALL);
		}
		level.scheduleTick(pos, this, POLL_TICKS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.block();
	}

	protected static boolean isFaceNeighbour(BlockPos self, BlockPos other) {
		return self.distManhattan(other) == 1;
	}
}
