package it.riccos.mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Tronchi cavi per tutti i legni vanilla, salice e carbonizzato. */
public final class TroncoCavo {
	/** nome del tronco cavo -> tronco di base da cui copiare le proprietà */
	public static final String[][] TIPI = {
		{"oak_log", "minecraft:oak_log"}, {"spruce_log", "minecraft:spruce_log"}, {"birch_log", "minecraft:birch_log"},
		{"jungle_log", "minecraft:jungle_log"}, {"acacia_log", "minecraft:acacia_log"}, {"dark_oak_log", "minecraft:dark_oak_log"},
		{"mangrove_log", "minecraft:mangrove_log"}, {"cherry_log", "minecraft:cherry_log"}, {"pale_oak_log", "minecraft:pale_oak_log"},
		{"crimson_stem", "minecraft:crimson_stem"}, {"warped_stem", "minecraft:warped_stem"}, {"bamboo_block", "minecraft:bamboo_block"},
		{"willow_log", "riccos:willow_log"}, {"baobab_log", "riccos:baobab_log"}, {"palm_log", "riccos:palm_log"}, {"olive_log", "riccos:olive_log"}, {"jacaranda_log", "riccos:jacaranda_log"}, {"beech_log", "riccos:beech_log"}, {"palo_verde_log", "riccos:palo_verde_log"}, {"spirit_log", "riccos:spirit_log"}, {"void_log", "riccos:void_log"}, {"poplar_log", "minecraft:poplar_log"}};
	public static BlockEntityType<TroncoCavoBlockEntity> BE;
	private static final List<Item> TAB = new ArrayList<>();

	private TroncoCavo() {
	}

	private static Block blocco(String nome, String base, Set<Block> tutti) {
		Identifier i = Identifier.fromNamespaceAndPath("riccos", nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, new TroncoCavoBlock(BlockBehaviour.Properties
			.ofFullCopy(BuiltInRegistries.BLOCK.getValue(Identifier.parse(base))).noOcclusion()
			.lightLevel(s -> s.getValue(TroncoCavoBlock.LIGHT_LEVEL)).setId(ResourceKey.create(Registries.BLOCK, i))));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, i,
			new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		tutti.add(b);
		return b;
	}

	public static void registra() {
		Set<Block> tutti = new HashSet<>();
		for (String[] t : TIPI) {
			blocco("hollow_" + t[0], t[1], tutti);
			blocco("stripped_hollow_" + t[0], t[1].replace(":", ":stripped_"), tutti);
		}
		blocco("hollow_charcoal_log", "riccos:charcoal_log", tutti);
		BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("riccos", "tronco_cavo"),
			new BlockEntityType<>(TroncoCavoBlockEntity::new, tutti));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}
