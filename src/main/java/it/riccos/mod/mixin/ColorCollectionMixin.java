package it.riccos.mod.mixin;

import java.util.function.BiConsumer;

import it.riccos.mod.ColoriDati;
import it.riccos.mod.ColoriExtra;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ColorCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le collezioni "una cosa per colore" di Minecraft conoscono solo i 16 colori vanilla e con un colore nuovo andrebbero in crash.
 * Qui tengono anche i valori dei colori della mod; se un valore manca (letti, shulker...) usano il colore vanilla di riferimento.
 */
@Mixin(ColorCollection.class)
public abstract class ColorCollectionMixin<T> implements ColoriExtra {
	@Unique
	private Object[] riccos$extra = new Object[ColoriDati.MAX - ColoriDati.VANILLA];

	@Override
	public void riccos$metti(int ordinale, Object valore) {
		riccos$extra[ordinale - ColoriDati.VANILLA] = valore;
	}

	@Override
	public Object riccos$extra(int ordinale) {
		int i = ordinale - ColoriDati.VANILLA;
		return i >= 0 && i < riccos$extra.length ? riccos$extra[i] : null;
	}

	@SuppressWarnings("unchecked")
	@Inject(method = "pick", at = @At("HEAD"), cancellable = true)
	private void riccos$pick(DyeColor colore, CallbackInfoReturnable<T> cir) {
		int i = colore.ordinal() - ColoriDati.VANILLA;
		if (i < 0) return;
		Object v = riccos$extra(colore.ordinal());
		if (v == null) {
			DyeColor base = i < ColoriDati.BASE.length ? DyeColor.byName(ColoriDati.BASE[i], DyeColor.WHITE) : DyeColor.WHITE;
			v = ((ColorCollection<T>) (Object) this).pick(base);
		}
		cir.setReturnValue((T) v);
	}

	/** Anche zipApply passa per i colori nuovi, quando entrambe le collezioni li hanno (es. i modelli degli stendardi). */
	@SuppressWarnings("unchecked")
	@Inject(method = "zipApply", at = @At("TAIL"))
	private static <A, B> void riccos$zipApply(ColorCollection<A> a, ColorCollection<B> b, BiConsumer<A, B> f, CallbackInfo ci) {
		ColoriExtra ea = (ColoriExtra) (Object) a, eb = (ColoriExtra) (Object) b;
		for (int o = ColoriDati.VANILLA; o < ColoriDati.MAX; o++) {
			Object va = ea.riccos$extra(o), vb = eb.riccos$extra(o);
			if (va != null && vb != null) f.accept((A) va, (B) vb);
		}
	}
}
