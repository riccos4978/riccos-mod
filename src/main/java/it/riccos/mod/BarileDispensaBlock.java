package it.riccos.mod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Barile da dispensa unico: la texture in cima mostra la categoria con più oggetti dentro. */
public class BarileDispensaBlock extends BarrelBlock {
	/** 0 = vuoto; poi l'ordine di CATEGORIE (1..14). */
	public static final String[] CATEGORIE = {"mele", "carote", "patate", "barbabietole", "bacche", "mirtilli", "pesci",
		"merluzzo", "salmone", "pesce_palla", "tropicali_arancioni", "carbone", "polvere_da_sparo", "girasole"};
	public static final IntegerProperty CONTENUTO = IntegerProperty.create("contenuto", 0, CATEGORIE.length);
	private static final int PESCI = 7, MERLUZZO = 8, TROPICALI = 11;

	public BarileDispensaBlock(Properties p) {
		super(p);
		registerDefaultState(defaultBlockState().setValue(CONTENUTO, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(CONTENUTO);
	}

	private static int categoria(Item i) {
		if (i == Items.APPLE) return 1;
		if (i == Items.CARROT) return 2;
		if (i == Items.POTATO) return 3;
		if (i == Items.BEETROOT) return 4;
		if (i == Items.SWEET_BERRIES) return 5;
		if (BuiltInRegistries.ITEM.getKey(i).equals(Identifier.fromNamespaceAndPath("riccos", "mirtilli"))) return 6;
		if (i == Items.COD) return 8;
		if (i == Items.SALMON) return 9;
		if (i == Items.PUFFERFISH) return 10;
		if (i == Items.TROPICAL_FISH) return 11;
		if (i == Items.COAL || i == Items.CHARCOAL) return 12;
		if (i == Items.GUNPOWDER) return 13;
		if (i == Items.SUNFLOWER) return 14;
		return 0;
	}

	/** Categoria con più oggetti (a parità vince la prima); più tipi di pesce insieme = "pesci". */
	public static int calcola(Container c) {
		int[] n = new int[CATEGORIE.length + 1];
		for (int s = 0; s < c.getContainerSize(); s++) {
			ItemStack st = c.getItem(s);
			if (!st.isEmpty()) n[categoria(st.getItem())] += st.getCount();
		}
		int tipiPesce = 0, pesce = 0;
		for (int k = MERLUZZO; k <= TROPICALI; k++) if (n[k] > 0) { tipiPesce++; pesce += n[k]; }
		if (tipiPesce >= 2) {
			for (int k = MERLUZZO; k <= TROPICALI; k++) n[k] = 0;
			n[PESCI] = pesce;
		}
		int best = 0;
		for (int k = 1; k < n.length; k++) if (n[k] > n[best]) best = k;
		return n[best] > 0 ? best : 0;
	}
}
