package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Fiori nuovi per riempire i colori che avevano poche piante (grigio, nero, lime, verde, ciano, azzurro, blu)
 * e il giro di fiori di prima. Per ora non nascono nel mondo: dove metterli si decide dopo.
 */
public final class NewFlowers {
	private NewFlowers() {
	}

	/** Fior di luna: di giorno resta chiuso, di notte si apre e il cuore arancione brilla, come l'eyeblossom. */
	public static class MoonbloomBlock extends Flowers.FioreBonemeal {
		public static final BooleanProperty APERTO = BooleanProperty.create("aperto");

		public MoonbloomBlock(Holder<MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
			registerDefaultState(defaultBlockState().setValue(APERTO, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(APERTO);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(APERTO, c.getLevel().isDarkOutside());
		}

		@Override
		protected boolean isRandomlyTicking(BlockState s) {
			return true;
		}

		@Override
		protected void randomTick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
			boolean notte = l.isDarkOutside();
			if (s.getValue(APERTO) != notte) l.setBlockAndUpdate(pos, s.setValue(APERTO, notte));
		}
	}

	/** Lanterna delle anime: cresce sulla sabbia e sulla terra delle anime, e fa un po' di luce. */
	public static class SoulLanternflowerBlock extends Flowers.FioreBonemeal {
		public SoulLanternflowerBlock(Holder<MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter l, BlockPos pos) {
			return s.is(BlockTags.SOUL_FIRE_BASE_BLOCKS) || super.mayPlaceOn(s, l, pos);
		}
	}

	/** Nome, effetto nello stufato sospetto e durata, blocco vanilla da cui prende suoni e comportamento. */
	record Fiore(String nome, Holder<MobEffect> effetto, float secondi, Block base) {
	}

	static final Fiore[] FIORI = {
		// giro di prima
		new Fiore("aloe", MobEffects.REGENERATION, 4, Blocks.ALLIUM),
		new Fiore("crocus", MobEffects.SPEED, 5, Blocks.ALLIUM),
		new Fiore("sea_daffodil", MobEffects.WATER_BREATHING, 6, Blocks.OXEYE_DAISY),
		new Fiore("foxglove", MobEffects.POISON, 6, Blocks.ALLIUM),
		new Fiore("wild_carnation", MobEffects.STRENGTH, 4, Blocks.POPPY),
		new Fiore("columbine", MobEffects.JUMP_BOOST, 5, Blocks.ALLIUM),
		new Fiore("mallow", MobEffects.REGENERATION, 5, Blocks.ALLIUM),
		new Fiore("mullein", MobEffects.FIRE_RESISTANCE, 4, Blocks.ALLIUM),
		new Fiore("thistle", MobEffects.RESISTANCE, 4, Blocks.ALLIUM),
		new Fiore("calendula", MobEffects.SATURATION, 0.35F, Blocks.POPPY),
		// colori che mancavano
		new Fiore("pale_bellflower", MobEffects.SLOW_FALLING, 5, Blocks.ALLIUM),
		new Fiore("pale_lily_of_the_valley", MobEffects.WEAKNESS, 6, Blocks.LILY_OF_THE_VALLEY),
		new Fiore("black_iris", MobEffects.NIGHT_VISION, 5, Blocks.CORNFLOWER),
		new Fiore("black_tulip", MobEffects.BLINDNESS, 4, Blocks.RED_TULIP),
		new Fiore("black_hollyhock", MobEffects.WITHER, 4, Blocks.ALLIUM),
		new Fiore("spurge", MobEffects.NAUSEA, 5, Blocks.ALLIUM),
		new Fiore("bells_of_ireland", MobEffects.LUCK, 8, Blocks.ALLIUM),
		new Fiore("lime_tulip", MobEffects.JUMP_BOOST, 4, Blocks.RED_TULIP),
		new Fiore("green_gladiolus", MobEffects.HASTE, 5, Blocks.ALLIUM),
		new Fiore("green_orchid", MobEffects.SATURATION, 0.35F, Blocks.BLUE_ORCHID),
		new Fiore("morning_glory", MobEffects.SPEED, 4, Blocks.ALLIUM),
		new Fiore("aster", MobEffects.SATURATION, 0.35F, Blocks.OXEYE_DAISY),
		new Fiore("forget_me_not", MobEffects.NIGHT_VISION, 4, Blocks.CORNFLOWER),
		new Fiore("blue_tulip", MobEffects.WATER_BREATHING, 4, Blocks.RED_TULIP),
		new Fiore("borage", MobEffects.REGENERATION, 4, Blocks.CORNFLOWER),
	};

	static void conVaso(String n, Block b) {
		Vegetation.registerWithItem(n, b);
		Vegetation.vaso(n, b);
	}

	public static void register() {
		for (Fiore f : FIORI)
			conVaso(f.nome(), Flowers.registerBlock(f.nome(), new Flowers.FioreBonemeal(f.effetto(), f.secondi(), Flowers.pr(f.nome(), f.base()))));
		conVaso("helenium", Flowers.registerBlock("helenium", new Flowers.FioreBonemeal(MobEffects.FIRE_RESISTANCE, 4, Flowers.pr("helenium", Blocks.ALLIUM))));
		// rosa di Gerico: pianta secca del deserto, sta anche sulla sabbia
		conVaso("rose_of_jericho", Flowers.registerBlock("rose_of_jericho", new Flowers.FioreDeserto(MobEffects.REGENERATION, 6, Flowers.pr("rose_of_jericho", Blocks.DEAD_BUSH))));
		conVaso("moonbloom", Flowers.registerBlock("moonbloom", new MoonbloomBlock(MobEffects.NIGHT_VISION, 6,
			Flowers.pr("moonbloom", Blocks.ALLIUM).lightLevel(s -> s.getValue(MoonbloomBlock.APERTO) ? 5 : 0))));
		conVaso("soul_lanternflower", Flowers.registerBlock("soul_lanternflower", new SoulLanternflowerBlock(MobEffects.FIRE_RESISTANCE, 6,
			Flowers.pr("soul_lanternflower", Blocks.ALLIUM).lightLevel(s -> 7))));
	}
}
