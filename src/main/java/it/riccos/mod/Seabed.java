package it.riccos.mod;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseCoralPlantBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Map;

/** Fondali dei mari caldi: ricci che pungono, spugne di mare colorate, e la spugna per lavare via il muschio. */
public final class Seabed {
	private Seabed() {
	}

	public static final String[] COLORI_SPUGNA = {"yellow", "orange", "red", "purple", "light_blue", "pink", "lime"};
	static Block RICCIO;
	static Item SPUGNA, SPUGNA_BAGNATA;
	/** Usi della spugna bagnata senza incantesimo, e quanti ne aggiunge ogni livello di Assorbenza. */
	static final int USI = 24, USI_PER_LIVELLO = 12;
	static final ResourceKey<Enchantment> ASSORBENZA = ResourceKey.create(Registries.ENCHANTMENT, Names.id("absorbency"));

	/** Riccio di mare: sta sul fondo come un corallo e punge chi ci passa sopra. */
	public static class SeaUrchinBlock extends BaseCoralPlantBlock {
		public SeaUrchinBlock(Properties p) {
			super(p);
		}

		@Override
		protected void entityInside(BlockState s, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier fx, boolean primo) {
			if (!(level instanceof ServerLevel sl) || !(e instanceof LivingEntity le)) return;
			// come il cespuglio di bacche: punge solo se ti muovi, e non punge i pesci
			if (le.getKnownMovement().horizontalDistanceSqr() < 1.0E-5 || e.getType().builtInRegistryHolder().is(net.minecraft.tags.EntityTypeTags.AQUATIC)) return;
			e.hurtServer(sl, sl.damageSources().sweetBerryBush(), 1.0F);
		}
	}

	/** I blocchi col muschio e la loro versione pulita. */
	static final Map<Block, Block> PULITI = Map.ofEntries(
		Map.entry(Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE),
		Map.entry(Blocks.MOSSY_COBBLESTONE_STAIRS, Blocks.COBBLESTONE_STAIRS),
		Map.entry(Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.COBBLESTONE_SLAB),
		Map.entry(Blocks.MOSSY_COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL),
		Map.entry(Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS),
		Map.entry(Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.STONE_BRICK_STAIRS),
		Map.entry(Blocks.MOSSY_STONE_BRICK_SLAB, Blocks.STONE_BRICK_SLAB),
		Map.entry(Blocks.MOSSY_STONE_BRICK_WALL, Blocks.STONE_BRICK_WALL),
		Map.entry(Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.INFESTED_STONE_BRICKS));

	static int usiMassimi(Level l, ItemStack st) {
		var h = l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(ASSORBENZA);
		int liv = h.map(x -> EnchantmentHelper.getItemEnchantmentLevel(x, st)).orElse(0);
		return USI + USI_PER_LIVELLO * liv;
	}

	/** Spugna asciutta: non pulisce, va prima bagnata in acqua o in un calderone. */
	public static class CleaningSponge extends Item {
		public CleaningSponge(Properties p) {
			super(p);
		}

