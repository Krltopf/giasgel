package dev.cogworks;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Cogworks implements ModInitializer {
	public static final String MOD_ID = "cogworks";

	@Override
	public void onInitialize() {
		ModBlocks.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
