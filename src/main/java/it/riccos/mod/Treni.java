package it.riccos.mod;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Treni: con una catena si aggancia un carrello a quello davanti. Clic col la catena sul carrello che traina,
 * poi su quello che deve seguirlo. Il carrello agganciato segue quello davanti a distanza fissa.
 * Shift + clic a mano vuota su un carrello agganciato lo sgancia e ridà la catena.
 */
public final class Treni {
	private Treni() {
	}

	/** il carrello che questo segue */
	public static final AttachmentType<UUID> CAPO = AttachmentRegistry.<UUID>builder()
		.persistent(UUIDUtil.CODEC)
		.buildAndRegister(Names.id("treno_capo"));

	static final double DISTANZA = 1.6;
	static final double STRAPPO = 8.0;
	/** il primo carrello cliccato da ogni giocatore, in attesa del secondo */
	static final Map<Player, AbstractMinecart> IN_ATTESA = new WeakHashMap<>();

	public static void register() {
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof AbstractMinecart carrello)) return InteractionResult.PASS;
			ItemStack st = pl.getItemInHand(h);
			// sgancio
			if (st.isEmpty() && pl.isShiftKeyDown() && carrello.hasAttached(CAPO)) {
				if (!l.isClientSide()) {
					carrello.removeAttached(CAPO);
					carrello.spawnAtLocation((ServerLevel) l, new ItemStack(Items.IRON_CHAIN));
					l.playSound(null, carrello.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1F, 1F);
				}
				return InteractionResult.SUCCESS;
			}
			if (!st.is(Items.IRON_CHAIN)) return InteractionResult.PASS;
			if (l.isClientSide()) return InteractionResult.SUCCESS;
			AbstractMinecart primo = IN_ATTESA.get(pl);
			if (primo == null || primo.isRemoved() || primo == carrello) {
				IN_ATTESA.put(pl, carrello);
				pl.sendOverlayMessage(Component.translatable("message.riccos.treno_primo"));
				return InteractionResult.SUCCESS;
			}
			IN_ATTESA.remove(pl);
			if (primo.distanceTo(carrello) > 4) {
				pl.sendOverlayMessage(Component.translatable("message.riccos.treno_lontano"));
				return InteractionResult.SUCCESS;
			}
			// niente giri chiusi: il capo non deve già seguire (anche da lontano) questo carrello
			if (segue((ServerLevel) l, primo, carrello)) {
				pl.sendOverlayMessage(Component.translatable("message.riccos.treno_giro"));
				return InteractionResult.SUCCESS;
			}
			if (carrello.hasAttached(CAPO)) carrello.spawnAtLocation((ServerLevel) l, new ItemStack(Items.IRON_CHAIN));
			carrello.setAttached(CAPO, primo.getUUID());
			if (!pl.isCreative()) st.shrink(1);
			l.playSound(null, carrello.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1F, 1F);
			pl.sendOverlayMessage(Component.translatable("message.riccos.treno_fatto"));
			return InteractionResult.SUCCESS;
		});
	}

	/** true se 'a' segue già 'b', direttamente o attraverso altri carrelli */
	static boolean segue(ServerLevel l, AbstractMinecart a, AbstractMinecart b) {
		Entity c = a;
		for (int i = 0; i < 64 && c != null; i++) {
			if (c == b) return true;
			UUID u = c.getAttached(CAPO);
			c = u == null ? null : l.getEntity(u);
		}
		return false;
	}

	/** Chiamato all'inizio del tick del carrello (sul server): se è agganciato, si regola sulla velocità di quello davanti. */
	public static void tira(AbstractMinecart m) {
		if (!(m.level() instanceof ServerLevel l)) return;
		UUID u = m.getAttached(CAPO);
		if (u == null) return;
		Entity e = l.getEntity(u);
		if (!(e instanceof AbstractMinecart capo) || capo.isRemoved()) {
			// il carrello davanti è stato rotto, o non si trova da 5 secondi: la catena cade
			if (e != null || capoPerso(l, u)) sgancia(l, m);
			return;
		}
		MANCANTI.remove(u);
		Vec3 d = capo.position().subtract(m.position());
		double dist = d.length();
		if (dist > STRAPPO) {
			sgancia(l, m);
			return;
		}
		Vec3 v = capo.getDeltaMovement();
		if (dist > 1e-3) {
			// corregge la distanza: tira se è lontano, frena se è troppo vicino
			Vec3 dir = d.scale(1 / dist);
			double corr = (dist - DISTANZA) * 0.3;
			v = v.add(dir.scale(corr));
		}
		double max = 1.2;
		if (v.length() > max) v = v.normalize().scale(max);
		m.setDeltaMovement(v);
	}

	/** un capo che non si trova per 5 secondi di fila è considerato perso */
	static final Map<UUID, Integer> MANCANTI = new java.util.HashMap<>();

	static boolean capoPerso(ServerLevel l, UUID u) {
		int n = MANCANTI.merge(u, 1, Integer::sum);
		if (n > 100) {
			MANCANTI.remove(u);
			return true;
		}
		return false;
	}

	static void sgancia(ServerLevel l, AbstractMinecart m) {
		m.removeAttached(CAPO);
		m.spawnAtLocation(l, new ItemStack(Items.IRON_CHAIN));
		l.playSound(null, m.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1F, 1F);
	}
}
