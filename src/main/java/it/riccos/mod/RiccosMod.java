package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class RiccosMod implements ModInitializer {
	public static final String MOD_ID = "riccos";

	public static Block CANDELABRO;

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		String[] nomi = {"candelabro", "candelabro_white", "candelabro_light_gray", "candelabro_gray", "candelabro_black",
			"candelabro_brown", "candelabro_red", "candelabro_orange", "candelabro_yellow", "candelabro_lime", "candelabro_green",
			"candelabro_cyan", "candelabro_light_blue", "candelabro_blue", "candelabro_purple", "candelabro_magenta", "candelabro_pink"};
		List<Item> items = new ArrayList<>();
		for (String nome : nomi) {
			Identifier cid = id(nome);
			Block block = Registry.register(BuiltInRegistries.BLOCK, cid,
				new CandelabroBlock(BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, cid))
					.strength(1.0f)
					.noOcclusion()
					.lightLevel(s -> s.getValue(CandelabroBlock.LIT) ? 12 : 0)));
			if (nome.equals("candelabro")) CANDELABRO = block;
			items.add(Registry.register(BuiltInRegistries.ITEM, cid,
				new BlockItem(block, new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, cid))
					.useBlockDescriptionPrefix())));
		}
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> items.forEach(out::accept));
	}
}
