package it.riccos.mod;

import net.fabricmc.api.ModInitializer;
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

public class RiccosMod implements ModInitializer {
	public static final String MOD_ID = "riccos";

	public static Block CANDELABRO;

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		Identifier cid = id("candelabro");
		CANDELABRO = Registry.register(BuiltInRegistries.BLOCK, cid,
			new CandelabroBlock(BlockBehaviour.Properties.of()
				.setId(ResourceKey.create(Registries.BLOCK, cid))
				.strength(1.0f)
				.sound(SoundType.METAL)
				.noOcclusion()
				.lightLevel(s -> s.getValue(CandelabroBlock.LIT) ? 12 : 0)));
		Item item = Registry.register(BuiltInRegistries.ITEM, cid,
			new BlockItem(CANDELABRO, new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, cid))
				.useBlockDescriptionPrefix()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> e.accept(item));
	}
}
