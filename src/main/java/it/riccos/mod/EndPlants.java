package it.riccos.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Piante dell'End: erba del vuoto, muschio stellato, campanula, occhio del vuoto, liane del vuoto e lichene della pietra. */
public final class EndPlants {
	private EndPlants() {
	}

	static Block NYLIUM() {
		return BuiltInRegistries.BLOCK.getValue(Flowers.id("void_nylium"));
	}

	static boolean suoloEnd(BlockState s) {
		return s.is(NYLIUM()) || s.is(Blocks.END_STONE);
	}

	/** Erba del vuoto: ciuffo basso; con la farina d'ossa ne spuntano altri intorno sul nylium. */
	public static class Erba extends VegetationBlock implements BonemealableBlock {
		static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 13, 14);

		public Erba(Properties p) {
			super(p);
		}


		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return suoloEnd(s);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
			return FORMA.move(s.getOffset(p));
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
			for (int i = 0; i < 8; i++) {
				BlockPos q = p.offset(r.nextInt(5) - 2, r.nextInt(3) - 1, r.nextInt(5) - 2);
				if (l.isEmptyBlock(q) && suoloEnd(l.getBlockState(q.below()))) l.setBlock(q, defaultBlockState(), 3);
			}
		}
	}

	/** Fiore dell'End: come i fiori della mod (farina d'ossa = ne cade un altro), ma sta su nylium e pietra dell'End. */
	public static class Fiore extends Flowers.FioreBonemeal {
		public Fiore(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> eff, float sec, Properties p) {
			super(eff, sec, p);
		}

		@Override
		protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) {
			return suoloEnd(s) || super.mayPlaceOn(s, g, p);
		}
	}

	static Block TESTA, CORPO;
	static final VoxelShape FORMA_TESTA = Block.box(4, 9, 4, 12, 16, 12);
	static final VoxelShape FORMA_CORPO = Block.box(1, 0, 1, 15, 16, 15);

	/** Punta della liana: cresce verso il basso, come i rampicanti piangenti. */
	public static class LianaTesta extends GrowingPlantHeadBlock {
		public LianaTesta(Properties p) {
			super(p, Direction.DOWN, FORMA_TESTA, false, 0.1);
		}


		@Override
		protected int getBlocksToGrowWhenBonemealed(RandomSource r) {
			return 1 + r.nextInt(2);
		}

		/** Lucciole viola: scintille che salgono piano attorno alla punta delle liane, più spesso di notte. */
		@Override
		public void animateTick(BlockState s, net.minecraft.world.level.Level l, BlockPos p, RandomSource r) {
			if (r.nextInt(l.isDarkOutside() ? 6 : 14) != 0) return;
			l.addParticle(net.minecraft.core.particles.ParticleTypes.WITCH, p.getX() + 0.5 + (r.nextDouble() - 0.5) * 2.5,
				p.getY() - r.nextDouble() * 1.5, p.getZ() + 0.5 + (r.nextDouble() - 0.5) * 2.5, 0, 0.02, 0);
		}

		@Override
		protected boolean canGrowInto(BlockState s) {
			return s.isAir();
		}

		@Override
		protected Block getBodyBlock() {
			return CORPO;
		}
	}

	public static class LianaCorpo extends GrowingPlantBodyBlock {
		public LianaCorpo(Properties p) {
			super(p, Direction.DOWN, FORMA_CORPO, false);
		}


		@Override
		protected GrowingPlantHeadBlock getHeadBlock() {
			return (GrowingPlantHeadBlock) TESTA;
		}
	}

	static void registerWithItem(String n, Block b) {
		Flowers.registerItem(n, new BlockItem(b, Flowers.ip(n).useBlockDescriptionPrefix()));
	}

	public static void register() {
		Block erba = Flowers.registerBlock("void_grass", new Erba(Flowers.pr("void_grass", Blocks.SHORT_GRASS)));
		registerWithItem("void_grass", erba);
		Block muschio = Flowers.registerBlock("starry_moss_carpet", new CarpetBlock(Flowers.pr("starry_moss_carpet", Blocks.MOSS_CARPET)));
		registerWithItem("starry_moss_carpet", muschio);
		Block bloccoMuschio = Flowers.registerBlock("starry_moss_block", new Block(Flowers.pr("starry_moss_block", Blocks.MOSS_BLOCK)));
		registerWithItem("starry_moss_block", bloccoMuschio);
		// la campanula fa una luce bassissima
		Block camp = Flowers.registerBlock("end_bellflower", new Fiore(MobEffects.SLOW_FALLING, 5, Flowers.pr("end_bellflower", Blocks.CORNFLOWER).lightLevel(s -> 3)));
		registerWithItem("end_bellflower", camp);
		Block occhio = Flowers.registerBlock("void_eye", new Fiore(MobEffects.NIGHT_VISION, 5, Flowers.pr("void_eye", Blocks.ALLIUM)));
		registerWithItem("void_eye", occhio);
		// in vaso, come gli altri fiori (il colore del vaso lo aggiunge il mixin dei vasi)
		Flowers.registerBlock("potted_end_bellflower", new net.minecraft.world.level.block.FlowerPotBlock(camp, Flowers.pr("potted_end_bellflower", Blocks.POTTED_POPPY).lightLevel(s -> 3)));
		Flowers.registerBlock("potted_void_eye", new net.minecraft.world.level.block.FlowerPotBlock(occhio, Flowers.pr("potted_void_eye", Blocks.POTTED_POPPY)));
		// liane: la punta ha il grappolo di perline e fa un po' più luce del corpo
		TESTA = Flowers.registerBlock("void_vines", new LianaTesta(Flowers.pr("void_vines", Blocks.WEEPING_VINES).lightLevel(s -> 4)));
		CORPO = Flowers.registerBlock("void_vines_plant", new LianaCorpo(Flowers.pr("void_vines_plant", Blocks.WEEPING_VINES_PLANT).lightLevel(s -> 2)));
		registerWithItem("void_vines", TESTA);
		Block lichene = Flowers.registerBlock("end_lichen", new GlowLichenBlock(Flowers.pr("end_lichen", Blocks.GLOW_LICHEN).lightLevel(s -> 0)));
		Flowers.registerItem("end_lichen", new BlockItem(lichene, Flowers.ip("end_lichen").useBlockDescriptionPrefix()));

		// ---------- generazione ----------
		// sottobosco: erba, muschio e fiori sparsi sul nylium
		Nature2.feature("piante_end", (l, r, o) -> {
			boolean fatto = false;
			for (int i = 0; i < 40; i++) {
				BlockPos p = o.offset(r.nextInt(13) - 6, r.nextInt(7) - 3, r.nextInt(13) - 6);
				if (!l.isEmptyBlock(p) || !l.getBlockState(p.below()).is(NYLIUM())) continue;
				int t = r.nextInt(100);
				Block b = t < 62 ? erba : t < 80 ? muschio : t < 90 ? occhio : camp;
				l.setBlock(p, b.defaultBlockState(), 2);
				fatto = true;
			}
			return fatto;
		});
		// liane appese sotto le foglie degli alberi a pagoda
		Nature2.feature("liane_end", (l, r, o) -> {
			Block foglie = BuiltInRegistries.BLOCK.getValue(Flowers.id("void_leaves"));
			boolean fatto = false;
			for (int i = 0; i < 24; i++) {
				int x = r.nextInt(13) - 6, z = r.nextInt(13) - 6;
				for (int y = 16; y > -2; y--) {
					BlockPos p = o.offset(x, y, z);
					if (!l.getBlockState(p).is(foglie) || !l.isEmptyBlock(p.below())) continue;
					int lun = 1 + r.nextInt(5);
					BlockPos q = p.below();
					int k = 0;
					while (k < lun && l.isEmptyBlock(q.below()) && l.isEmptyBlock(q)) { l.setBlock(q, CORPO.defaultBlockState(), 2); q = q.below(); k++; }
					if (l.isEmptyBlock(q)) l.setBlock(q, TESTA.defaultBlockState(), 2);
					else if (k > 0) l.setBlock(q.above(), TESTA.defaultBlockState(), 2);
					fatto = true;
					break;
				}
			}
			return fatto;
		});
		// lichene sui fianchi e sotto la pietra dell'End, anche fuori dal bosco
		Nature2.feature("lichene_end", (l, r, o) -> {
			boolean fatto = false;
			for (int i = 0; i < 48; i++) {
				BlockPos p = o.offset(r.nextInt(11) - 5, r.nextInt(17) - 10, r.nextInt(11) - 5);
				if (!l.isEmptyBlock(p)) continue;
				for (Direction d : Direction.values()) {
					if (d == Direction.UP) continue;  // non sul pavimento: lì c'è già l'erba
					BlockPos s = p.relative(d);
					if (!l.getBlockState(s).is(Blocks.END_STONE)) continue;
					l.setBlock(p, lichene.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(d), true), 2);
					fatto = true;
					break;
				}
			}
			return fatto;
		});
		// chiazze di muschio stellato sul nylium del bosco del vuoto, col tappeto sopra qua e là
		Nature2.feature("muschio_end", (l, r, o) -> {
			boolean fatto = false;
			int rad = 2 + r.nextInt(3);
			for (int dx = -rad; dx <= rad; dx++)
				for (int dz = -rad; dz <= rad; dz++) {
					if (dx * dx + dz * dz > rad * rad + r.nextInt(3)) continue;   // bordo frastagliato
					for (int dy = 4; dy >= -4; dy--) {
						BlockPos p = o.offset(dx, dy, dz);
						if (!l.getBlockState(p).is(NYLIUM()) || !l.getBlockState(p.above()).canBeReplaced()) continue;
						l.setBlock(p, bloccoMuschio.defaultBlockState(), 2);
						BlockPos su = p.above();
						if (l.getBlockState(su).is(erba)) l.setBlock(su, Blocks.AIR.defaultBlockState(), 2);
						if (l.isEmptyBlock(su) && r.nextInt(4) == 0) l.setBlock(su, muschio.defaultBlockState(), 2);
						fatto = true;
						break;
					}
				}
			return fatto;
		});
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Flowers.id("void_forest"))),
			net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, Flowers.id("muschio_end")));
		var fine = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.END_HIGHLANDS,
			net.minecraft.world.level.biome.Biomes.END_MIDLANDS, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, Flowers.id("void_forest")));
		NewTrees.addTo("lichene_end", fine);
	}
}
