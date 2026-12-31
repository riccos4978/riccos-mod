package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Le case dei villaggi vanilla prendono le persiane: ogni vetro che dà sull'esterno ha la sua persiana aperta,
 * del legno del villaggio. Il resto della casa resta vanilla.
 */
public class VillageDecor implements StructureProcessor {
	static final MapCodec<VillageDecor> CODEC = MapCodec.unit(() -> new VillageDecor("plains", false));

	final String tipo;
	final boolean zombie;

	public VillageDecor(String tipo, boolean zombie) {
		this.tipo = tipo;
		this.zombie = zombie;
	}

	public static void register() {
		Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, Names.id("village_decor"), CODEC);
	}

	/** Il processore giusto per un pezzo di villaggio vanilla, o null se non è una casa. */
	public static VillageDecor per(net.minecraft.resources.Identifier t) {
		if (!t.getNamespace().equals("minecraft")) return null;
		String p = t.getPath();
		if (!p.startsWith("village/") || !p.contains("/houses/")) return null;
		String[] s = p.split("/");
		return new VillageDecor(s[1], p.contains("/zombie/"));
	}

	/** L'aria della casa: il filtro dei villaggi la scarta subito dopo di noi, quindi ce la segniamo qui. */
	final java.util.Set<BlockPos> aria = new java.util.HashSet<>();

	@Override
	public StructureBlockInfo processBlock(net.minecraft.world.level.LevelReader l, BlockPos offset, BlockPos pivot, BlockPos orig, StructureBlockInfo info,
		StructurePlaceSettings settings) {
		if (info.state().isAir()) aria.add(info.pos());
		return info;
	}

	/** Serve tutta la casa, non solo il pezzo del chunk che si sta generando. */
	@Override
	public boolean evaluatesEntirePieceState() {
		return true;
	}

	@Override
	public MapCodec<? extends StructureProcessor> codec() {
		return CODEC;
	}

	String legno() {
		return switch (tipo) {
			case "plains" -> "oak";
			case "taiga", "snowy" -> "spruce";
			case "savanna" -> "acacia";
			default -> null; // deserto: niente legno, niente persiane
		};
	}

	String[] colori() {
		return switch (tipo) {
			case "desert" -> new String[] {"orange", "ochre", "cream", "white", "brown"};
			case "savanna" -> new String[] {"orange", "red", "ochre", "brown", "bordeaux"};
			case "snowy" -> new String[] {"light_blue", "white", "blue", "lilac", "cyan"};
			case "taiga" -> new String[] {"brown", "forest", "sage", "bordeaux", "green"};
			default -> new String[] {"white", "red", "yellow", "light_blue", "coral", "sage", "terracotta"};
		};
	}

	static Block blocco(String n) {
		return BuiltInRegistries.BLOCK.getOptional(Names.id(n)).orElse(null);
	}

	static boolean pieno(BlockState s) {
		return s != null && s.canOcclude();
	}

	static boolean vetro(BlockState s) {
		if (s == null || s.isAir()) return false;
		String n = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
		return n.endsWith("glass_pane") || n.endsWith("glass") && !n.contains("tinted");
	}

	static boolean vuoto(BlockState s) {
		return s != null && s.isAir();
	}

	/** Da qui in direzione d: si esce dal pezzo prima di trovare un muro? */
	static boolean esce(Map<BlockPos, BlockState> m, BlockPos p, Direction d) {
		for (int i = 1; i <= 16; i++) {
			BlockState s = m.get(p.relative(d, i));
			if (s == null) return true;
			if (pieno(s)) return false;
		}
		return false;
	}

	/** Chiuso da muri in tutte e quattro le direzioni e con un tetto sopra: è dentro casa. */
	static boolean dentro(Map<BlockPos, BlockState> m, BlockPos p) {
		for (Direction d : Direction.Plane.HORIZONTAL) if (esce(m, p, d)) return false;
		return !esce(m, p, Direction.UP);
	}

	@Override
	public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos offset, BlockPos pivot, List<StructureBlockInfo> original,
		List<StructureBlockInfo> processed, StructurePlaceSettings settings) {
		// la forma della casa si legge dalla lista originale: nei villaggi l'aria viene tolta dopo,
		// e senza l'aria non si capisce dove sono il dentro e il fuori
		Map<BlockPos, BlockState> m = new HashMap<>();
		for (BlockPos a : aria) m.put(a, Blocks.AIR.defaultBlockState());
		for (StructureBlockInfo b : original) m.put(b.pos(), b.state());
		Map<BlockPos, Integer> indice = new HashMap<>();
		for (int i = 0; i < processed.size(); i++) {
			m.put(processed.get(i).pos(), processed.get(i).state());
			indice.put(processed.get(i).pos(), i);
		}
		// stessa casa = stessi arredi, in qualunque chunk venga piazzata
		RandomSource r = RandomSource.create(offset.asLong() * 31 + 7);
		// i blocchi arrivano già girati come la casa: le direzioni sono quelle del mondo
		List<StructureBlockInfo> out = new ArrayList<>(processed);
		Map<BlockPos, CompoundTag> nbt = new HashMap<>();
		Map<BlockPos, BlockState> nuovi = new HashMap<>();
		String[] col = colori();

		// 1. finestre: per ogni vetro con dentro la casa e fuori l'aperto
		String legno = legno();
		Block persiana = legno == null ? null : blocco(legno + "_shutter");
		boolean conPersiane = persiana != null;   // ogni vetro che può avere la persiana la ha
		String colFior = col[r.nextInt(col.length)];
		Block fioriera = blocco(colFior.equals("terracotta") ? "planter" : colFior + "_planter");
		if (fioriera == null) fioriera = blocco("planter");
		List<Block> fiori = fiori(r);
		Map<BlockPos, Direction> persiane = new HashMap<>();
		for (Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
			if (!vetro(e.getValue())) continue;
			BlockPos p = e.getKey();
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos s = p.relative(d);
				if (!vuoto(m.get(s)) || !esce(m, s, d) || esce(m, p, d.getOpposite())) continue;
				if (conPersiane) persiane.put(s, d.getOpposite());
				else if (false) {
					nuovi.put(s, fioriera.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d));
					CompoundTag t = new CompoundTag();
					int n = 1 + r.nextInt(3);
					for (int i = 0; i < n; i++) {
						Block f = fiori.get(r.nextInt(fiori.size()));
						ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), new ItemStack(f.asItem()))
							.result().ifPresent(tag -> t.put("p" + t.size(), tag));
					}
					nbt.put(s, t);
				}
				break;
			}
		}
		for (Map.Entry<BlockPos, Direction> e : persiane.entrySet()) {
			BlockPos p = e.getKey();
			Direction f = e.getValue();
			boolean su = f == persiane.get(p.above()), giu = f == persiane.get(p.below());
			Shutters.Pos h = su && giu ? Shutters.Pos.MIDDLE : su ? Shutters.Pos.LOWER : giu ? Shutters.Pos.UPPER : Shutters.Pos.NORMAL;
			Shutters.Doppia dop = f == persiane.get(p.relative(f.getCounterClockWise())) ? Shutters.Doppia.LEFT
				: f == persiane.get(p.relative(f.getClockWise())) ? Shutters.Doppia.RIGHT : Shutters.Doppia.NONE;
			// aperte del tutto (contro il muro) se ai lati c'è posto, se no a metà
			boolean posto = (dop == Shutters.Doppia.RIGHT || !pieno(m.get(p.relative(f.getClockWise()))))
				&& (dop == Shutters.Doppia.LEFT || !pieno(m.get(p.relative(f.getCounterClockWise()))));
			nuovi.put(p, persiana.defaultBlockState().setValue(Shutters.FACING, f).setValue(Shutters.HALF, h)
				.setValue(Shutters.DOPPIA, dop).setValue(Shutters.OPEN, posto ? 2 : 1));
		}

		// dentro casa niente: torce e lanterne restano quelle vanilla

		for (Map.Entry<BlockPos, BlockState> e : nuovi.entrySet()) {
			Integer i = indice.get(e.getKey());
			StructureBlockInfo info = new StructureBlockInfo(e.getKey(), e.getValue(), nbt.get(e.getKey()));
			if (i != null) out.set(i, info);
			else out.add(info);
		}
		return out;
	}

	/** Fiori per le fioriere: metà della mod e metà vanilla, tutti fiori piccoli. */
	static List<Block> fiori(RandomSource r) {
		List<Block> mod = new ArrayList<>(), van = new ArrayList<>();
		for (var h : BuiltInRegistries.BLOCK.getTagOrEmpty(BlockTags.SMALL_FLOWERS)) {
			Block b = h.value();
			if (b instanceof FlowerBedBlock || !(b.asItem() instanceof BlockItem)) continue;
			if (b == Blocks.WITHER_ROSE || b == Blocks.TORCHFLOWER || b == Blocks.CLOSED_EYEBLOSSOM || b == Blocks.OPEN_EYEBLOSSOM) continue;
			(BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("minecraft") ? van : mod).add(b);
		}
		mod.sort(java.util.Comparator.comparing(b -> BuiltInRegistries.BLOCK.getKey(b).toString()));
		van.sort(java.util.Comparator.comparing(b -> BuiltInRegistries.BLOCK.getKey(b).toString()));
		List<Block> out = new ArrayList<>();
		// ogni casa ha 3 fiori suoi, così le fioriere della stessa casa si somigliano
		for (int i = 0; i < 3; i++) {
			List<Block> da = (i % 2 == 0 && !mod.isEmpty()) || van.isEmpty() ? mod : van;
			if (!da.isEmpty()) out.add(da.get(r.nextInt(da.size())));
		}
		if (out.isEmpty()) out.add(Blocks.POPPY);
		return out;
	}
}
