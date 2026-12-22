package it.riccos.mod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Rotations;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Cambio attrezzo automatico (l'attrezzo giusto della hotbar quando rompi un blocco) e armor stand con braccia e pose come nella Bedrock. */
public final class Attrezzi {

	private Attrezzi() {
	}

	/** Pose della Bedrock: testa, corpo, braccio sinistro, braccio destro, gamba sinistra, gamba destra. */
	static final float[][][] POSE = {
		{{0, 0, 0}, {0, 0, 0}, {-10, 0, -10}, {-15, 0, 10}, {-1, 0, -1}, {1, 0, 1}},          // normale
		{{0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}},                    // nessuna
		{{15, 0, 0}, {0, 0, 2}, {-30, 15, 15}, {-60, -20, -10}, {-1, 0, -1}, {1, 0, 1}},       // solenne
		{{-5, 0, 0}, {0, 0, 2}, {10, 0, -5}, {-60, 20, -10}, {-3, -3, -3}, {3, 3, 3}},         // atena
		{{-15, 0, 0}, {0, 0, -2}, {20, 0, -10}, {-110, 50, 0}, {5, -3, -3}, {-5, 3, 3}},       // brandire
		{{-15, 0, 0}, {0, 0, 0}, {-110, 35, 0}, {-110, -35, 0}, {5, -3, -3}, {-5, 3, 3}},      // onore
		{{-15, 0, 0}, {0, 0, 0}, {0, 0, -110}, {0, 0, 110}, {5, -3, -3}, {-5, 3, 3}},          // spettacolo
		{{0, 0, 0}, {0, 0, 0}, {10, 0, -5}, {-125, -60, 0}, {-1, 0, -1}, {1, 0, 1}},           // saluto
		{{16, 20, 0}, {0, 0, 0}, {-15, -35, -35}, {-95, 10, 0}, {-14, -18, -16}, {8, 20, 4}},  // stoccata
		{{-10, 0, -5}, {0, 0, 0}, {-105, 0, 0}, {-100, 0, 0}, {7, 0, 0}, {-46, 0, 0}},         // zombie
		{{-5, 18, 0}, {0, 22, 0}, {8, 0, -114}, {0, 84, 111}, {-111, 55, 0}, {0, 23, -13}},    // cancan A
		{{-10, -20, 0}, {0, -18, 0}, {0, 0, -112}, {8, 90, 111}, {0, 0, 13}, {-119, -42, 0}},  // cancan B
		{{-4, 67, 0}, {0, 8, 0}, {16, 32, -8}, {-99, 63, 0}, {0, -75, -8}, {4, -32, -8}}       // eroe
	};

	/** Cambio attrezzo acceso o spento (pulsante nell'inventario), salvato in config/riccos_cambio_attrezzo.txt. */
	public static boolean attivo = true;
	static long ultimoCambio;

	static java.nio.file.Path file() {
		return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("riccos_cambio_attrezzo.txt");
	}

	public static void carica() {
		try {
			if (java.nio.file.Files.exists(file())) attivo = !java.nio.file.Files.readString(file()).trim().equals("false");
		} catch (Exception e) {
			attivo = true;
		}
	}

	public static void cambia() {
		attivo = !attivo;
		try {
			java.nio.file.Files.writeString(file(), Boolean.toString(attivo));
		} catch (Exception ignored) {
		}
	}

	static boolean uguale(Rotations r, float[] v) {
		return Math.abs(r.x() - v[0]) < 0.5F && Math.abs(r.y() - v[1]) < 0.5F && Math.abs(r.z() - v[2]) < 0.5F;
	}

	static Rotations r(float[] v) {
		return new Rotations(v[0], v[1], v[2]);
	}


	/** Quanto è buono un oggetto per rompere questo blocco (gli attrezzi quasi rotti non si usano). */
	static float valore(ItemStack st, BlockState s) {
		if (st.isEmpty()) return 1F;
		if (st.isDamageableItem() && st.getMaxDamage() - st.getDamageValue() <= 1) return -1F;
		float v = st.getDestroySpeed(s);
		if (s.requiresCorrectToolForDrops()) v = st.isCorrectToolForDrops(s) ? v * 10F : v * 0.1F;
		return v;
	}

	public static void registra() {
		carica();
		// solo per i test: elenca le fonti di luce della mod (per le luci colorate)
		if (System.getenv("RICCOS_LUCI") != null) net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(srv -> {
			for (var b : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
				var k = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b);
				int max = 0;
				for (BlockState st : b.getStateDefinition().getPossibleStates()) max = Math.max(max, st.getLightEmission());
				if (max > 0) org.slf4j.LoggerFactory.getLogger("riccos").info("LUCE {} {}", k, max);
			}
		});
		// quando cominci a rompere un blocco prende l'attrezzo migliore della hotbar (e non torna indietro);
		// da accovacciati no, così si può usare apposta un altro attrezzo
		AttackBlockCallback.EVENT.register((pl, l, h, pos, dir) -> {
			if (!l.isClientSide() || pl.isCreative() || pl.isSpectator() || pl.isShiftKeyDown() || !attivo) return InteractionResult.PASS;
			BlockState s = l.getBlockState(pos);
			if (s.isAir() || s.getDestroySpeed(l, pos) <= 0) return InteractionResult.PASS; // si rompe subito o non si rompe: niente cambio
			Inventory inv = pl.getInventory();
			int sel = inv.getSelectedSlot(), migliore = sel;
			float v = valore(inv.getItem(sel), s);
			for (int i = 0; i < 9; i++) {
				float w = valore(inv.getItem(i), s);
				if (w > v + 0.01F) {
					v = w;
					migliore = i;
				}
			}
			// mezzo secondo fra un cambio e l'altro, così la mano non salta avanti e indietro
			if (migliore != sel && System.currentTimeMillis() - ultimoCambio >= 500) {
				inv.setSelectedSlot(migliore);
				ultimoCambio = System.currentTimeMillis();
			}
			return InteractionResult.PASS;
		});

		// armor stand: braccia sempre, come nella Bedrock
		ServerEntityEvents.ENTITY_LOAD.register((e, l) -> {
			if (e instanceof ArmorStand a && !a.isMarker() && !a.showArms()) a.setShowArms(true);
		});
		// accovacciato con la mano vuota cambia posa
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof ArmorStand a) || a.isMarker() || h != InteractionHand.MAIN_HAND || !pl.isShiftKeyDown() || !pl.getItemInHand(h).isEmpty() || pl.isSpectator())
				return InteractionResult.PASS;
			if (!l.isClientSide()) {
				// la posa attuale è quella che combacia; se non combacia nessuna si riparte dalla prima
				int n = -1;
				for (int i = 0; i < POSE.length && n < 0; i++)
					if (uguale(a.getRightArmPose(), POSE[i][3]) && uguale(a.getLeftArmPose(), POSE[i][2]) && uguale(a.getHeadPose(), POSE[i][0])) n = i;
				n = (n + 1) % POSE.length;
				float[][] p = POSE[n];
				a.setHeadPose(r(p[0]));
				a.setBodyPose(r(p[1]));
				a.setLeftArmPose(r(p[2]));
				a.setRightArmPose(r(p[3]));
				a.setLeftLegPose(r(p[4]));
				a.setRightLegPose(r(p[5]));
				l.playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.NEUTRAL, 0.4F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
