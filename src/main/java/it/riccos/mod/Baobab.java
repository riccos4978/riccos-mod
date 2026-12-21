package it.riccos.mod;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Tronco del baobab, rifatto uguale a quello di Nekomas Fixed (Green_Jab, MIT):
 * un cilindro cavo che si stringe salendo, radici sotto terra, a volte un po' d'acqua dentro,
 * e 5-6 rami che girano in cima, ognuno con la sua chioma da acacia.
 */
public class Baobab extends TrunkPlacer {
	public static final MapCodec<Baobab> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i).apply(i, Baobab::new));
	public static TrunkPlacerType<Baobab> TIPO;

	public Baobab(int a, int b, int c) {
		super(a, b, c);
	}

	public static void registra() {
		TIPO = Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath("riccos", "baobab_trunk_placer"), new TrunkPlacerType<>(CODEC));
	}

	@Override
	protected TrunkPlacerType<?> type() {
		return TIPO;
	}

	private static Block log() {
		return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("riccos", "baobab_log"));
	}

	@Override
	public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> setter, RandomSource r, int h, BlockPos pos, TreeFeature cfg) {
		List<FoliagePlacer.FoliageAttachment> chiome = Lists.newArrayList();
		boolean acqua = false;
		if (level instanceof WorldGenRegion reg && !reg.getLevel().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) acqua = r.nextBoolean();
		float ox = r.nextFloat() - 0.5F, oz = r.nextFloat() - 0.5F;
		// cresciuto da un germoglio: tolgo i germogli 2x2
		if (!(level instanceof WorldGenRegion))
			for (int i = 0; i < 2; i++)
				for (int k = 0; k < 2; k++) {
					BlockPos q = pos.offset(i, 0, k);
					setter.accept(q, Blocks.BARRIER.defaultBlockState());
					setter.accept(q, Blocks.AIR.defaultBlockState());
				}
		// radici sotto terra
		for (int y = -4; y < 0; y++) {
			float rr = 3.5F - 1.66F * (y / (h + 0.0F));
			for (int x = -4; x <= 4; x++)
				for (int z = -4; z <= 4; z++) {
					float d = (x - ox) * (x - ox) + (z - oz) * (z - oz) + y * y;
					if (d <= rr * rr && d >= (rr - 1) * (rr - 1)) placeLog(level, setter, r, pos.offset(x, y, z), cfg);
				}
		}
		// tronco cavo che si stringe salendo
		for (int y = 0; y < h - 1; y++) {
			float rr = 3.5F - 1.66F * (y / (h + 0.0F));
			for (int x = -4; x <= 4; x++)
				for (int z = -4; z <= 4; z++) {
					float d = (x - ox) * (x - ox) + (z - oz) * (z - oz);
					if (d > rr * rr) continue;
					BlockPos q = pos.offset(x, y, z);
					if (d >= (rr - 1) * (rr - 1)) placeLog(level, setter, r, q, cfg);
					else if (acqua && y < 3 && level.isStateAtPosition(q, s -> s.is(BlockTags.REPLACEABLE))) setter.accept(q, Blocks.WATER.defaultBlockState());
				}
		}
		// rami in cima
		int rami = r.nextInt(2) + 5;
		for (int b = 0; b < rami; b++) {
			float ang = r.nextFloat() * 40.0F + b * 360 / (rami + 0.0F);
			float x = pos.getX() + (float) Math.sin(ang * Math.PI / 180.0);
			float z = pos.getZ() + (float) Math.cos(ang * Math.PI / 180.0);
			int y0 = h - r.nextInt(5) - 2;
			for (int k = 4 + r.nextInt(4); k >= 0; k--) {
				int y = pos.getY() + y0 + (k < 3 ? 3 - k : 0);
				ang += r.nextFloat() * 30.0F - 15.0F;
				x += (float) Math.sin(ang * Math.PI / 180.0);
				z += (float) Math.cos(ang * Math.PI / 180.0);
				BlockPos q = new BlockPos((int) x, y, (int) z);
				if (level.isStateAtPosition(q, s -> s.is(BlockTags.REPLACEABLE))) {
					if (k < 3) setter.accept(q, log().defaultBlockState());
					else setter.accept(q, log().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.fromYRot(ang).getAxis()));
				}
				if (k == 0) chiome.add(new FoliagePlacer.FoliageAttachment(q.above(), 0, true));
			}
		}
		return chiome;
	}
}
