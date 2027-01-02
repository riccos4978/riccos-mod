package it.riccos.mod;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

/**
 * Comando di prova: /riccosmappa x z lato passo
 * Disegna dal rumore (senza generare i chunk) la mappa delle altezze con l'acqua, dei biomi e della weirdness,
 * nella cartella "mappe" del server. Serve a provare la forma del terreno in pochi minuti.
 */
public final class MappaRumore {
	private MappaRumore() {
	}

	public static void register() {
		// senza argomenti (in questa versione i tipi di brigadier non sono accettati): legge "x z lato passo" da mappa.txt
		CommandRegistrationCallback.EVENT.register((d, ctx, sel) -> d.register(Commands.literal("riccosmappa").executes(c -> {
			int x = 0, z = 0, lato = 2048, passo = 8;
			try {
				String[] t = java.nio.file.Files.readString(java.nio.file.Path.of("mappa.txt")).trim().split("\\s+");
				x = Integer.parseInt(t[0]); z = Integer.parseInt(t[1]); lato = Integer.parseInt(t[2]); passo = Integer.parseInt(t[3]);
				ESATTO = t.length > 4 && t[4].equals("1");
			} catch (Exception e) {
				ColoriEstesi.LOG.warn("[riccos] mappa.txt mancante, uso i valori di base");
			}
			ServerLevel l = c.getSource().getServer().overworld();
			int fx = x, fz = z, fl = lato, fp = passo;
			new Thread(() -> disegna(l, fx, fz, fl, fp), "riccos-mappa").start();
			c.getSource().sendSuccess(() -> Component.literal("mappa in corso"), false);
			return 1;
		})));
	}

	static volatile boolean ESATTO;

	static int coloreBioma(String n) {
		switch (n) {
			case "minecraft:river": return 0x2860F0;
			case "minecraft:frozen_river": return 0x90B0F0;
			case "riccos:lake": return 0xFF3030;
			case "minecraft:ocean": case "minecraft:lukewarm_ocean": case "minecraft:warm_ocean": case "minecraft:cold_ocean": return 0x102070;
			case "minecraft:deep_ocean": case "minecraft:deep_lukewarm_ocean": case "minecraft:deep_cold_ocean": case "minecraft:deep_frozen_ocean": case "minecraft:frozen_ocean": return 0x081040;
			case "minecraft:beach": return 0xE8DCA0;
			case "minecraft:plains": return 0x8CC85A;
			case "minecraft:forest": return 0x287828;
			default:
				int h = n.hashCode();
				return ((60 + ((h >> 16) & 255) % 160) << 16) | ((60 + ((h >> 8) & 255) % 160) << 8) | (60 + (h & 255) % 160);
		}
	}

