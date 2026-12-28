package it.riccos.mod;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Apicoltura: il favo si mangia e lascia la cera; la cera fa quello che faceva il favo (candele, rame, cartelli).
 * Il miele si fa al banco (3 favi + barattolo, le 3 cere restano nella griglia). Arnie in tutti i legni.
 */
public final class Api {
	private Api() {
	}

	/** Tutti i legni tranne la quercia (l'arnia di quercia è quella vanilla). */
	public static final String[] LEGNI = {"spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo",
		"crimson", "warped", "poplar", "willow", "baobab", "palm", "olive", "jacaranda", "beech", "palo_verde", "spirit", "void"};

	public static Item CERA;
	public static final java.util.List<Block> ARNIE = new java.util.ArrayList<>();

	static Identifier id(String n) {
		return Names.id(n);
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static Item reg(String n, Item i) {
		return Registry.register(BuiltInRegistries.ITEM, id(n), i);
	}

	static FoodProperties cibo(int fame, float sat) {
		return new FoodProperties.Builder().nutrition(fame).saturationModifier(sat).build();
	}

	public static void register() {
		// la cera prende il posto del favo: HoneycombItem, così incera il rame e i cartelli
		CERA = reg("wax", new HoneycombItem(ip("wax")));
		Block blocco = Registry.register(BuiltInRegistries.BLOCK, id("wax_block"),
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.HONEYCOMB_BLOCK).setId(ResourceKey.create(Registries.BLOCK, id("wax_block")))));
		reg("wax_block", new BlockItem(blocco, ip("wax_block").useBlockDescriptionPrefix()));

		// il favo si mangia in fretta come le alghe secche (2 di fame) e lascia una cera
		net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(Items.HONEYCOMB, b -> b
			.set(DataComponents.FOOD, cibo(2, 0.1f))
			.set(DataComponents.CONSUMABLE, Consumables.DRIED_KELP)
			.set(DataComponents.USE_REMAINDER, new UseRemainder(new ItemStackTemplate(CERA)))));

		// favo caramellato (favo + zucchero): anche lui lascia la cera
		reg("caramelized_honeycomb", new Item(ip("caramelized_honeycomb").food(cibo(4, 0.3f), Consumables.DEFAULT_FOOD).usingConvertsTo(CERA)));
		// impasto dolce (favo + farina + uovo), in forno diventa la brioche al miele
		reg("sweet_dough", new Item(ip("sweet_dough")));
		reg("honey_brioche", new Item(ip("honey_brioche").food(cibo(6, 0.6f), Consumables.DEFAULT_FOOD)));

		// arnie negli altri legni: stesse api e stesso miele dell'arnia vanilla
		java.util.Set<BlockState> stati = new java.util.HashSet<>();
		for (String l : LEGNI) {
			String n = l + "_beehive";
			Block a = Registry.register(BuiltInRegistries.BLOCK, id(n),
				new BeehiveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEEHIVE).setId(ResourceKey.create(Registries.BLOCK, id(n)))));
			reg(n, new BlockItem(a, ip(n).useBlockDescriptionPrefix()
				.component(DataComponents.BEES, net.minecraft.world.item.component.Bees.EMPTY)
				.component(DataComponents.BLOCK_STATE, net.minecraft.world.item.component.BlockItemStateProperties.EMPTY)));
			((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) net.minecraft.world.level.block.entity.BlockEntityTypes.BEEHIVE).addValidBlock(a);
			stati.addAll(a.getStateDefinition().getPossibleStates());
			ARNIE.add(a);
		}
		// le api cercano casa fra i punti d'interesse del tag bee_home: ci aggiungo questo (vedi tag)
		ResourceKey<net.minecraft.world.entity.ai.village.poi.PoiType> poi = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id("beehive"));
		var ph = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, poi, new net.minecraft.world.entity.ai.village.poi.PoiType(java.util.Set.copyOf(stati), 0, 1));
		net.minecraft.world.entity.ai.village.poi.PoiTypes.registerBlockStates(ph, java.util.Set.copyOf(stati));
	}

	/** Le 3 cere che restano nel banco quando fai il miele (3 favi + barattolo vuoto). */
	public static void cereDelMiele(net.minecraft.world.item.crafting.CraftingInput in, net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> resti) {
		int favi = 0, barattoli = 0, altro = 0;
		Item vuoto = Honey.vuoto();
		for (int i = 0; i < in.size(); i++) {
			var s = in.getItem(i);
			if (s.isEmpty()) continue;
			if (s.is(Items.HONEYCOMB)) favi++;
			else if (s.is(vuoto)) barattoli++;
			else altro++;
		}
		if (favi != 3 || barattoli != 1 || altro != 0) return;
		for (int i = 0; i < in.size() && i < resti.size(); i++)
			if (in.getItem(i).is(Items.HONEYCOMB)) resti.set(i, new net.minecraft.world.item.ItemStack(CERA));
	}
}
