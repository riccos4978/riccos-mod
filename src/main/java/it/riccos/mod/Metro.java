package it.riccos.mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Metro: tasto destro su un blocco prende il primo punto, sul secondo dice quanto misura lo spazio tra i due
 * (i due blocchi compresi): quanti blocchi in tutto.
 * Accovacciato azzera la misura.
 */
public class Metro extends Item {
	/** primo punto di ogni giocatore; non serve salvarlo, una misura dura pochi secondi */
	static final Map<UUID, BlockPos> PRIMO = new HashMap<>();

	public Metro(Properties p) {
		super(p.stacksTo(1));
	}

	/** scritta da tenere sopra la barra: la barra vanilla la tiene circa 3 secondi, quindi la si rimanda ogni secondo per 6 */
	record Scritta(Component testo, int fine) {}
	static final Map<UUID, Scritta> SCRITTE = new HashMap<>();
	static final int DURATA = 120;   // 6 secondi

	static void mostra(Player p, Component c) {
		p.sendOverlayMessage(c);
		if (p.level().getServer() != null) SCRITTE.put(p.getUUID(), new Scritta(c, p.level().getServer().getTickCount() + DURATA));
	}

	public static void register() {
		Flowers.registerItem("measuring_rod", new Metro(Flowers.ip("measuring_rod")));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(srv -> {
			if (SCRITTE.isEmpty() || srv.getTickCount() % 20 != 0) return;
			SCRITTE.entrySet().removeIf(e -> {
				var pl = srv.getPlayerList().getPlayer(e.getKey());
				if (pl == null || srv.getTickCount() >= e.getValue().fine()) return true;
				pl.sendOverlayMessage(e.getValue().testo());
				return false;
			});
		});
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Player p = ctx.getPlayer();
		if (p == null) return InteractionResult.PASS;
		if (!ctx.getLevel().isClientSide()) {
			BlockPos pos = ctx.getClickedPos();
			if (p.isShiftKeyDown()) {
				PRIMO.remove(p.getUUID());
				mostra(p, Component.translatable("item.riccos.measuring_rod.reset").withStyle(net.minecraft.ChatFormatting.RED));
			} else {
				BlockPos a = PRIMO.remove(p.getUUID());
				if (a == null) {
					PRIMO.put(p.getUUID(), pos.immutable());
					mostra(p, Component.translatable("item.riccos.measuring_rod.first").withStyle(net.minecraft.ChatFormatting.RED));
				} else {
					int x = Math.abs(pos.getX() - a.getX()) + 1, y = Math.abs(pos.getY() - a.getY()) + 1, z = Math.abs(pos.getZ() - a.getZ()) + 1;
					mostra(p, Component.translatable("item.riccos.measuring_rod.result", (long) x * y * z).withStyle(net.minecraft.ChatFormatting.RED));
				}
			}
		}
		p.playSound(SoundEvents.UI_LOOM_SELECT_PATTERN.value(), 0.6F, 1.4F);
		return InteractionResult.SUCCESS;
	}
}