	static int coloreAltezza(int h, int mare) {
		if (h < mare - 1) {   // h è la y del blocco in cima: a mare-1 è terra a filo dell acqua, asciutta
			int p = Math.min(30, mare - h);
			int b = 230 - p * 5;
			return (30 << 16) | ((70 + 60 * (30 - p) / 30) << 8) | Math.max(60, b);
		}
		int s = h - mare;
		int r, g, b;
		if (s < 20) { r = 80 + s * 2; g = 160 - s; b = 60; }
		else if (s < 50) { r = 120 + (s - 20) * 2; g = 140 - (s - 20); b = 70; }
		else if (s < 100) { r = 140; g = 140; b = 140 + (s - 50) / 3; }
		else { r = 240; g = 240; b = 245; }
		// curve di livello ogni 8 blocchi
		if (s % 8 == 0) { r = r * 85 / 100; g = g * 85 / 100; b = b * 85 / 100; }
		return (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
	}

	static void disegna(ServerLevel l, int x0, int z0, int lato, int passo) {
		long t0 = System.currentTimeMillis();
		try {
			var src = l.getChunkSource();
			var gen = src.getGenerator();
			var rs = src.randomState();
			int mare = l.getSeaLevel();
			FiumiMod.STATO.set(rs);
			// lo stesso risolutore del gioco, con i laghi e senza i pezzetti
			var bio = FiumiMod.avvolgi(gen.getBiomeSource().createUncachedResolver(rs), gen.getBiomeSource());
			var router = gen instanceof NoiseBasedChunkGenerator n ? n.generatorSettings().value().noiseRouter() : null;
			var ridges = router == null ? null : router.ridges();
			var sup = router == null ? null : router.chunkSurfaceLevel();
			int n = lato / passo;
			// per tarare: valore medio di "offset" per ogni altezza del terreno
			net.minecraft.world.level.levelgen.densityfunction.DensityFunction off = l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DENSITY_FUNCTION)
				.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DENSITY_FUNCTION, net.minecraft.resources.Identifier.withDefaultNamespace("overworld/offset"))).map(h -> (net.minecraft.world.level.levelgen.densityfunction.DensityFunction) h.value()).orElse(null);
			double[] somma = new double[400];
			int[] quanti = new int[400];
			BufferedImage alt = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
			BufferedImage bi = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
			BufferedImage we = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
			Map<String, Integer> conta = new HashMap<>();
			java.util.List<String> nomi = new java.util.ArrayList<>();
			int[][] griglia = new int[n][n];
			int[][] altezze = new int[n][n];
			int[][][] masc = new int[4][n][n];
			net.minecraft.world.level.levelgen.densityfunction.DensityFunction[] mf = new net.minecraft.world.level.levelgen.densityfunction.DensityFunction[4];
			String[] mn = {"lake_mask", "lagoon_mask", "trench_mask", "dbg_continents"};
			for (int q = 0; q < 4; q++) {
				final String nm = mn[q];
				mf[q] = l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DENSITY_FUNCTION)
					.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DENSITY_FUNCTION, Names.id(nm))).map(h -> (net.minecraft.world.level.levelgen.densityfunction.DensityFunction) h.value()).orElse(null);
			}
			for (int i = 0; i < n; i++)
				for (int j = 0; j < n; j++) {
					if (j == 0 && i % 64 == 0) ColoriEstesi.LOG.info("[riccos] mappa: riga {} di {}", i, n);
					int x = x0 - lato / 2 + i * passo, z = z0 - lato / 2 + j * passo;
					// altezza approssimata del terreno (un solo valore per colonna: veloce); esatta solo se manca il router
					int h = sup != null && !ESATTO ? (int) Math.floor(rs.sampleBlockValueUncached(sup, x, 0, z)) : gen.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, l, rs);
					alt.setRGB(i, j, coloreAltezza(h, mare));
					altezze[j][i] = h;
					for (int q = 0; q < 4; q++) if (mf[q] != null) masc[q][j][i] = (int) Math.round(100 * rs.sampleBlockValueUncached(mf[q], x, 0, z));
					if (off != null && h > -64 && h < 330) {
						somma[h + 64] += rs.sampleBlockValueUncached(off, x, 0, z);
						quanti[h + 64]++;
					}
					Holder<Biome> b = bio.getNoiseBiome(x >> 2, Math.max(h, mare) >> 2, z >> 2);
					String nome = b.unwrapKey().map(k -> k.identifier().toString()).orElse("?");
					conta.merge(nome, 1, Integer::sum);
					int id = nomi.indexOf(nome);
					if (id < 0) { id = nomi.size(); nomi.add(nome); }
					griglia[j][i] = id;
					bi.setRGB(i, j, coloreBioma(nome));
					if (ridges != null) {
						float w = rs.sampleBlockValueUncached(ridges, x, 0, z);
						int v = (int) Math.max(0, Math.min(255, 128 + w * 127));
						we.setRGB(i, j, Math.abs(w) < 0.05 ? 0xFF0000 : (v << 16) | (v << 8) | v);
					}
				}
			File dir = new File("mappe");
			dir.mkdirs();
			javax.imageio.ImageIO.write(alt, "png", new File(dir, "altezze.png"));
			javax.imageio.ImageIO.write(bi, "png", new File(dir, "biomi.png"));
			javax.imageio.ImageIO.write(we, "png", new File(dir, "weirdness.png"));
			StringBuilder sb = new StringBuilder();
			conta.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).forEach(e -> sb.append(e.getKey()).append(' ').append(e.getValue()).append('\n'));
			java.nio.file.Files.writeString(new File(dir, "biomi.txt").toPath(), sb.toString());
			StringBuilder sa = new StringBuilder();
			for (int[] riga : altezze) {
				for (int k = 0; k < n; k++) sa.append(k == 0 ? "" : " ").append(riga[k]);
				sa.append('\n');
			}
			java.nio.file.Files.writeString(new File(dir, "altezze.txt").toPath(), sa.toString());
			for (int q = 0; q < 4; q++) {
				StringBuilder sm = new StringBuilder();
				for (int[] riga : masc[q]) {
					for (int k = 0; k < n; k++) sm.append(k == 0 ? "" : " ").append(riga[k]);
					sm.append('\n');
				}
				java.nio.file.Files.writeString(new File(dir, mn[q] + ".txt").toPath(), sm.toString());
			}
			StringBuilder sg = new StringBuilder(String.join(",", nomi)).append('\n');
			for (int[] riga : griglia) {
				for (int k = 0; k < n; k++) sg.append(k == 0 ? "" : " ").append(riga[k]);
				sg.append('\n');
			}
			java.nio.file.Files.writeString(new File(dir, "griglia.txt").toPath(), sg.toString());
			StringBuilder so = new StringBuilder();
			for (int k = 0; k < 400; k++) if (quanti[k] > 0) so.append(k - 64).append(' ').append(String.format("%.4f", somma[k] / quanti[k])).append(' ').append(quanti[k]).append('\n');
			java.nio.file.Files.writeString(new File(dir, "offset.txt").toPath(), so.toString());
			ColoriEstesi.LOG.info("[riccos] mappa fatta in {} s", (System.currentTimeMillis() - t0) / 1000);
		} catch (Throwable e) {
			ColoriEstesi.LOG.error("[riccos] mappa non riuscita", e);
		}
	}
}
