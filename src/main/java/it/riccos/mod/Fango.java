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
public final class Fango {
	/** forma ("", "_stairs", "_slab", "_wall") -> colore -> blocco */
	static final Map<String, Map<String, Block>> COLORATI = new HashMap<>();
	static final String[] FORME = {"", "_stairs", "_slab", "_wall"};

	private Fango() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	static Block blocco(String n, java.util.function.Function<BlockBehaviour.Properties, Block> f, Block base) {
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

	public static void registra() {
		for (String f : FORME) COLORATI.put(f, new HashMap<>());
		for (DyeColor dc : DyeColor.values()) {
			String c = dc.getSerializedName();
			String n = c + "_mud_bricks";
			Block pieno = blocco(n, Block::new, Blocks.MUD_BRICKS);
			COLORATI.get("").put(c, pieno);
			COLORATI.get("_stairs").put(c, blocco(c + "_mud_brick_stairs", p -> new StairBlock(pieno.defaultBlockState(), p) {}, Blocks.MUD_BRICK_STAIRS));
			COLORATI.get("_slab").put(c, blocco(c + "_mud_brick_slab", SlabBlock::new, Blocks.MUD_BRICK_SLAB));
			COLORATI.get("_wall").put(c, blocco(c + "_mud_brick_wall", WallBlock::new, Blocks.MUD_BRICK_WALL));
		}
		// mattoni di terracotta (naturale e 16 colori) e di argilla cruda, con scale, lastre e muretti
		java.util.List<String> pre = new java.util.ArrayList<>(java.util.List.of("terracotta", "clay"));
		for (DyeColor dc : DyeColor.values()) pre.add(dc.getSerializedName() + "_terracotta");
		for (String p : pre) {
			Block base = p.equals("clay") ? Blocks.MUD_BRICKS : Blocks.BRICKS;
			Block pieno = blocco(p + "_bricks", Block::new, base);
			blocco(p + "_brick_stairs", q -> new StairBlock(pieno.defaultBlockState(), q) {}, p.equals("clay") ? Blocks.MUD_BRICK_STAIRS : Blocks.BRICK_STAIRS);
			blocco(p + "_brick_slab", SlabBlock::new, p.equals("clay") ? Blocks.MUD_BRICK_SLAB : Blocks.BRICK_SLAB);
			blocco(p + "_brick_wall", WallBlock::new, p.equals("clay") ? Blocks.MUD_BRICK_WALL : Blocks.BRICK_WALL);
		}
		// pennello colorato di Nekoma: "nekomasfixed:<colore>_dyed_brush"
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			var st = player.getItemInHand(hand);
			Identifier k = BuiltInRegistries.ITEM.getKey(st.getItem());
			if (!k.getNamespace().equals("nekomasfixed") || !k.getPath().endsWith("_dyed_brush")) return InteractionResult.PASS;
			String colore = k.getPath().substring(0, k.getPath().length() - "_dyed_brush".length());
			BlockState s = level.getBlockState(hit.getBlockPos());
			String f = forma(s.getBlock());
			if (f == null) return InteractionResult.PASS;
			Block nuovo = COLORATI.get(f).get(colore);
			if (nuovo == null || nuovo == s.getBlock()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				level.setBlockAndUpdate(hit.getBlockPos(), copia(s, nuovo));
				level.playSound(null, hit.getBlockPos(), SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
				if (!player.isCreative()) st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
