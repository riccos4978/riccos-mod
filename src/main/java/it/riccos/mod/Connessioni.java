package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.Vec3;

/**
 * Ascia e piccone come il bastone del debug, ma solo per i collegamenti:
 * tasto destro su un lato di una staccionata o di un vetro a griglia (ascia), di un muretto o di sbarre di metallo (piccone)
 * attacca o stacca quel lato, e anche il lato del blocco vicino, così restano d'accordo.
 * Sul muretto, cliccando in cima al centro si toglie o rimette il pilastro.
 * Il blocco viene cambiato senza avvisare i vicini, quindi resta così finché non cambia il blocco accanto da quel lato.
 */
public final class Connessioni {
	private Connessioni() {}

	/** 2 = manda ai client, 16 = forma già decisa (i vicini non ricalcolano) */
	private static final int FLAG = 2 | 16;

	public static void register() {
		UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			ItemStack st = pl.getItemInHand(h);
			boolean ascia = st.is(ItemTags.AXES), piccone = st.is(ItemTags.PICKAXES);
			if (!ascia && !piccone) return InteractionResult.PASS;
			BlockPos pos = hit.getBlockPos();
			BlockState s = l.getBlockState(pos);
			if (!(ascia ? perAscia(s) : perPiccone(s))) return InteractionResult.PASS;
			Direction d = hit.getDirection();
			boolean pilastro = false;
			if (!d.getAxis().isHorizontal()) {
				Vec3 v = hit.getLocation().subtract(Vec3.atCenterOf(pos));
				if (s.getBlock() instanceof WallBlock && Math.abs(v.x) < 0.19 && Math.abs(v.z) < 0.19) pilastro = true;
				else d = Math.abs(v.x) > Math.abs(v.z) ? (v.x > 0 ? Direction.EAST : Direction.WEST) : (v.z > 0 ? Direction.SOUTH : Direction.NORTH);
			}
			if (!l.isClientSide()) {
				if (pilastro) l.setBlock(pos, s.setValue(WallBlock.UP, !s.getValue(WallBlock.UP)), FLAG);
				else cambia(l, pos, s, d);
				s.getSounds(l).placeSound().ifPresent(h2 -> l.playSound(null, pos, h2.value(), SoundSource.BLOCKS, 0.8F, 1.2F));
			}
			return InteractionResult.SUCCESS;
		});
	}

	static boolean vetro(BlockState s) {
		return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().contains("glass");
	}

	static boolean perAscia(BlockState s) {
		return s.getBlock() instanceof FenceBlock || s.getBlock() instanceof IronBarsBlock && vetro(s);
	}

	static boolean perPiccone(BlockState s) {
		return s.getBlock() instanceof WallBlock || s.getBlock() instanceof IronBarsBlock && !vetro(s);
	}

	/**
	 * Come fa il gioco: il muretto senza pilastro va bene solo se è un tratto dritto (due lati opposti e basta).
	 * Così quando stacchi un lato il pilastro spunta da solo e non resta un pezzo di muro monco.
	 */
	static BlockState pilastro(BlockState s) {
		boolean n = s.getValue(WallBlock.NORTH) != WallSide.NONE, so = s.getValue(WallBlock.SOUTH) != WallSide.NONE,
			e = s.getValue(WallBlock.EAST) != WallSide.NONE, w = s.getValue(WallBlock.WEST) != WallSide.NONE;
		boolean dritto = n && so && !e && !w || e && w && !n && !so;
		return s.setValue(WallBlock.UP, !dritto);
	}

	/** Gira il lato d del blocco e mette d'accordo il vicino dello stesso tipo. */
	static void cambia(Level l, BlockPos pos, BlockState s, Direction d) {
		BlockPos vp = pos.relative(d);
		BlockState v = l.getBlockState(vp);
		if (s.getBlock() instanceof CrossCollisionBlock) {
			boolean ora = !s.getValue(CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d));
			l.setBlock(pos, s.setValue(CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d), ora), FLAG);
			if (v.getBlock() instanceof CrossCollisionBlock && (perAscia(v) == perAscia(s)))
				l.setBlock(vp, v.setValue(CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d.getOpposite()), ora), FLAG);
		} else if (s.getBlock() instanceof WallBlock) {
			WallSide ora = s.getValue(WallBlock.PROPERTY_BY_DIRECTION.get(d)) == WallSide.NONE ? WallSide.LOW : WallSide.NONE;
			l.setBlock(pos, pilastro(s.setValue(WallBlock.PROPERTY_BY_DIRECTION.get(d), ora)), FLAG);
			if (v.getBlock() instanceof WallBlock) {
				var p = WallBlock.PROPERTY_BY_DIRECTION.get(d.getOpposite());
				WallSide vs = v.getValue(p);
				if (ora == WallSide.NONE) vs = WallSide.NONE;
				else if (vs == WallSide.NONE) vs = WallSide.LOW;
				l.setBlock(vp, pilastro(v.setValue(p, vs)), FLAG);
			}
		}
	}
}
