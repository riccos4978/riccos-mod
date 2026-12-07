package it.riccos.mod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/** Fa pendere i tralci sotto le foglie del salice, di lunghezza casuale. */
public class TralciDecorator extends TreeDecorator {
	public static final MapCodec<TralciDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Codec.floatRange(0, 1).fieldOf("probabilita").forGetter(d -> d.probabilita),
		Codec.intRange(1, 16).fieldOf("lunghezza").forGetter(d -> d.lunghezza)).apply(i, TralciDecorator::new));
	public static TreeDecoratorType<TralciDecorator> TIPO;

	private final float probabilita;
	private final int lunghezza;

	public TralciDecorator(float probabilita, int lunghezza) {
		this.probabilita = probabilita;
		this.lunghezza = lunghezza;
	}

	@Override
	protected TreeDecoratorType<?> type() {
		return TIPO;
	}

	@Override
	public void place(Context ctx) {
		for (BlockPos foglia : ctx.leaves()) {
			BlockPos giu = foglia.below();
			if (!ctx.isAir(giu) || ctx.random().nextFloat() >= probabilita) continue;
			int n = 1 + ctx.random().nextInt(lunghezza);
			for (int i = 0; i < n && ctx.isAir(giu); i++) {
				ctx.setBlock(giu, Salice.TRALCI.defaultBlockState().setValue(TralciBlock.PUNTA, i == n - 1 || !ctx.isAir(giu.below())));
				giu = giu.below();
			}
		}
	}
}
