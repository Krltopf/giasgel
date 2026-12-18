package dev.cogworks;

import dev.cogworks.block.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final List<BlockItem> ITEMS = new ArrayList<>();

	public static final Block HAND_CRANK = register("hand_crank", CrankBlock::new, props(SoundType.WOOD));
	public static final Block SHAFT = register("shaft", ShaftBlock::new, props(SoundType.METAL));
	public static final Block COGWHEEL = register("cogwheel", GearBlock::new, props(SoundType.WOOD));
	public static final Block LARGE_COGWHEEL = register("large_cogwheel", LargeGearBlock::new, props(SoundType.WOOD));
	public static final Block GEARBOX = register("gearbox", GearboxBlock::new, props(SoundType.METAL));
	public static final Block CLUTCH = register("clutch", ClutchBlock::new, props(SoundType.METAL));
	public static final Block ONE_WAY_COUPLER = register("one_way_coupler", OneWayBlock::new, props(SoundType.METAL));
	public static final Block WATER_WHEEL = register("water_wheel", WaterWheelBlock::new, props(SoundType.WOOD));
	public static final Block WINDMILL = register("windmill", WindmillBlock::new, props(SoundType.WOOD));
	public static final Block FLYWHEEL = register("flywheel", FlywheelBlock::new, props(SoundType.METAL));
	public static final Block POWER_LAMP = register("power_lamp", LampBlock::new,
			BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.GLASS)
					.lightLevel(s -> Math.min(15, (s.getValue(PowerBlock.POWER) + 1) / 2)));

	private static BlockBehaviour.Properties props(SoundType sound) {
		return BlockBehaviour.Properties.of().strength(2.0f).sound(sound).noOcclusion();
	}

	private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		Identifier id = Cogworks.id(name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		T block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
		BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		ITEMS.add(item);
		return block;
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
			for (BlockItem item : ITEMS) {
				entries.accept(item);
			}
		});
	}
}
