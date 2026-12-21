package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.*;

/** Mattoni per i set che non li hanno, set di dripstone e fango rosso. */
public final class Pietre {
	static final String[][] MATTONI = {
		{"granite", "polished_granite"}, {"diorite", "polished_diorite"}, {"andesite", "polished_andesite"}, {"dripstone", "dripstone_block"},
		{"sandstone", "cut_sandstone"}, {"red_sandstone", "cut_red_sandstone"}, {"basalt", "smooth_basalt"}};

	static final String[] COLORI = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
		"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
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

		private net.minecraft.world.level.block.state.BlockState calcola(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.state.BlockState sopra) {
			boolean continua = sopra.is(this) && sopra.getValue(AXIS) == net.minecraft.core.Direction.Axis.Y;
			return s.setValue(CAPITELLO, s.getValue(AXIS) == net.minecraft.core.Direction.Axis.Y && !continua);
		}

		@Override
		public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
			net.minecraft.world.level.block.state.BlockState s = super.getStateForPlacement(c);
			return s == null ? null : calcola(s, c.getLevel().getBlockState(c.getClickedPos().above()));
		}

		@Override
		protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.LevelReader level,
				net.minecraft.world.level.ScheduledTickAccess t, BlockPos pos, net.minecraft.core.Direction dir, BlockPos nPos,
				net.minecraft.world.level.block.state.BlockState n, net.minecraft.util.RandomSource r) {
			return dir == net.minecraft.core.Direction.UP ? calcola(s, n) : s;
		}
	}

	private Pietre() {
	}

	private static Block v(String n) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(n));
	}

	private static void set(String brick, String pieno, Block base) {
		Block b = Fango.blocco(pieno, Block::new, base);
		Fango.blocco(brick + "_stairs", p -> new StairBlock(b.defaultBlockState(), p) {}, base);
		Fango.blocco(brick + "_slab", SlabBlock::new, base);
		Fango.blocco(brick + "_wall", WallBlock::new, base);
	}

	public static void registra() {
		for (String[] m : MATTONI) set(m[0] + "_brick", m[0] + "_bricks", v(m[1]));
		// dripstone: scale, lastre e muretti del blocco
		Block dr = Blocks.DRIPSTONE_BLOCK;
		Fango.blocco("dripstone_stairs", p -> new StairBlock(dr.defaultBlockState(), p) {}, dr);
		Fango.blocco("dripstone_slab", SlabBlock::new, dr);
		Fango.blocco("dripstone_wall", WallBlock::new, dr);
		// da Missing Blocks (MIT, LegendStudios)
		set("dark_prismarine_brick", "dark_prismarine_bricks", Blocks.DARK_PRISMARINE);
		set("polished_dark_prismarine", "polished_dark_prismarine", Blocks.DARK_PRISMARINE);
		set("smooth_dark_prismarine", "smooth_dark_prismarine", Blocks.DARK_PRISMARINE);
		set("polished_dripstone", "polished_dripstone", Blocks.DRIPSTONE_BLOCK);
		set("polished_packed_mud", "polished_packed_mud", Blocks.PACKED_MUD);
		Fango.blocco("chiseled_mud_bricks", Block::new, Blocks.MUD_BRICKS);
		set("terracotta_shingle", "terracotta_shingles", Blocks.TERRACOTTA);
		for (String c : COLORI) set(c + "_terracotta_shingle", c + "_terracotta_shingles", v(c + "_terracotta"));
		for (String w : LEGNI) Fango.blocco("carved_" + w, Block::new, v(w + "_planks"));
		Fango.blocco("carved_bamboo", Block::new, Blocks.BAMBOO_PLANKS);
		Fango.blocco("carved_poplar", Block::new, v("poplar_planks"));
		Fango.blocco("carved_willow", Block::new, Blocks.OAK_PLANKS);
		Fango.blocco("carved_baobab", Block::new, Blocks.OAK_PLANKS);
		Fango.blocco("carved_palm", Block::new, Blocks.OAK_PLANKS);
		Fango.blocco("carved_charcoal", Block::new, Blocks.OAK_PLANKS);
		for (int i = 0; i < PILASTRI.length; i++) {
			String n = PILASTRI[i];
			boolean cap = n.equals("sandstone") || n.equals("blackstone");
			Fango.blocco(n + "_pillar", cap ? Pilastro::new : RotatedPillarBlock::new, v(BASI_PILASTRI[i]));
		}
		// funghi a mensola sui tronchi
		Fango.blocco("fungo_mensola_betulla", p -> new FungoMensola(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		Fango.blocco("fungo_mensola", p -> new FungoMensola(p.noOcclusion().instabreak()), Blocks.BROWN_MUSHROOM_BLOCK);
		// fango rosso
		Fango.blocco("packed_ferruginous_mud", Block::new, Blocks.PACKED_MUD);
		set("ferruginous_mud_brick", "ferruginous_mud_bricks", Blocks.MUD_BRICKS);

	}
}
