package dev.cogworks.block;

import com.mojang.serialization.MapCodec;

public class LargeGearBlock extends GearBlock {
	private static final MapCodec<LargeGearBlock> CODEC = simpleCodec(LargeGearBlock::new);

	public LargeGearBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<LargeGearBlock> codec() {
		return CODEC;
	}

	@Override
	public boolean isLarge() {
		return true;
	}
}
