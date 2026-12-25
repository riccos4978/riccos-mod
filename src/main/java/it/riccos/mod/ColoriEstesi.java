package it.riccos.mod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;

/**
 * Collega i colori della mod alle ColorCollection di Minecraft, così il gioco trova la lana, il colorante, lo stendardo...
 * del colore giusto e la tinta giusta per stendardi, cuoio, fuochi d'artificio, cartelli e raggi del faro.
 * Le collezioni sono cercate per nome di campo: con un aggiornamento di Minecraft al massimo si perde un collegamento, non si rompe niente.
 */
public final class ColoriEstesi {
	static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("riccos");
	private ColoriEstesi() {
	}

	static DyeColor colore(int i) {
		return DyeColor.byName(ColoriDati.NOMI[i], null);
	}

	/** Da chiamare dopo aver registrato blocchi e oggetti dei colori nuovi. */
	public static void collega() {
		for (int i = 0; i < ColoriDati.NOMI.length; i++) {
			DyeColor c = colore(i);
			if (c == null) {
				LOG.error("Colore {} non aggiunto a DyeColor", ColoriDati.NOMI[i]);
				continue;
			}
			metti(ColorCollection.VALUES, c, c);
			metti(ColorCollection.NAMES, c, c.getName());
		}
		cose(net.minecraft.world.level.block.Blocks.class, BuiltInRegistries.BLOCK);
		cose(net.minecraft.world.item.Items.class, BuiltInRegistries.ITEM);
		tinte(net.minecraft.world.level.block.StainedGlassBlock.class, "BEAM_DYE_COLORS", 1f);
		tinte(net.minecraft.world.level.block.StainedGlassPaneBlock.class, "BEAM_DYE_COLORS", 1f);
		tinte(net.minecraft.world.item.component.DyedItemColor.class, "DYE_COLORS", 1f);
		tinte(net.minecraft.world.item.component.FireworkExplosion.class, "DEFAULT_COLOR_TINTS", 1f);
	}

	/** Lato client: tinte di stendardi, scritte, collari, pecore e pesci tropicali. */
	public static void collegaClient() {
		tinte(net.minecraft.client.renderer.blockentity.BannerRenderer.class, "DYED_PATTERN_COLOR", 1f);
		tinte(net.minecraft.client.renderer.blockentity.AbstractSignRenderer.class, "BRIGHT_TEXT_COLORS", 1f);
		tinte(net.minecraft.client.renderer.blockentity.AbstractSignRenderer.class, "DARK_TEXT_COLORS", 0.4f);
		tinte(net.minecraft.client.renderer.entity.layers.WolfCollarLayer.class, "COLLAR_COLORS", 1f);
		tinte(net.minecraft.client.renderer.entity.layers.CatCollarLayer.class, "COLLAR_COLORS", 1f);
		tinte(net.minecraft.client.color.ColorLerper.class, "SHEEP_COLORS", 1f);
		tinte(net.minecraft.client.color.ColorLerper.class, "MUSIC_NOTE_COLORS", 1f);
		tinte(net.minecraft.client.renderer.entity.TropicalFishRenderer.class, "BASE_COLORS", 1f);
		tinte(net.minecraft.client.renderer.entity.TropicalFishRenderer.class, "PATTERN_COLORS", 1f);
	}

	static void metti(ColorCollection<?> cc, DyeColor c, Object v) {
		((ColoriExtra) (Object) cc).riccos$metti(c.ordinal(), v);
	}

	/** Per ogni collezione di blocchi/oggetti (lana, tappeti, stendardi, coloranti...): la versione della mod se esiste. */
	static <T> void cose(Class<?> classe, Registry<T> reg) {
		for (Field f : classe.getDeclaredFields()) {
			if (!Modifier.isStatic(f.getModifiers()) || f.getType() != ColorCollection.class) continue;
			try {
				f.setAccessible(true);
				ColorCollection<?> cc = (ColorCollection<?>) f.get(null);
				Object rosso = cc.pick(DyeColor.RED);
				if (!(rosso instanceof Block) && !(rosso instanceof Item)) continue;
				@SuppressWarnings("unchecked") Identifier id = reg.getKey((T) rosso);
				if (id == null || !id.getPath().contains("red")) continue;
				for (int i = 0; i < ColoriDati.NOMI.length; i++) {
					DyeColor c = colore(i);
					if (c == null) continue;
					Identifier nuovo = Names.id(id.getPath().replaceFirst("red", ColoriDati.NOMI[i]));
					if (reg.containsKey(nuovo)) metti(cc, c, reg.getValue(nuovo));
				}
			} catch (ReflectiveOperationException | RuntimeException e) {
				LOG.warn("Colori nuovi: non collego {}.{}", classe.getSimpleName(), f.getName(), e);
			}
		}
	}

	/** Collezione di tinte: il colore della mod, con la stessa trasparenza della tinta rossa. */
	static void tinte(Class<?> classe, String campo, float scala) {
		try {
			Field f = classe.getDeclaredField(campo);
			f.setAccessible(true);
			ColorCollection<?> cc = (ColorCollection<?>) f.get(null);
			int alfa = ((Integer) cc.pick(DyeColor.RED)) & 0xFF000000;
			for (int i = 0; i < ColoriDati.NOMI.length; i++) {
				DyeColor c = colore(i);
				if (c == null) continue;
				int rgb = ColoriDati.RGB[i];
				int r = (int) ((rgb >> 16 & 255) * scala), g = (int) ((rgb >> 8 & 255) * scala), b = (int) ((rgb & 255) * scala);
				metti(cc, c, alfa | r << 16 | g << 8 | b);
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOG.warn("Colori nuovi: non collego le tinte {}.{}", classe.getSimpleName(), campo, e);
		}
	}
}
