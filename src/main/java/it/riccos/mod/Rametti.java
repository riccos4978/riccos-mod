package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Rametti per terra nei boschi: sono i bastoni vanilla appoggiati al suolo (shift + clic col bastone per posarli). */
public final class Rametti {
	public static Block RAMETTI;

	private Rametti() {}

	public static class Blocco extends HorizontalDirectionalBlock {
		public static final IntegerProperty N = IntegerProperty.create("rametti", 1, 4);
		public static final IntegerProperty VARIANTE = Natura2.Sassi.VARIANTE;
		private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 1.5, 15);

		public Blocco(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(N, 1).setValue(VARIANTE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, N, VARIANTE);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		/** Come l'erba: un blocco piazzato sopra li sostituisce. */
		@Override
		protected boolean canBeReplaced(BlockState s, net.minecraft.world.item.context.BlockPlaceContext c) {
			return false;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (d == Direction.DOWN && !s.canSurvive(l, p)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, l, t, p, d, np, n, r);
		}
	}

	public static void registra() {
		var id = Fango.id("rametti");
		RAMETTI = Registry.register(BuiltInRegistries.BLOCK, id, new Blocco(BlockBehaviour.Properties.ofFullCopy(Blocks.LEAF_LITTER)
			.noCollision().noOcclusion().instabreak().setId(ResourceKey.create(Registries.BLOCK, id))));

		// shift + clic col bastone sopra un blocco: lo posi per terra (fino a 4 per blocco)
		UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			var st = pl.getItemInHand(h);
			if (!st.is(Items.STICK) || !pl.isSecondaryUseActive()) return InteractionResult.PASS;
			BlockPos p = hit.getBlockPos();
			BlockState s = l.getBlockState(p);
			BlockState nuovo;
			if (s.is(RAMETTI)) {
				if (s.getValue(Blocco.N) >= 4) return InteractionResult.PASS;
				nuovo = s.setValue(Blocco.N, s.getValue(Blocco.N) + 1);
			} else {
				if (hit.getDirection() != Direction.UP) return InteractionResult.PASS;
				p = p.above();
				if (!l.getBlockState(p).canBeReplaced()) return InteractionResult.PASS;
				nuovo = RAMETTI.defaultBlockState().setValue(Blocco.FACING, Direction.fromYRot(pl.getYRot()).getOpposite()).setValue(Blocco.VARIANTE, Gruppetti.varianteDi(p));
				if (!nuovo.canSurvive(l, p)) return InteractionResult.PASS;
			}
			if (!l.isClientSide()) {
				l.setBlockAndUpdate(p, nuovo);
				l.playSound(null, p, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8F, 0.8F);
				if (!pl.isCreative()) st.shrink(1);
			}
			return InteractionResult.SUCCESS;
		});

		// generazione: pochi rametti nei boschi (molti meno dei sassi)
		Natura2.feature("rametti", Rametti::piazza);
		var boschi = net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(BiomeTags.IS_FOREST).or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(BiomeTags.IS_TAIGA))
			.or(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(BiomeTags.IS_JUNGLE));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(boschi,
			GenerationStep.Decoration.VEGETAL_DECORATION, ResourceKey.create(Registries.PLACED_FEATURE, id));
		// in giro anche fuori dai boschi, ma più radi
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.PLAINS, net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS,
				net.minecraft.world.level.biome.Biomes.MEADOW, net.minecraft.world.level.biome.Biomes.SAVANNA, net.minecraft.world.level.biome.Biomes.SAVANNA_PLATEAU,
				net.minecraft.world.level.biome.Biomes.SWAMP, net.minecraft.world.level.biome.Biomes.WINDSWEPT_HILLS, net.minecraft.world.level.biome.Biomes.RIVER),
			GenerationStep.Decoration.VEGETAL_DECORATION, ResourceKey.create(Registries.PLACED_FEATURE, net.minecraft.resources.Identifier.fromNamespaceAndPath("riccos", "rametti_radi")));
	}

	private static boolean piazza(WorldGenLevel l, RandomSource r, BlockPos o) {
		BlockPos p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.offset(r.nextInt(8) - 4, 0, r.nextInt(8) - 4));
		BlockState sotto = l.getBlockState(p.below());
		if (!(sotto.is(net.minecraft.tags.BlockTags.DIRT) || sotto.is(Blocks.GRASS_BLOCK) || sotto.is(Blocks.PODZOL))) return false;
		if (!l.getBlockState(p).isAir() && !l.getBlockState(p).is(Blocks.SHORT_GRASS)) return false;
		int n = r.nextFloat() < 0.6F ? 1 : r.nextFloat() < 0.7F ? 2 : 3;
		l.setBlock(p, RAMETTI.defaultBlockState().setValue(Blocco.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r)).setValue(Blocco.N, n).setValue(Blocco.VARIANTE, r.nextInt(5)), 2);
		return true;
	}
}
