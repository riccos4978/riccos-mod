package it.riccos.mod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Vasi casuali nelle strutture (case del vasaio): ogni vaso resta del suo tipo e nella sua direzione,
 * ma diventa crudo, cotto o cotto colorato a caso. I vasi salvati crudi (fuori, dove li stanno facendo)
 * restano crudi più spesso; quelli salvati cotti (dentro, vicino al forno) restano cotti più spesso.
 */
public class VasiCasuali extends StructureProcessor {
	public static final MapCodec<VasiCasuali> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Codec.FLOAT.optionalFieldOf("crudi_restano_crudi", 0.75F).forGetter(p -> p.crudiCrudi),
			Codec.FLOAT.optionalFieldOf("cotti_restano_cotti", 0.85F).forGetter(p -> p.cottiCotti),
			Codec.FLOAT.optionalFieldOf("colorati", 0.65F).forGetter(p -> p.colorati)
	).apply(i, VasiCasuali::new));
	public static StructureProcessorType<VasiCasuali> TIPO;

	static final String[] COLORI = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
			"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

	final float crudiCrudi, cottiCotti, colorati;

	public VasiCasuali(float crudiCrudi, float cottiCotti, float colorati) {
		this.crudiCrudi = crudiCrudi;
		this.cottiCotti = cottiCotti;
		this.colorati = colorati;
	}

	public static void registra() {
		TIPO = Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, Identifier.fromNamespaceAndPath("riccos", "vasi_casuali"), () -> CODEC);
	}

	static Block b(String ns, String path) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(ns, path));
	}

	/** Famiglia del vaso: 0 decorato, 1 agricolo, 2 fioriera, 3 da fiori; -1 se non è un vaso. */
	static int famiglia(Block blocco) {
		Identifier id = BuiltInRegistries.BLOCK.getKey(blocco);
		String p = id.getPath();
		if (blocco == Blocks.DECORATED_POT || blocco == Blocks.FLOWER_POT) return blocco == Blocks.FLOWER_POT ? 3 : 0;
		if (!id.getNamespace().equals("riccos")) return -1;
		if (p.equals("vaso_crudo")) return 0;
		if (p.equals("vaso_fiori_crudo")) return 3;
		if (p.startsWith("vaso_agricolo")) return 1;
		if (p.startsWith("fioriera")) return 2;
		for (String c : COLORI) if (p.equals("vaso_" + c)) return 0;
		return -1;
	}

	static boolean crudo(Block blocco) {
		return BuiltInRegistries.BLOCK.getKey(blocco).getPath().endsWith("_crudo");
	}

	@Override
	public StructureBlockInfo processBlock(LevelReader level, BlockPos origine, BlockPos centro, StructureBlockInfo originale, StructureBlockInfo info, StructurePlaceSettings settings) {
		Block blocco = info.state().getBlock();
		int fam = famiglia(blocco);
		if (fam < 0) return info;
		RandomSource r = settings.getRandom(info.pos());
		boolean eraCrudo = crudo(blocco);
		boolean diventaCrudo = eraCrudo ? r.nextFloat() < crudiCrudi : r.nextFloat() >= cottiCotti;
		String colore = r.nextFloat() < colorati ? COLORI[r.nextInt(COLORI.length)] : null;
		BlockState nuovo;
		if (fam == 3) {
			if (diventaCrudo) nuovo = b("riccos", "vaso_fiori_crudo").defaultBlockState();
			else {
				int c = 0;
				if (colore != null) for (int k = 0; k < COLORI.length; k++) if (COLORI[k].equals(colore)) c = k + 1;
				nuovo = Blocks.FLOWER_POT.defaultBlockState();
				if (nuovo.hasProperty(VasiFiori.COLORE)) nuovo = nuovo.setValue(VasiFiori.COLORE, c);
			}
		} else {
			String base = fam == 0 ? "vaso" : fam == 1 ? "vaso_agricolo" : "fioriera";
			Block nb;
			if (diventaCrudo) nb = b("riccos", base + "_crudo");
			else if (colore != null) nb = b("riccos", base + "_" + colore);
			else nb = fam == 0 ? Blocks.DECORATED_POT : b("riccos", base);
			nuovo = nb.withPropertiesOf(info.state());
		}
		if (nuovo.getBlock() == blocco && nuovo.equals(info.state())) return info;
		return new StructureBlockInfo(info.pos(), nuovo, null);
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return TIPO;
	}
}
