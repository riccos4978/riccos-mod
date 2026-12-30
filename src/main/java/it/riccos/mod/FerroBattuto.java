package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * Set in ferro battuto: inferriata a lance, porta ad arco, botola, blocco, cancello ad arco, staccionata a riccioli,
 * più il lingotto e la pepita. Il lingotto si fa cuocendo il ferro; lanterne e catena vanilla si fanno solo con questo.
 * Porta, botola e cancello si aprono a mano (come quelli di rame).
 */
public final class FerroBattuto {
	private FerroBattuto() {
	}

	static final List<Item> TAB = new ArrayList<>();
	static final List<Item> INGREDIENTI = new ArrayList<>();
	/** il cancello vuole un tipo di legno: questo ha i suoni del set di rame, che si apre a mano */
	static final WoodType FERRO = new WoodType("riccos_wrought_iron", BlockSetType.COPPER);

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Names.id(n)));
	}

	static Block blocco(String n, Function<BlockBehaviour.Properties, Block> f, Block da) {
		ResourceKey<Block> k = ResourceKey.create(Registries.BLOCK, Names.id(n));
		return Registry.register(BuiltInRegistries.BLOCK, k, f.apply(BlockBehaviour.Properties.ofFullCopy(da).setId(k)));
	}

	static Block conOggetto(String n, Function<BlockBehaviour.Properties, Block> f, Block da) {
		Block b = blocco(n, f, da);
		TAB.add(Registry.register(BuiltInRegistries.ITEM, Names.id(n), new BlockItem(b, ip(n).useBlockDescriptionPrefix())));
		return b;
	}

	public static void register() {
		for (String n : new String[] {"wrought_iron_ingot", "wrought_iron_nugget"})
			INGREDIENTI.add(Registry.register(BuiltInRegistries.ITEM, Names.id(n), new Item(ip(n))));
		conOggetto("wrought_iron_block", Block::new, Blocks.IRON_BLOCK);
		conOggetto("wrought_iron_bars", p -> new IronBarsBlock(p) {}, Blocks.IRON_BARS);
		Block porta = blocco("wrought_iron_door", p -> new DoorBlock(BlockSetType.COPPER, p) {}, Blocks.IRON_DOOR);
		TAB.add(Registry.register(BuiltInRegistries.ITEM, Names.id("wrought_iron_door"), new DoubleHighBlockItem(porta, ip("wrought_iron_door").useBlockDescriptionPrefix())));
		conOggetto("wrought_iron_trapdoor", p -> new TrapDoorBlock(BlockSetType.COPPER, p) {}, Blocks.IRON_TRAPDOOR);
		conOggetto("wrought_iron_fence", FenceBlock::new, Blocks.IRON_BARS);
		conOggetto("wrought_iron_fence_gate", p -> new FenceGateBlock(FERRO, p), Blocks.IRON_BARS);
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.BUILDING_BLOCKS)
			.register(out -> TAB.forEach(out::accept));
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.INGREDIENTS)
			.register(out -> INGREDIENTI.forEach(out::accept));
	}
}
