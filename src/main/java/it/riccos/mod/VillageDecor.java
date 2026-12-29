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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Arreda le case dei villaggi vanilla mentre si generano: persiane aperte o fioriere fuori dalle finestre,
 * candelabri al posto delle torce dentro casa, lampadari al posto delle lanterne appese, qualche vaso negli angoli.
 * Nei villaggi zombie le candele sono spente.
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

	static Rotation inversa(Rotation r) {
		return switch (r) {
			case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
			case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
			default -> r;
		};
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
		Rotation inv = inversa(settings.getRotation());
		List<StructureBlockInfo> out = new ArrayList<>(processed);
		Map<BlockPos, CompoundTag> nbt = new HashMap<>();
		Map<BlockPos, BlockState> nuovi = new HashMap<>();
		String[] col = colori();

		// 1. finestre: per ogni vetro con dentro la casa e fuori l'aperto
		String legno = legno();
		Block persiana = legno == null ? null : blocco(legno + "_shutter");
		boolean conPersiane = persiana != null && r.nextFloat() < 0.75F;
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
				else if (fioriera != null && !vetro(m.get(p.below())) && r.nextFloat() < 0.7F) {
					nuovi.put(s, fioriera.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, inv.rotate(d)));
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
			nuovi.put(p, persiana.defaultBlockState().setValue(Shutters.FACING, inv.rotate(f)).setValue(Shutters.HALF, h)
				.setValue(Shutters.DOPPIA, dop).setValue(Shutters.OPEN, posto ? 2 : 1));
		}

		// 2. dentro casa: candelabri, lampadari, vasi negli angoli
		String colLuce = col[r.nextInt(col.length)];
		Block candelabro = blocco(colLuce.equals("terracotta") ? "candelabra" : colLuce + "_candelabra");
		if (candelabro == null) candelabro = blocco("candelabra");
		Block lampadario = blocco(colLuce.equals("terracotta") ? "chandelier" : colLuce + "_chandelier");
		if (lampadario == null) lampadario = blocco("chandelier");
		int vasi = r.nextInt(3);
		for (Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
			BlockPos p = e.getKey();
			BlockState s = e.getValue();
			if (candelabro != null && (s.is(Blocks.WALL_TORCH) || s.is(Blocks.TORCH)) && dentro(m, p) && r.nextFloat() < 0.6F) {
				BlockState c = candelabro.defaultBlockState().setValue(CandelabraBlock.LIT, !zombie);
				if (s.is(Blocks.WALL_TORCH)) c = c.setValue(CandelabraBlock.MURO, true).setValue(CandelabraBlock.FACING, s.getValue(WallTorchBlock.FACING));
				else c = c.setValue(CandelabraBlock.FACING, Direction.from2DDataValue(r.nextInt(4)));
				nuovi.put(p, c);
			} else if (lampadario != null && s.getBlock() instanceof LanternBlock && s.getValue(LanternBlock.HANGING) && dentro(m, p) && r.nextFloat() < 0.6F) {
				BlockState c = lampadario.defaultBlockState();
				if (c.hasProperty(BlockStateProperties.LIT)) c = c.setValue(BlockStateProperties.LIT, !zombie);
				nuovi.put(p, c);
			}
		}
		if (vasi > 0) {
			List<BlockPos> angoli = new ArrayList<>();
			for (Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
				BlockPos p = e.getKey();
				if (!vuoto(e.getValue()) || !pieno(m.get(p.below())) || !vuoto(m.get(p.above())) || nuovi.containsKey(p)) continue;
				boolean ns = pieno(m.get(p.north())) || pieno(m.get(p.south())), eo = pieno(m.get(p.east())) || pieno(m.get(p.west()));
				if (ns && eo && dentro(m, p)) angoli.add(p);
			}
			angoli.sort(java.util.Comparator.comparingLong(BlockPos::asLong));
			for (int i = 0; i < vasi && !angoli.isEmpty(); i++) {
				BlockPos p = angoli.remove(r.nextInt(angoli.size()));
				String c = col[r.nextInt(col.length)];
				Block v = blocco((c.equals("terracotta") ? "orange" : c) + "_vase");
				if (v != null) nuovi.put(p, v.defaultBlockState());
			}
		}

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
