package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;

/** Mattoni per i set che non li hanno, set di dripstone e fango rosso. */
public final class Stones {
	static final String[][] MATTONI = {
		{"granite", "polished_granite"}, {"diorite", "polished_diorite"}, {"andesite", "polished_andesite"}, {"dripstone", "dripstone_block"},
		{"sandstone", "cut_sandstone"}, {"red_sandstone", "cut_red_sandstone"}, {"basalt", "smooth_basalt"}};

	static final String[] COLORI = Colori.SCHEDA;
	static final String[] LEGNI = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "crimson", "warped"};

	static final String[] PILASTRI = {"stone", "granite", "diorite", "andesite", "deepslate", "tuff", "dripstone", "blackstone", "sandstone", "red_sandstone",
		"end_stone", "prismarine", "cinnabar", "sulfur", "mud", "ferruginous_mud"};
	static final String[] BASI_PILASTRI = {"stone", "polished_granite", "polished_diorite", "polished_andesite", "polished_deepslate", "polished_tuff", "dripstone_block",
		"polished_blackstone", "cut_sandstone", "cut_red_sandstone", "end_stone", "prismarine", "polished_cinnabar", "polished_sulfur", "packed_mud", "packed_mud"};

	/** Pilastro con capitello: il blocco più in alto di una colonna ha il capitello, quelli sotto sono fusto dritto. */
	public static class Pilastro extends RotatedPillarBlock {
		public static final net.minecraft.world.level.block.state.properties.BooleanProperty CAPITELLO =
			net.minecraft.world.level.block.state.properties.BooleanProperty.create("capitello");

		public Pilastro(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(CAPITELLO, true));
		}

		@Override
		protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(CAPITELLO);
		}

		private net.minecraft.world.level.block.state.BlockState compute(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.state.BlockState sopra) {
			boolean continua = sopra.is(this) && sopra.getValue(AXIS) == net.minecraft.core.Direction.Axis.Y;
			return s.setValue(CAPITELLO, s.getValue(AXIS) == net.minecraft.core.Direction.Axis.Y && !continua);
		}

		@Override
		public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
			net.minecraft.world.level.block.state.BlockState s = super.getStateForPlacement(c);
			return s == null ? null : compute(s, c.getLevel().getBlockState(c.getClickedPos().above()));
		}

		@Override
		protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.LevelReader level,
				net.minecraft.world.level.ScheduledTickAccess t, BlockPos pos, net.minecraft.core.Direction dir, BlockPos nPos,
				net.minecraft.world.level.block.state.BlockState n, net.minecraft.util.RandomSource r) {
			return dir == net.minecraft.core.Direction.UP ? compute(s, n) : s;
		}
	}

	private Stones() {
	}

	private static Block v(String n) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(n));
	}

	private static void set(String brick, String pieno, Block base) {
		Block b = Mud.registerBlock(pieno, Block::new, base);
		Mud.registerBlock(brick + "_stairs", p -> new StairBlock(b.defaultBlockState(), p) {}, base);
		Mud.registerBlock(brick + "_slab", SlabBlock::new, base);
		Mud.registerBlock(brick + "_wall", WallBlock::new, base);
	}

	public static void register() {
		for (String[] m : MATTONI) set(m[0] + "_brick", m[0] + "_bricks", v(m[1]));
		// dripstone: scale, lastre e muretti del blocco
		Block dr = Blocks.DRIPSTONE_BLOCK;
		Mud.registerBlock("dripstone_stairs", p -> new StairBlock(dr.defaultBlockState(), p) {}, dr);
		Mud.registerBlock("dripstone_slab", SlabBlock::new, dr);
		Mud.registerBlock("dripstone_wall", WallBlock::new, dr);
		// da Missing Blocks (MIT, LegendStudios)
		set("dark_prismarine_brick", "dark_prismarine_bricks", Blocks.DARK_PRISMARINE);
		set("polished_dark_prismarine", "polished_dark_prismarine", Blocks.DARK_PRISMARINE);
		set("smooth_dark_prismarine", "smooth_dark_prismarine", Blocks.DARK_PRISMARINE);
		set("polished_dripstone", "polished_dripstone", Blocks.DRIPSTONE_BLOCK);
		set("polished_packed_mud", "polished_packed_mud", Blocks.PACKED_MUD);
		Mud.registerBlock("chiseled_mud_bricks", Block::new, Blocks.MUD_BRICKS);
		// pietre cesellate con le facce dei mob (come i cesellati vanilla: 2 lastre una sopra l'altra)
		Mud.registerBlock("chiseled_end_stone_bricks", Block::new, Blocks.END_STONE_BRICKS);
		Mud.registerBlock("chiseled_polished_andesite", Block::new, Blocks.POLISHED_ANDESITE);
		Mud.registerBlock("chiseled_polished_diorite", Block::new, Blocks.POLISHED_DIORITE);
		Mud.registerBlock("chiseled_polished_granite", Block::new, Blocks.POLISHED_GRANITE);
		Mud.registerBlock("chiseled_prismarine_bricks", Block::new, Blocks.PRISMARINE_BRICKS);
		Mud.registerBlock("chiseled_purpur_block", Block::new, Blocks.PURPUR_BLOCK);
		Mud.registerBlock("chiseled_red_nether_bricks", Block::new, Blocks.RED_NETHER_BRICKS);
		// seconda serie di cesellate (il prismarino scuro è di Rogue Hallow's Stone Redone, CC BY 3.0)
		Mud.registerBlock("chiseled_polished_basalt", Block::new, Blocks.POLISHED_BASALT);
		Mud.registerBlock("chiseled_dripstone", Block::new, Blocks.DRIPSTONE_BLOCK);
		Mud.registerBlock("chiseled_smooth_stone", Block::new, Blocks.SMOOTH_STONE);
		Mud.registerBlock("chiseled_amber", Block::new, Blocks.RESIN_BRICKS);
		Mud.registerBlock("chiseled_olivine", Block::new, Blocks.GRANITE);
		Mud.registerBlock("chiseled_jade", Block::new, Blocks.CALCITE);
		Mud.registerBlock("chiseled_salt", Block::new, Blocks.CALCITE);
		Mud.registerBlock("chiseled_dark_prismarine", Block::new, Blocks.DARK_PRISMARINE);
		Mud.registerBlock("chiseled_calcite", Block::new, Blocks.CALCITE);
		Mud.registerBlock("chiseled_porphyry", Block::new, Blocks.GRANITE);
		Mud.registerBlock("chiseled_lapis", Block::new, Blocks.LAPIS_BLOCK);
		Mud.registerBlock("chiseled_bricks", Block::new, Blocks.BRICKS);
		Mud.registerBlock("chiseled_amethyst", Block::new, Blocks.AMETHYST_BLOCK);
		Mud.registerBlock("chiseled_ferruginous_mud_bricks", Block::new, Blocks.MUD_BRICKS);
		set("terracotta_shingle", "terracotta_shingles", Blocks.TERRACOTTA);
		for (String c : COLORI) set(c + "_terracotta_shingle", c + "_terracotta_shingles", Colori.blocco(c, "_terracotta"));
		for (String w : LEGNI) Mud.registerBlock("carved_" + w, Block::new, v(w + "_planks"));
		Mud.registerBlock("carved_bamboo", Block::new, Blocks.BAMBOO_PLANKS);
		Mud.registerBlock("carved_poplar", Block::new, v("poplar_planks"));
		Mud.registerBlock("carved_willow", Block::new, Blocks.OAK_PLANKS);
		Mud.registerBlock("carved_baobab", Block::new, Blocks.OAK_PLANKS);
		Mud.registerBlock("carved_palm", Block::new, Blocks.OAK_PLANKS);
		Mud.registerBlock("carved_olive", Block::new, Blocks.OAK_PLANKS);
		for (String w : new String[] {"jacaranda", "beech", "palo_verde", "spirit", "void"}) Mud.registerBlock("carved_" + w, Block::new, Blocks.OAK_PLANKS);
		Mud.registerBlock("carved_charcoal", Block::new, Blocks.OAK_PLANKS);
		for (int i = 0; i < PILASTRI.length; i++) {
			String n = PILASTRI[i];
			boolean cap = n.equals("sandstone") || n.equals("blackstone");
			Mud.registerBlock(n + "_pillar", cap ? Pilastro::new : RotatedPillarBlock::new, v(BASI_PILASTRI[i]));
		}
		// funghi a mensola sui tronchi
		Mud.registerBlock("fungo_mensola_betulla", p -> new ShelfFungus(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		Mud.registerBlock("fungo_mensola", p -> new ShelfFungus(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		// fango rosso
		Mud.registerBlock("packed_ferruginous_mud", Block::new, Blocks.PACKED_MUD);
		set("ferruginous_mud_brick", "ferruginous_mud_bricks", Blocks.MUD_BRICKS);

	}
}
