package it.riccos.mod;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Disegna il gruppetto dentro il chunk, come un blocco normale: così i fiori hanno la stessa luce
 * di quelli piantati da soli (col renderer delle block entity venivano più scuri, illuminati come entità).
 */
public final class SmallPileModel extends WrapperBlockStateModel {
	private SmallPileModel(BlockStateModel m) {
		super(m);
	}

	public static void register() {
		ModelLoadingPlugin.register(ctx -> ctx.modifyBlockModelAfterBake().register((m, c) ->
			c.state().is(SmallPiles.GRUPPETTO) ? new SmallPileModel(m) : m));
	}

	private static int moltiplica(int a, int b) {
		int r = 0;
		for (int s = 0; s < 32; s += 8) r |= ((((a >>> s) & 255) * ((b >>> s) & 255) / 255) << s);
		return r;
	}

	@Override
	public void emitQuads(QuadEmitter e, BlockAndTintGetter v, BlockPos pos, BlockState st, RandomSource r, Predicate<Direction> cull) {
		if (!(v.getBlockEntityRenderData(pos) instanceof BlockState[] pezzi)) return;
		var mc = Minecraft.getInstance();
		var modelli = mc.getModelManager().getBlockStateModelSet();
		var colori = mc.getBlockColors();
		for (int i = 0; i < pezzi.length; i++) {
			BlockState p = pezzi[i];
			if (p == null || p.isAir()) continue;
			BlockState dis = SmallPiles.daDisegnare(p);
			boolean sposta = i < 4 && SmallPiles.daSpostare(p);
			float dx = sposta ? (float) SmallPiles.dx(i) : 0, dz = sposta ? (float) SmallPiles.dz(i) : 0;
			e.pushTransform(q -> {
				if (sposta) for (int k = 0; k < 4; k++) q.pos(k, q.x(k) + dx, q.y(k), q.z(k) + dz);
				int t = q.tintIndex();
				if (t >= 0) {
					var src = colori.getTintSource(dis, t);
					int c = src == null ? 0xFFFFFFFF : 0xFF000000 | src.colorInWorld(dis, v, pos);
					for (int k = 0; k < 4; k++) q.color(k, moltiplica(q.color(k), c));
					q.tintIndex(-1);
				}
				return true;
			});
			((FabricBlockStateModel) modelli.get(dis)).emitQuads(e, v, pos, dis, r, d -> false);
			e.popTransform();
		}
	}

	@Override
	public Object createGeometryKey(BlockAndTintGetter v, BlockPos pos, BlockState st, RandomSource r) {
		return null;
	}
}