		static ItemStack bagna(Level l, ItemStack asciutta) {
			ItemStack b = asciutta.transmuteCopy(SPUGNA_BAGNATA);
			b.set(DataComponents.MAX_DAMAGE, usiMassimi(l, asciutta));
			b.setDamageValue(0);
			return b;
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			Level l = c.getLevel();
			BlockState s = l.getBlockState(c.getClickedPos());
			if (!s.is(Blocks.WATER_CAULDRON)) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				LayeredCauldronBlock.lowerFillLevel(s, l, c.getClickedPos());
				c.getPlayer().setItemInHand(c.getHand(), bagna(l, c.getItemInHand()));
				l.playSound(null, c.getClickedPos(), SoundEvents.SPONGE_ABSORB, SoundSource.PLAYERS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public InteractionResult use(Level l, Player p, InteractionHand mano) {
			BlockHitResult hit = getPlayerPOVHitResult(l, p, ClipContext.Fluid.SOURCE_ONLY);
			if (hit.getType() != HitResult.Type.BLOCK || !l.getFluidState(hit.getBlockPos()).is(Fluids.WATER)) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				p.setItemInHand(mano, bagna(l, p.getItemInHand(mano)));
				l.playSound(null, hit.getBlockPos(), SoundEvents.SPONGE_ABSORB, SoundSource.PLAYERS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Spugna bagnata: tasto destro su un blocco col muschio e torna pulito. Quando la barra finisce torna asciutta. */
	public static class WetCleaningSponge extends Item {
		public WetCleaningSponge(Properties p) {
			super(p);
		}

		@Override
		public int getBarColor(ItemStack st) {
			return 0x5AAAE6;
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			Level l = c.getLevel();
			BlockPos pos = c.getClickedPos();
			BlockState s = l.getBlockState(pos);
			Block pulito = PULITI.get(s.getBlock());
			boolean muschio = pulito != null;
			if (pulito == null) pulito = stinto(s.getBlock());
			if (pulito == null) return InteractionResult.PASS;
			if (l instanceof ServerLevel sl) {
				sl.setBlock(pos, pulito.withPropertiesOf(s), 3);
				sl.playSound(null, pos, muschio ? SoundEvents.BRUSH_GENERIC : SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0F, 1.0F);
				// il muschio non si perde: ogni tanto cade un tappeto di muschio
				if (muschio && sl.getRandom().nextInt(4) == 0) Block.popResourceFromFace(sl, pos, c.getClickedFace(), new ItemStack(Items.MOSS_CARPET));
				ItemStack st = c.getItemInHand();
				Player p = c.getPlayer();
				if (p == null || !p.hasInfiniteMaterials()) {
					st.setDamageValue(st.getDamageValue() + 1);
					if (st.getDamageValue() >= st.getMaxDamage()) {
						ItemStack asciutta = st.transmuteCopy(SPUGNA);
						asciutta.remove(DataComponents.MAX_DAMAGE);
						asciutta.remove(DataComponents.DAMAGE);
						if (p != null) p.setItemInHand(c.getHand(), asciutta);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** La spugna bagnata stinge: lana e tappeti colorati tornano bianchi, la terracotta colorata torna naturale. */
	static Block stinto(Block b) {
		net.minecraft.resources.Identifier k = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b);
		String n = k.getPath();
		if (!k.getNamespace().equals("minecraft") && !k.getNamespace().equals("riccos")) return null;
		Block lana = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("white_wool"));
		Block tappeto = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("white_carpet"));
		if (n.endsWith("_wool") && b != lana && !n.contains("_wool_")) return lana;
		if (n.endsWith("_carpet") && b != tappeto && !n.contains("moss")) return tappeto;
		if (n.endsWith("_terracotta") && !n.contains("glazed") && b != Blocks.TERRACOTTA) return Blocks.TERRACOTTA;
		// mattoni, tegole, scale e lastre di terracotta colorata della mod: tornano quelli naturali
		int i = n.indexOf("_terracotta_");
		if (i > 0 && !n.contains("glazed")) {
			Block nat = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(Names.id(n.substring(i + 1))).orElse(null);
			if (nat != null && nat != b) return nat;
		}
		return null;
	}

	static boolean fondale(BlockState s) {
		return s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY);
	}

	/** Sparge qualcosa sul fondo del mare, solo dove c'è acqua ferma sopra un fondale di sabbia o ghiaia. */
	static boolean sulFondo(WorldGenLevel l, RandomSource r, BlockPos o, int prove, java.util.function.Supplier<Block> cosa) {
		boolean fatto = false;
		for (int i = 0; i < prove; i++) {
			int x = o.getX() + r.nextInt(9) - 4, z = o.getZ() + r.nextInt(9) - 4;
			BlockPos p = new BlockPos(x, l.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z), z);
			if (!l.getBlockState(p).is(Blocks.WATER) || !l.getFluidState(p).isSource() || !fondale(l.getBlockState(p.below()))) continue;
			l.setBlock(p, cosa.get().defaultBlockState().setValue(BaseCoralPlantBlock.WATERLOGGED, true), 2);
			fatto = true;
		}
		return fatto;
	}

	public static void register() {
		RICCIO = Flowers.registerBlock("sea_urchin", new SeaUrchinBlock(Flowers.pr("sea_urchin", Blocks.TUBE_CORAL)));
		Vegetation.registerWithItem("sea_urchin", RICCIO);
		Item polpa = Kitchen3.dish("sea_urchin_roe", 1, 0.6F, null, 64);
		Item pasta = Kitchen3.dish("sea_urchin_pasta", 5, 7, Items.BOWL, 16);
		Kitchen.CONTENITORE.put(pasta, Items.BOWL);

		// spugne di mare: vive nell'acqua, fuori diventano tutte la stessa spugna morta (come i coralli)
		Block morta = Flowers.registerBlock("dead_sea_sponge", new BaseCoralPlantBlock(Flowers.pr("dead_sea_sponge", Blocks.DEAD_TUBE_CORAL)) {});
		Vegetation.registerWithItem("dead_sea_sponge", morta);
		Block[] spugne = new Block[COLORI_SPUGNA.length];
		for (int i = 0; i < COLORI_SPUGNA.length; i++) {
			String n = COLORI_SPUGNA[i] + "_sea_sponge";
			final String colore = COLORI_SPUGNA[i];
			spugne[i] = Flowers.registerBlock(n, new CoralPlantBlock(morta, Flowers.pr(n, Blocks.TUBE_CORAL)) {
				// viva si allarga piano come i funghi: ogni tanto ne nasce un'altra uguale lì vicino,
				// ma solo finché attorno (9x3x9) ce ne sono meno di 5 dello stesso colore
				@Override
				protected boolean isRandomlyTicking(BlockState st) {
					return st.getValue(WATERLOGGED);
				}

				@Override
				protected void randomTick(BlockState st, ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) {
					if (r.nextInt(25) != 0 || !st.getValue(WATERLOGGED)) return;
					int n = 5;
					for (BlockPos q : BlockPos.betweenClosed(p.offset(-4, -1, -4), p.offset(4, 1, 4)))
						if (l.getBlockState(q).is(this) && --n <= 0) return;
					BlockPos dove = p.offset(r.nextInt(3) - 1, r.nextInt(2) - r.nextInt(2), r.nextInt(3) - 1);
					for (int k = 0; k < 4; k++) {
						if (vaBene(l, dove)) p = dove;
						dove = p.offset(r.nextInt(3) - 1, r.nextInt(2) - r.nextInt(2), r.nextInt(3) - 1);
					}
					if (vaBene(l, dove)) l.setBlock(dove, st, 2);
				}

				boolean vaBene(ServerLevel l, BlockPos q) {
					return l.getBlockState(q).is(Blocks.WATER) && l.getFluidState(q).isSource()
						&& l.getBlockState(q.below()).isFaceSturdy(l, q.below(), net.minecraft.core.Direction.UP);
				}
			});
			Vegetation.registerWithItem(n, spugne[i]);
		}

		SPUGNA = Flowers.registerItem("cleaning_sponge", new CleaningSponge(Flowers.ip("cleaning_sponge").stacksTo(1).enchantable(10)));
		SPUGNA_BAGNATA = Flowers.registerItem("wet_cleaning_sponge", new WetCleaningSponge(Flowers.ip("wet_cleaning_sponge").durability(USI).enchantable(10)));

		Nature2.feature("ricci_fondale", (l, r, o) -> sulFondo(l, r, o, 6, () -> RICCIO));
		Nature2.feature("spugne_fondale", (l, r, o) -> {
			// ogni gruppo è di un colore solo, come una piccola colonia
			Block b = spugne[r.nextInt(spugne.length)];
			return sulFondo(l, r, o, 5, () -> b);
		});
		var mariCaldi = BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
			net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN, net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN);
		// spugne sparse sul fondale dei mari caldi (oltre alle colonie sulla barriera, fatte in Mari)
		for (String f : List.of("ricci_fondale", "spugne_fondale"))
			BiomeModifications.addFeature(mariCaldi, GenerationStep.Decoration.VEGETAL_DECORATION, ResourceKey.create(Registries.PLACED_FEATURE, Names.id(f)));
	}
}
