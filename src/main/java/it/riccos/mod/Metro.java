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
 * (i due blocchi compresi): lunghezza, altezza, larghezza, blocchi in tutto e distanza in linea d'aria.
 * Accovacciato azzera la misura.
 */
public class Metro extends Item {
	/** primo punto di ogni giocatore; non serve salvarlo, una misura dura pochi secondi */
	static final Map<UUID, BlockPos> PRIMO = new HashMap<>();

	public Metro(Properties p) {
		super(p.stacksTo(1));
	}

	public static void register() {
		Flowers.registerItem("measuring_rod", new Metro(Flowers.ip("measuring_rod")));
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Player p = ctx.getPlayer();
		if (p == null) return InteractionResult.PASS;
		if (!ctx.getLevel().isClientSide()) {
			BlockPos pos = ctx.getClickedPos();
			if (p.isShiftKeyDown()) {
				PRIMO.remove(p.getUUID());
				p.sendOverlayMessage(Component.translatable("item.riccos.measuring_rod.reset"));
			} else {
				BlockPos a = PRIMO.remove(p.getUUID());
				if (a == null) {
					PRIMO.put(p.getUUID(), pos.immutable());
					p.sendOverlayMessage(Component.translatable("item.riccos.measuring_rod.first", pos.getX(), pos.getY(), pos.getZ()));
				} else {
					int x = Math.abs(pos.getX() - a.getX()) + 1, y = Math.abs(pos.getY() - a.getY()) + 1, z = Math.abs(pos.getZ() - a.getZ()) + 1;
					double dist = Math.sqrt(a.distSqr(pos));
					p.sendOverlayMessage(Component.translatable("item.riccos.measuring_rod.result", x, y, z, (long) x * y * z,
						String.format(java.util.Locale.ROOT, "%.1f", dist)));
				}
			}
		}
		p.playSound(SoundEvents.UI_LOOM_SELECT_PATTERN.value(), 0.6F, 1.4F);
		return InteractionResult.SUCCESS;
	}
}
