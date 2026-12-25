package it.riccos.mod.mixin;

import it.riccos.mod.ColoriDati;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Segnalini degli stendardi sulle mappe: per i colori nuovi usa il segnalino del colore vanilla di riferimento. */
@Mixin(MapBanner.class)
public class MapBannerMixin {
	@Shadow @Final private BlockPos pos;
	@Shadow @Final private DyeColor color;
	@Shadow @Final private java.util.Optional<Component> name;

	@Inject(method = "getDecoration", at = @At("HEAD"), cancellable = true)
	private void riccos$segnalino(CallbackInfoReturnable<Holder<MapDecorationType>> cir) {
		int i = color.ordinal() - ColoriDati.VANILLA;
		if (i < 0) return;
		DyeColor base = i < ColoriDati.BASE.length ? DyeColor.byName(ColoriDati.BASE[i], DyeColor.WHITE) : DyeColor.WHITE;
		cir.setReturnValue(new MapBanner(pos, base, name).getDecoration());
	}
}
