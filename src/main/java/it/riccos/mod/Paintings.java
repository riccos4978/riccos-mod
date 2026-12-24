package it.riccos.mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.Items;

/** Pennello vanilla su un quadro appeso: passa al quadro successivo della stessa misura. */
public final class Paintings {
	private Paintings() {}

	public static void registra() {
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof Painting q) || !pl.getItemInHand(h).is(Items.BRUSH)) return InteractionResult.PASS;
			if (l.isClientSide()) return InteractionResult.SUCCESS;
			PaintingVariant ora = q.getVariant().value();
			List<Holder.Reference<PaintingVariant>> stessi = new ArrayList<>();
			l.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT).listElements()
				.filter(v -> v.value().width() == ora.width() && v.value().height() == ora.height())
				.forEach(stessi::add);
			if (stessi.size() < 2) return InteractionResult.PASS;
			stessi.sort(Comparator.comparing(v -> v.key().identifier().toString()));
			int i = 0;
			for (int k = 0; k < stessi.size(); k++) if (stessi.get(k).value() == ora) i = k;
			Holder<PaintingVariant> dopo = pl.isSecondaryUseActive() ? stessi.get((i - 1 + stessi.size()) % stessi.size()) : stessi.get((i + 1) % stessi.size());
			((it.riccos.mod.mixin.PaintingAccessor) q).riccos$setVariant(dopo);
			l.playSound(null, q.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
			return InteractionResult.SUCCESS;
		});
	}
}
