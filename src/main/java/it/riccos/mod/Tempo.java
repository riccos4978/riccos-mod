package it.riccos.mod;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/**
 * Misura del lag della generazione: /riccostempo genera 12x12 chunk nuovi (ogni volta in un posto diverso)
 * e scrive nel log quanto ci ha messo, quanto tempo va nei biomi della mod e nelle feature più lente.
 */
public final class Tempo {
	private Tempo() {
	}

	static volatile boolean ATTIVO;
	static final java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicLong> NANO = new java.util.concurrent.ConcurrentHashMap<>();
	private static int giro;

	static void aggiungi(String n, long ns) {
		NANO.computeIfAbsent(n, k -> new java.util.concurrent.atomic.AtomicLong()).addAndGet(ns);
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((d, ctx, sel) -> d.register(Commands.literal("riccostempo").executes(c -> {
			ServerLevel l = c.getSource().getServer().overworld();
			NANO.clear();
			ATTIVO = true;
			int x0 = (3000 + 160 * giro) , z0 = (2000 + 97 * giro);
			giro++;
			long t0 = System.nanoTime();
			for (int i = 0; i < 12; i++)
				for (int j = 0; j < 12; j++) l.getChunk(x0 + i, z0 + j);
			long tot = System.nanoTime() - t0;
			ATTIVO = false;
			StringBuilder sb = new StringBuilder("[riccos] tempo: 144 chunk in " + tot / 1_000_000 + " ms");
			NANO.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue().get(), a.getValue().get())).limit(15)
				.forEach(e -> sb.append("\n[riccos]   ").append(e.getKey()).append(": ").append(e.getValue().get() / 1_000_000).append(" ms"));
			ColoriEstesi.LOG.info(sb.toString());
			c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
			return 1;
		})));
	}
}
