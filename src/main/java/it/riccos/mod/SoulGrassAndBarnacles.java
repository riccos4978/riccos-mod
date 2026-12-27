package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Erba delle anime (bassa e alta, come l'erba secca) nel bosco delle anime, e balani sugli scogli delle coste. */
public final class SoulGrassAndBarnacles {
	private SoulGrassAndBarnacles() {
	}

	static boolean suoloAnime(BlockState s) {
		return s.is(Blocks.SOUL_SOIL) || s.is(Blocks.SOUL_SAND);
	}

	static Block BASSA, ALTA;

	/** Erba delle anime: la bassa con la farina d'ossa diventa alta, l'alta ne fa spuntare di basse intorno. */
	public static class ErbaAnime extends VegetationBlock implements BonemealableBlock {
		final boolean alta;
		final VoxelShape forma;

		public ErbaAnime(boolean alta, Properties p) {
			super(p);
			this.alta = alta;
			this.forma = alta ? Block.box(2, 0, 2, 14, 15, 14) : Block.box(2, 0, 2, 14, 12, 14);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return suoloAnime(s);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
			return forma.move(s.getOffset(p));
		}

		@Override
		public boolean isValidBonemealTarget(LevelReader l, BlockPos p, BlockState s, BonemealSource src) {
			return true;
		}

		@Override
		public boolean isBonemealSuccess(net.minecraft.world.level.Level l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			return true;
		}

		@Override
		public void performBonemeal(ServerLevel l, RandomSource r, BlockPos p, BlockState s, BonemealSource src) {
			if (!alta) { l.setBlock(p, ALTA.defaultBlockState(), 3); return; }
			for (int i = 0; i < 8; i++) {
				BlockPos q = p.offset(r.nextInt(5) - 2, r.nextInt(3) - 1, r.nextInt(5) - 2);
				if (l.isEmptyBlock(q) && suoloAnime(l.getBlockState(q.below()))) l.setBlock(q, BASSA.defaultBlockState(), 3);
			}
		}
	}

	public static final IntegerProperty VARIANTE = IntegerProperty.create("variante", 0, 3);

	/** Balani: si attaccano su ogni lato come il lichene, anche sott'acqua; quattro disegni a caso. */
	public static class Balani extends GlowLichenBlock {
		public Balani(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(VARIANTE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(VARIANTE);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = super.getStateForPlacement(c);
			if (s == null) return null;
			BlockState prima = c.getLevel().getBlockState(c.getClickedPos());
			return prima.is(this) ? s.setValue(VARIANTE, prima.getValue(VARIANTE)) : s.setValue(VARIANTE, SmallPiles.variantOf(c.getClickedPos()) % 4);
		}
	}

	static void registerWithItem(String n, Block b) {
		Flowers.registerItem(n, new BlockItem(b, Flowers.ip(n).useBlockDescriptionPrefix()));
	}

	public static void register() {
		BASSA = Flowers.registerBlock("soul_grass", new ErbaAnime(false, Flowers.pr("soul_grass", Blocks.SHORT_DRY_GRASS).lightLevel(s -> 1)));
		ALTA = Flowers.registerBlock("tall_soul_grass", new ErbaAnime(true, Flowers.pr("tall_soul_grass", Blocks.TALL_DRY_GRASS).lightLevel(s -> 2)));
		registerWithItem("soul_grass", BASSA);
		registerWithItem("tall_soul_grass", ALTA);
		Block balani = Flowers.registerBlock("barnacles", new Balani(Flowers.pr("barnacles", Blocks.GLOW_LICHEN).lightLevel(s -> 0)));
		registerWithItem("barnacles", balani);

		// erba delle anime nel bosco delle anime: più bassa che alta
		Nature2.feature("spirit_grass", (l, r, o) -> {
			boolean fatto = false;
			for (int i = 0; i < 40; i++) {
				BlockPos p = o.offset(r.nextInt(13) - 6, r.nextInt(7) - 3, r.nextInt(13) - 6);
				if (!l.isEmptyBlock(p) || !suoloAnime(l.getBlockState(p.below()))) continue;
				l.setBlock(p, (r.nextInt(3) == 0 ? ALTA : BASSA).defaultBlockState(), 2);
				fatto = true;
			}
			return fatto;
		});
		// balani sugli scogli, intorno al livello del mare: di lato e sotto la roccia, anche in acqua
		Nature2.feature("barnacles", (l, r, o) -> {
			boolean fatto = false;
			int mare = l.getSeaLevel();
			for (int i = 0; i < 64; i++) {
				BlockPos p = new BlockPos(o.getX() + r.nextInt(15) - 7, mare - 4 + r.nextInt(7), o.getZ() + r.nextInt(15) - 7);
				BlockState qui = l.getBlockState(p);
				boolean acqua = qui.is(Blocks.WATER) && qui.getFluidState().isSource();
				if (!qui.isAir() && !acqua) continue;
				for (Direction d : Direction.values()) {
					if (d == Direction.DOWN) continue;   // non sul fondo: solo pareti e soffitti
					if (!l.getBlockState(p.relative(d)).is(BlockTags.BASE_STONE_OVERWORLD)) continue;
					l.setBlock(p, balani.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(d), true)
						.setValue(BlockStateProperties.WATERLOGGED, acqua).setValue(VARIANTE, r.nextInt(4)), 2);
					fatto = true;
					break;
				}
			}
			return fatto;
		});
		NewTrees.addTo("barnacles", net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.STONY_SHORE,
			net.minecraft.world.level.biome.Biomes.BEACH, net.minecraft.world.level.biome.Biomes.SNOWY_BEACH));
	}
}
