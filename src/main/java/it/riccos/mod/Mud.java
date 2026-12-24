package it.riccos.mod;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Mattoni di fango colorati (16 colori, con scale, lastre e muretti): si colorano col pennello colorato di Nekoma's Fixed Minecraft. */
public final class Mud {
	/** forma ("", "_stairs", "_slab", "_wall") -> colore -> blocco */
	static final Map<String, Map<String, Block>> COLORATI = new HashMap<>();
	static final String[] FORME = {"", "_stairs", "_slab", "_wall"};

	private Mud() {
	}

	static Identifier id(String n) {
		return Names.id(n);
	}

	static Block registerBlock(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
		Block b = Registry.register(BuiltInRegistries.BLOCK, id(n), f.apply(BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)))));
		Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n))).useBlockDescriptionPrefix()));
		return b;
	}

	/** La forma di un blocco di mattoni di fango (vanilla o colorato), o null se non lo è. */
	static String forma(Block b) {
		if (b == Blocks.MUD_BRICKS) return "";
		if (b == Blocks.MUD_BRICK_STAIRS) return "_stairs";
		if (b == Blocks.MUD_BRICK_SLAB) return "_slab";
		if (b == Blocks.MUD_BRICK_WALL) return "_wall";
		for (String f : FORME) if (COLORATI.get(f).containsValue(b)) return f;
		return null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static BlockState copia(BlockState da, Block a) {
		BlockState s = a.defaultBlockState();
		for (Property p : da.getProperties()) if (s.hasProperty(p)) s = s.setValue(p, da.getValue(p));
		return s;
	}

	public static void register() {
		for (String f : FORME) COLORATI.put(f, new HashMap<>());
		for (DyeColor dc : DyeColor.values()) {
			String c = dc.getSerializedName();
			String n = c + "_mud_bricks";
			Block pieno = registerBlock(n, Block::new, Blocks.MUD_BRICKS);
			COLORATI.get("").put(c, pieno);
			COLORATI.get("_stairs").put(c, registerBlock(c + "_mud_brick_stairs", p -> new StairBlock(pieno.defaultBlockState(), p) {}, Blocks.MUD_BRICK_STAIRS));
			COLORATI.get("_slab").put(c, registerBlock(c + "_mud_brick_slab", SlabBlock::new, Blocks.MUD_BRICK_SLAB));
			COLORATI.get("_wall").put(c, registerBlock(c + "_mud_brick_wall", WallBlock::new, Blocks.MUD_BRICK_WALL));
		}
		// mattoni colorati classici (16 colori), si fanno col pennello sui mattoni vanilla o con 8 mattoni e un colorante
		for (DyeColor dc : DyeColor.values()) {
			String c = dc.getSerializedName();
			Block pieno = registerBlock(c + "_bricks", Block::new, Blocks.BRICKS);
			registerBlock(c + "_brick_stairs", q -> new StairBlock(pieno.defaultBlockState(), q) {}, Blocks.BRICK_STAIRS);
			registerBlock(c + "_brick_slab", SlabBlock::new, Blocks.BRICK_SLAB);
			registerBlock(c + "_brick_wall", WallBlock::new, Blocks.BRICK_WALL);
		}
		// mattoni di terracotta (naturale e 16 colori) e di argilla cruda, con scale, lastre e muretti
		java.util.List<String> pre = new java.util.ArrayList<>(java.util.List.of("terracotta", "clay"));
		for (DyeColor dc : DyeColor.values()) pre.add(dc.getSerializedName() + "_terracotta");
		for (String p : pre) {
			Block base = p.equals("clay") ? Blocks.MUD_BRICKS : Blocks.BRICKS;
			Block pieno = registerBlock(p + "_bricks", Block::new, base);
			registerBlock(p + "_brick_stairs", q -> new StairBlock(pieno.defaultBlockState(), q) {}, p.equals("clay") ? Blocks.MUD_BRICK_STAIRS : Blocks.BRICK_STAIRS);
			registerBlock(p + "_brick_slab", SlabBlock::new, p.equals("clay") ? Blocks.MUD_BRICK_SLAB : Blocks.BRICK_SLAB);
			registerBlock(p + "_brick_wall", WallBlock::new, p.equals("clay") ? Blocks.MUD_BRICK_WALL : Blocks.BRICK_WALL);
		}
		// pennelli colorati nostri (16): pennello + colorante
		for (DyeColor dc : DyeColor.values()) {
			String n = "pennello_" + dc.getSerializedName();
			Registry.register(BuiltInRegistries.ITEM, id(n), new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n))).durability(64)));
		}
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			var st = player.getItemInHand(hand);
			String colore = colorePennello(st.getItem());
			if (colore == null) return InteractionResult.PASS;
			var pos = hit.getBlockPos();
			BlockState s = level.getBlockState(pos);
			// vasi da fiori (vanilla, anche con la pianta): il colore è una proprietà
			if (s.getBlock() instanceof net.minecraft.world.level.block.FlowerPotBlock && s.hasProperty(FlowerPots.COLORE)) {
				int v = DyeColor.byName(colore, DyeColor.WHITE).getId() + 1;
				if (s.getValue(FlowerPots.COLORE) == v) return InteractionResult.PASS;
				if (!level.isClientSide()) {
					level.setBlockAndUpdate(pos, s.setValue(FlowerPots.COLORE, v));
					level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
					if (!player.isCreative()) st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
				}
				return InteractionResult.SUCCESS;
			}
			if (TABELLA.isEmpty()) costruisciTabella();
			// i vasi decorati sono contenitori: si colorano solo da accovacciati
			if (s.getBlock() instanceof net.minecraft.world.level.block.DecoratedPotBlock && !player.isShiftKeyDown()) return InteractionResult.PASS;
			String fam = FAMIGLIA.get(s.getBlock());
			if (fam == null) return InteractionResult.PASS;
			Block nuovo = TABELLA.getOrDefault(fam, Map.of()).get(colore);
			if (nuovo == null || nuovo == s.getBlock()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				// i vasi tengono le piante che hanno dentro
				java.util.List<net.minecraft.world.item.ItemStack> piante = null;
				int eta = 0;
				if (level.getBlockEntity(pos) instanceof Vases2.BE be) {
					piante = new java.util.ArrayList<>(be.piante);
					eta = be.eta;
					be.piante.clear();
				}
				// cartelli: tengono testo e cera; vasi decorati: cocci e contenuto
				net.minecraft.world.level.block.entity.SignText fronte = null, retro = null;
				boolean cera = false;
				net.minecraft.world.level.block.entity.PotDecorations cocci = null;
				net.minecraft.world.item.ItemStack dentro = net.minecraft.world.item.ItemStack.EMPTY;
				var vecchio = level.getBlockEntity(pos);
				if (vecchio instanceof net.minecraft.world.level.block.entity.SignBlockEntity sb) {
					fronte = sb.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
					retro = sb.getText(net.minecraft.world.level.block.entity.SignTextSlot.BACK);
					cera = sb.isWaxed();
				}
				if (vecchio instanceof net.minecraft.world.level.block.entity.DecoratedPotBlockEntity pb) {
					cocci = pb.getDecorations();
					dentro = pb.getTheItem().copy();
					pb.setTheItem(net.minecraft.world.item.ItemStack.EMPTY);
				}
				level.setBlockAndUpdate(pos, copia(s, nuovo));
				var nuovoBe = level.getBlockEntity(pos);
				if (fronte != null && nuovoBe instanceof net.minecraft.world.level.block.entity.SignBlockEntity sb2) {
					sb2.setText(fronte, net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
					sb2.setText(retro, net.minecraft.world.level.block.entity.SignTextSlot.BACK);
					sb2.setWaxed(cera);
				}
				if (cocci != null && nuovoBe instanceof net.minecraft.world.level.block.entity.DecoratedPotBlockEntity pb2) {
					pb2.applyComponentsFromItemStack(net.minecraft.world.level.block.entity.DecoratedPotBlockEntity.createDecoratedPotInstance(cocci));
					pb2.setTheItem(dentro);
					pb2.setChanged();
					level.sendBlockUpdated(pos, nuovoBe.getBlockState(), nuovoBe.getBlockState(), 3);
				}
				if (piante != null && level.getBlockEntity(pos) instanceof Vases2.BE be2) {
					be2.piante.addAll(piante);
					be2.eta = eta;
					be2.refresh();
				}
				level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
				if (!player.isCreative()) st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}

	static final Map<Block, String> FAMIGLIA = new HashMap<>();
	static final Map<String, Map<String, Block>> TABELLA = new HashMap<>();

	static final String[] COLORI;

	static {
		// prima i nomi lunghi, così "light_blue" non viene letto come "blue"
		java.util.List<String> l = new java.util.ArrayList<>();
		for (DyeColor dc : DyeColor.values()) l.add(dc.getSerializedName());
		l.sort((a, b) -> b.length() - a.length());
		COLORI = l.toArray(new String[0]);
	}

	/** Tutti i blocchi che esistono nei 16 colori (vanilla e nostri): lana, tappeti, candele, vetro, cemento, terracotta, pannelli, mattoni, vasi...
	 *  Il colore sta all'inizio (red_wool) o alla fine (fioriera_red); il blocco "base" senza colore, se c'è, si colora anche lui. */
	static void costruisciTabella() {
		Map<String, Map<String, Block>> fam = new HashMap<>();
		for (Block b : BuiltInRegistries.BLOCK) {
			Identifier k = BuiltInRegistries.BLOCK.getKey(b);
			String n = Names.percorso(k);
			for (String c : COLORI) {
				String resto = null;
				if (n.startsWith(c + "_")) resto = n.substring(c.length() + 1);
				else if (n.endsWith("_" + c)) resto = n.substring(0, n.length() - c.length() - 1) + "#";
				if (resto != null) {
					fam.computeIfAbsent(resto, x -> new HashMap<>()).putIfAbsent(c, b);
					break;
				}
			}
		}
		for (var e : fam.entrySet()) {
			if (e.getValue().size() < 12) continue; // niente sabbia rossa, tulipani e simili
			String resto = e.getKey();
			boolean adatto = true;
			for (Block b : e.getValue().values())
				if (b instanceof net.minecraft.world.level.block.BedBlock || b instanceof net.minecraft.world.level.block.ShulkerBoxBlock
					|| b instanceof net.minecraft.world.level.block.AbstractBannerBlock
					|| (b instanceof net.minecraft.world.level.block.EntityBlock && !(b instanceof Vases2.Vaso) && !(b instanceof net.minecraft.world.level.block.SignBlock)
						&& !(b instanceof net.minecraft.world.level.block.DecoratedPotBlock))) adatto = false;
			if (!adatto) continue;
			for (var c : e.getValue().entrySet()) placeIfFree(resto, c.getKey(), c.getValue());
			// il blocco base senza colore (terracotta, mattoni, mattoni di fango, candela, vaso_agricolo...)
			String nomeBase = resto.endsWith("#") ? resto.substring(0, resto.length() - 1) : resto;
			for (String ns : new String[] {"minecraft", "riccos"}) {
				Block b = BuiltInRegistries.BLOCK.getValue(ns.equals("riccos") ? Names.id(nomeBase) : Identifier.fromNamespaceAndPath(ns, nomeBase));
				if (b != null && b != Blocks.AIR && !FAMIGLIA.containsKey(b)) FAMIGLIA.put(b, resto);
			}
		}
		// mattoni di fango e mattoni: la base vanilla ha un nome diverso dalla forma colorata
		base(Blocks.MUD_BRICK_STAIRS, "mud_brick_stairs");
		base(Blocks.MUD_BRICK_SLAB, "mud_brick_slab");
		base(Blocks.MUD_BRICK_WALL, "mud_brick_wall");
		base(Blocks.BRICK_STAIRS, "brick_stairs");
		base(Blocks.BRICK_SLAB, "brick_slab");
		base(Blocks.BRICK_WALL, "brick_wall");
		base(Blocks.DECORATED_POT, "vaso#");
	}

	static void placeIfFree(String fam, String colore, Block b) {
		if (b == null || b == Blocks.AIR) return;
		TABELLA.computeIfAbsent(fam, k -> new HashMap<>()).put(colore, b);
		FAMIGLIA.put(b, fam);
	}

	static void base(Block b, String fam) {
		if (b != null && b != Blocks.AIR && TABELLA.containsKey(fam)) FAMIGLIA.put(b, fam);
	}

	/** Il colore di un pennello: nostro (riccos:pennello_rosso...) o di Nekoma (nekomasfixed:red_dyed_brush). */
	static String colorePennello(Item it) {
		Identifier k = BuiltInRegistries.ITEM.getKey(it);
		if (k.getNamespace().equals("riccos") && Names.percorso(k).startsWith("pennello_")) return Names.percorso(k).substring("pennello_".length());
		if (k.getNamespace().equals("nekomasfixed") && k.getPath().endsWith("_dyed_brush")) return k.getPath().substring(0, k.getPath().length() - "_dyed_brush".length());
		return null;
	}

}
