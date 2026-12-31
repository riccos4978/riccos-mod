package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * SmallPiles (idea da Olaf's Relatively Placed Blocks, CC0): più cose piccole nello stesso blocco.
 * Un "pavimento" (fiori a tappeto, foglie secche, trifogli, sassi, rametti, tappeti) più fino a 4 oggetti
 * (lanterne, candele, vasi da fiori), uno per quarto di blocco.
 * Clic con un oggetto diverso su una cosa piccola: si uniscono. Shift + mano vuota: togli quello che guardi.
 */
public final class SmallPiles {
	public static Block GRUPPETTO;
	/** Blocco finto: tiene i modelli dei singoli pezzi (fiore 1, 2, 3, 4…) di ogni blocco a spicchi. */
	public static Block SPICCHIO;
	public static final IntegerProperty TIPO = IntegerProperty.create("tipo", 0, PileTypes.TIPI.length - 1);
	public static final IntegerProperty PEZZO = IntegerProperty.create("spicchio", 1, 4);

	/** Variante (0..4) scelta dalla posizione: sempre la stessa nello stesso punto. */
	public static int variantOf(BlockPos p) {
		return Math.floorMod((int) (p.asLong() ^ (p.asLong() >>> 29)) * 31 + 7, 5);
	}

	public static class Spicchio extends Block {
		public Spicchio(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(TIPO, 0).setValue(PEZZO, 1).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(Nature2.Sassi.VARIANTE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(TIPO, PEZZO, BlockStateProperties.HORIZONTAL_FACING, Nature2.Sassi.VARIANTE);
		}
	}

	static int tipo(BlockState s) {
		String id = Names.testo(BuiltInRegistries.BLOCK.getKey(s.getBlock()));
		for (int i = 0; i < PileTypes.TIPI.length; i++) if (PileTypes.TIPI[i].equals(id)) return i;
		return -1;
	}

	/** Come disegnare un pezzo del gruppetto: i blocchi a spicchi noti usano il modello del loro pezzo vero. */
	public static BlockState daDisegnare(BlockState s) {
		if (!spicchi(s)) return s;
		int t = tipo(s);
		if (t < 0) return s;
		return SPICCHIO.defaultBlockState().setValue(TIPO, t).setValue(PEZZO, s.getValue(quantita(s)))
			.setValue(BlockStateProperties.HORIZONTAL_FACING, s.getValue(BlockStateProperties.HORIZONTAL_FACING))
			.setValue(Nature2.Sassi.VARIANTE, s.hasProperty(Nature2.Sassi.VARIANTE) ? s.getValue(Nature2.Sassi.VARIANTE) : 0);
	}

	/** Cosa cade da un pezzo: per gli spicchi un pezzo solo. */
	static BlockState daRompere(BlockState s) {
		return spicchi(s) ? s.setValue(quantita(s), 1) : s;
	}
	public static BlockEntityType<BE> TIPO_BE;

	private SmallPiles() {}

	/** Quarti: 0 nord-ovest, 1 nord-est, 2 sud-ovest, 3 sud-est. */
	public static double dx(int q) {
		return (q & 1) == 0 ? -0.25 : 0.25;
	}

	public static double dz(int q) {
		return (q & 2) == 0 ? -0.25 : 0.25;
	}

	static boolean floorAt(BlockState s) {
		return s.getBlock() instanceof CarpetBlock;
	}

	/** Cose a spicchi (fiori a tappeto, foglie, trifogli, sassi, rametti): ogni pezzo sta già in un angolo, girato col FACING. */
	static boolean spicchi(BlockState s) {
		Block b = s.getBlock();
		return b instanceof FlowerBedBlock || b instanceof LeafLitterBlock;
	}

	static net.minecraft.world.level.block.state.properties.Property<Integer> quantita(BlockState s) {
		Block b = s.getBlock();
		if (b instanceof FlowerBedBlock) return BlockStateProperties.FLOWER_AMOUNT;
		if (b instanceof LeafLitterBlock) return BlockStateProperties.SEGMENT_AMOUNT;
		if (b instanceof Nature2.Sassi) return Nature2.Sassi.SASSI;
		return Twigs.Blocco.N;
	}

	/** Angolo (non ruotato) del pezzo i: fiori e foglie vanno in senso antiorario, sassi e rametti a righe. */
	static int angoloBase(BlockState s, int i) {
		int[] o = s.getBlock() instanceof FlowerBedBlock || s.getBlock() instanceof LeafLitterBlock ? new int[] {0, 2, 3, 1} : new int[] {0, 1, 2, 3};
		return o[i];
	}

	/** Gira un angolo di 90° in senso orario, n volte (come la rotazione y del blockstate). */
	static int turn(int q, int n) {
		int[] cw = {1, 3, 0, 2};
		for (int k = 0; k < (n & 3); k++) q = cw[q];
		return q;
	}

	static int passi(net.minecraft.core.Direction d) {
		return switch (d) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
	}

	/** Il pezzo singolo che sta nell'angolo q (per i tipi noti uno dei 4 pezzi veri, scelto a caso ma sempre uguale in quel punto). */
	static BlockState pezzo(BlockState s, int q, BlockPos pos, Direction verso) {
		Direction[] dirs = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
		if (s.hasProperty(Nature2.Sassi.VARIANTE)) s = s.setValue(Nature2.Sassi.VARIANTE, Math.floorMod(variantOf(pos) + q, 5));
		if (tipo(s) >= 0 && verso != null)
			for (int i = 1; i <= 4; i++)
				if (turn(angoloBase(s, i - 1), passi(verso)) == q)
					return s.setValue(quantita(s), i).setValue(BlockStateProperties.HORIZONTAL_FACING, verso);
		if (tipo(s) >= 0) {
			int h = Math.floorMod((int) (pos.asLong() * 31 + q * 7 + BuiltInRegistries.BLOCK.getKey(s.getBlock()).hashCode()), 4);
			for (int k = 0; k < 4; k++) {
				Direction d = dirs[(h + k) % 4];
				for (int i = 1; i <= 4; i++)
					if (turn(angoloBase(s, i - 1), passi(d)) == q)
						return s.setValue(quantita(s), i).setValue(BlockStateProperties.HORIZONTAL_FACING, d);
			}
		}
		for (Direction d : dirs)
			if (turn(angoloBase(s, 0), passi(d)) == q)
				return s.setValue(quantita(s), 1).setValue(BlockStateProperties.HORIZONTAL_FACING, d);
		return s.setValue(quantita(s), 1);
	}

	/** Un pezzo solo (quantità 1) girato in modo da stare nell'angolo q. */
	static BlockState pezzoUno(BlockState s, int q) {
		for (Direction d : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST})
			if (turn(angoloBase(s, 0), passi(d)) == q) return s.setValue(quantita(s), 1).setValue(BlockStateProperties.HORIZONTAL_FACING, d);
		return s.setValue(quantita(s), 1);
	}

	static boolean registerItem(BlockState s) {
		Block b = s.getBlock();
		// le foglie secche stanno da sole: niente gruppetti, neanche foglie con foglie (i trifogli sì)
		if (b instanceof LeafLitterBlock && !(b instanceof Building.Trifogli)) return false;
		if (spicchi(s)) return true;
		return b instanceof CandleBlock || b instanceof FlowerPotBlock || b instanceof FlowerBlock || b instanceof SaplingBlock || b instanceof MushroomBlock;
	}

	/** Gli oggetti normali vanno spostati nel loro angolo; quelli a spicchi ci stanno già. */
	public static boolean daSpostare(BlockState s) {
		return !spicchi(s);
	}

	/** Cose che si sommano già da sole nel vanilla: stesso tipo = lascia fare al gioco. */
	static boolean siSommaDaSolo(BlockState s) {
		return s.getBlock() instanceof CandleBlock || spicchi(s);
	}

	public static class BE extends BlockEntity implements net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity {
		public BlockState floorAt = Blocks.AIR.defaultBlockState();
		public final BlockState[] oggetti = {Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState()};
		/** Verso del primo blocco a spicchi: i pezzi aggiunti dopo continuano la sua sequenza (come se fosse un tappeto solo di più colori). */
		public Direction verso = null;

		public BE(BlockPos p, BlockState s) {
			super(TIPO_BE, p, s);
		}

		/** Per il modello nel chunk: i 4 oggetti e poi il pavimento. */
		@Override
		public Object getRenderData() {
			return new BlockState[] {oggetti[0], oggetti[1], oggetti[2], oggetti[3], floorAt};
		}

		int quanti() {
			int n = floorAt.isAir() ? 0 : 1;
			for (BlockState o : oggetti) if (!o.isAir()) n++;
			return n;
		}

		void refresh() {
			setChanged();
			if (level == null) return;
			int luce = floorAt.getLightEmission();
			for (BlockState o : oggetti) luce = Math.max(luce, o.getLightEmission());
			BlockState s = getBlockState();
			if (s.getValue(Blocco.LUCE) != luce) level.setBlock(getBlockPos(), s.setValue(Blocco.LUCE, luce), 3);
			level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			floorAt = in.read("pavimento", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
			for (int i = 0; i < 4; i++) oggetti[i] = in.read("oggetto" + i, BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
			verso = in.getString("verso").map(Direction::byName).orElse(null);
			if (level != null && level.isClientSide()) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.store("pavimento", BlockState.CODEC, floorAt);
			for (int i = 0; i < 4; i++) out.store("oggetto" + i, BlockState.CODEC, oggetti[i]);
			if (verso != null) out.putString("verso", verso.getSerializedName());
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
			return saveWithoutMetadata(registries);
		}
	}

	public static class Blocco extends BaseEntityBlock {
		public static final IntegerProperty LUCE = IntegerProperty.create("luce", 0, 15);

		public Blocco(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(LUCE, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(LUCE);
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.MODEL;
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
			return new BE(p, s);
		}

		static VoxelShape forma(BlockGetter l, BlockPos p, CollisionContext c, boolean collisione) {
			if (!(l.getBlockEntity(p) instanceof BE be)) return Block.box(0, 0, 0, 16, 1, 16);
			VoxelShape s = Shapes.empty();
			if (!be.floorAt.isAir()) s = collisione ? be.floorAt.getCollisionShape(l, p, c) : be.floorAt.getShape(l, p, c);
			for (int q = 0; q < 4; q++) {
				BlockState o = be.oggetti[q];
				if (o.isAir()) continue;
				VoxelShape f = spicchi(o) ? (collisione ? Shapes.empty() : Block.box((q & 1) * 8, 0, (q & 2) * 4, (q & 1) * 8 + 8, 2, (q & 2) * 4 + 8))
					: collisione ? o.getCollisionShape(l, p, c) : o.getShape(l, p, c);
				s = Shapes.or(s, daSpostare(o) ? f.move(dx(q), 0, dz(q)) : f);
			}
			return s.isEmpty() && !collisione ? Block.box(0, 0, 0, 16, 1, 16) : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return forma(l, p, c, false);
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return forma(l, p, c, true);
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
		}

		/** Rompendolo: particelle e suoni dei pezzi veri, non dei petali. */
		@Override
		public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player pl) {
			if (l.getBlockEntity(p) instanceof BE be) {
				if (!be.floorAt.isAir()) l.levelEvent(pl, 2001, p, Block.getId(be.floorAt));
				for (BlockState o : be.oggetti) if (!o.isAir()) l.levelEvent(pl, 2001, p, Block.getId(daRompere(o)));
			}
			l.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY, p, net.minecraft.world.level.gameevent.GameEvent.Context.of(pl, s));
			return s;
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos p, Direction d, BlockPos np, BlockState n, RandomSource r) {
			if (d == Direction.DOWN && !s.canSurvive(l, p)) {
				// tolto il blocco sotto: cadono i pezzi veri, con le loro particelle
				if (l instanceof net.minecraft.server.level.ServerLevel sl && l.getBlockEntity(p) instanceof BE be) {
					java.util.List<BlockState> pezzi = new java.util.ArrayList<>();
					if (!be.floorAt.isAir()) pezzi.add(be.floorAt);
					for (BlockState o : be.oggetti) if (!o.isAir()) pezzi.add(daRompere(o));
					for (BlockState o : pezzi) {
						Block.dropResources(o, sl, p, null);
						sl.levelEvent(2001, p, Block.getId(o));
					}
				}
				return Blocks.AIR.defaultBlockState();
			}
			return super.updateShape(s, l, t, p, d, np, n, r);
		}
	}

	/** Toglie dal gruppetto un pezzo e, se ne resta uno solo, torna un blocco normale. */
	static void semplifica(Level l, BlockPos p, BE be) {
		if (be.quanti() > 1) {
			be.refresh();
			return;
		}
		BlockState resto = be.floorAt;
		for (int q = 0; q < 4; q++) if (!be.oggetti[q].isAir()) resto = spicchi(be.oggetti[q]) ? pezzoUno(be.oggetti[q], q) : be.oggetti[q];
		l.setBlock(p, resto.isAir() ? Blocks.AIR.defaultBlockState() : resto, 3);
	}

	static int quarto(BlockHitResult hit, BlockPos p) {
		double x = hit.getLocation().x - p.getX(), z = hit.getLocation().z - p.getZ();
		return (x >= 0.5 ? 1 : 0) + (z >= 0.5 ? 2 : 0);
	}

	/** Stato del blocco che verrebbe piazzato col dato oggetto in mano, o null se non va in un gruppetto. */
	static BlockState daPiazzare(ItemStack st, Player pl) {
		BlockState s;
		if (st.is(Items.STICK)) s = Twigs.RAMETTI.defaultBlockState();
		else if (st.getItem() instanceof FlowerPotItem vf) s = Blocks.FLOWER_POT.defaultBlockState().setValue(FlowerPots.COLORE, vf.colore());
		else if (st.getItem() instanceof BlockItem bi) s = bi.getBlock().defaultBlockState();
		else return null;
		if (!floorAt(s) && !registerItem(s)) return null;
		Direction verso = Direction.fromYRot(pl.getYRot()).getOpposite();
		if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, verso);
		return s;
	}

	private static java.util.Map<Block, Block> VASI_CON;
	/** Il vaso con dentro questa pianta, o null se non si pianta. */
	static Block vasoCon(Block pianta) {
		if (VASI_CON == null) {
			java.util.Map<Block, Block> m = new java.util.HashMap<>();
			for (Block b : BuiltInRegistries.BLOCK)
				if (b instanceof FlowerPotBlock fp && fp.getPotted() != Blocks.AIR) m.putIfAbsent(fp.getPotted(), b);
			VASI_CON = m;
		}
		return VASI_CON.get(pianta);
	}

	public static void register() {
		var id = Mud.id("gruppetto");
		GRUPPETTO = Registry.register(BuiltInRegistries.BLOCK, id, new Blocco(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)
			.noOcclusion().instabreak().lightLevel(s -> s.getValue(Blocco.LUCE)).setId(ResourceKey.create(Registries.BLOCK, id))));
		var sid = Mud.id("spicchio");
		SPICCHIO = Registry.register(BuiltInRegistries.BLOCK, sid, new Spicchio(BlockBehaviour.Properties.of().noOcclusion().noCollision().setId(ResourceKey.create(Registries.BLOCK, sid))));
		TIPO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, new BlockEntityType<>(BE::new, java.util.Set.of(GRUPPETTO)));

		UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			ItemStack st = pl.getItemInHand(h);
			BlockPos p = hit.getBlockPos();
			BlockState s = l.getBlockState(p);
			int q = quarto(hit, p);

			// shift + mano vuota su un gruppetto: togli il pezzo che guardi
			if (s.is(GRUPPETTO) && st.isEmpty() && pl.isSecondaryUseActive()) {
				if (!(l.getBlockEntity(p) instanceof BE be)) return InteractionResult.PASS;
				if (!l.isClientSide()) {
					BlockState tolto;
					if (!be.oggetti[q].isAir()) {
						tolto = be.oggetti[q];
						be.oggetti[q] = Blocks.AIR.defaultBlockState();
					} else {
						tolto = be.floorAt;
						be.floorAt = Blocks.AIR.defaultBlockState();
					}
					if (tolto.isAir()) return InteractionResult.PASS;
					if (!pl.isCreative()) Block.dropResources(daRompere(tolto), l, p, null, pl, ItemStack.EMPTY);
					l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
					semplifica(l, p, be);
				}
				return InteractionResult.SUCCESS;
			}

			// vasi: piantare e togliere le piante, sia nel vaso da solo che in quello del gruppetto
			Block pianta = st.getItem() instanceof BlockItem bi0 ? vasoCon(bi0.getBlock()) : null;
			if (pianta != null && !pl.isSecondaryUseActive() && s.getBlock() instanceof FlowerPotBlock fp && fp.getPotted() == Blocks.AIR)
				return InteractionResult.PASS; // vaso da solo: ci pensa il vanilla
			if (s.is(GRUPPETTO) && l.getBlockEntity(p) instanceof BE bv && bv.oggetti[q].getBlock() instanceof FlowerPotBlock fq && !pl.isSecondaryUseActive()) {
				if (pianta != null && fq.getPotted() == Blocks.AIR) {
					if (!l.isClientSide()) {
						bv.oggetti[q] = FlowerPots.copia(bv.oggetti[q], pianta.defaultBlockState());
						l.playSound(null, p, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
						if (!pl.isCreative()) st.shrink(1);
						bv.refresh();
					}
					return InteractionResult.SUCCESS;
				}
				if (st.isEmpty() && fq.getPotted() != Blocks.AIR) {
					if (!l.isClientSide()) {
						ItemStack fiore = new ItemStack(fq.getPotted());
						if (!pl.getInventory().add(fiore)) Block.popResource(l, p, fiore);
						bv.oggetti[q] = FlowerPots.copia(bv.oggetti[q], Blocks.FLOWER_POT.defaultBlockState());
						l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
						bv.refresh();
					}
					return InteractionResult.SUCCESS;
				}
			}

			// accendino / spegnere le candele nel gruppetto
			if (s.is(GRUPPETTO) && l.getBlockEntity(p) instanceof BE be && (st.is(Items.FLINT_AND_STEEL) || st.isEmpty())) {
				boolean accendi = st.is(Items.FLINT_AND_STEEL);
				boolean cambiato = false;
				for (int i = 0; i < 4; i++) {
					BlockState o = be.oggetti[i];
					if (o.getBlock() instanceof CandleBlock && o.getValue(BlockStateProperties.LIT) != accendi) {
						be.oggetti[i] = o.setValue(BlockStateProperties.LIT, accendi);
						cambiato = true;
					}
				}
				if (!cambiato) return InteractionResult.PASS;
				if (!l.isClientSide()) {
					l.playSound(null, p, accendi ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
					if (accendi && !pl.isCreative()) st.hurtAndBreak(1, pl, h);
					be.refresh();
				}
				return InteractionResult.SUCCESS;
			}

			BlockState nuovo = daPiazzare(st, pl);
			if (nuovo == null) return InteractionResult.PASS;
			// sotto si appende (lanterne alle catene), sopra le catene si impilano: lascia fare al gioco
			if (hit.getDirection() == Direction.DOWN) return InteractionResult.PASS;
			if (hit.getDirection() == Direction.UP && (nuovo.getBlock() instanceof ChainBlock || s.getBlock() instanceof ChainBlock
				|| (s.is(GRUPPETTO) && l.getBlockEntity(p) instanceof BE g0 && java.util.Arrays.stream(g0.oggetti).anyMatch(o -> o.getBlock() instanceof ChainBlock))))
				return InteractionResult.PASS;
			if (st.is(Items.STICK) && !pl.isSecondaryUseActive()) return InteractionResult.PASS;
			boolean giaGruppetto = s.is(GRUPPETTO);
			if (!giaGruppetto) {
				// solo cliccando su una cosa piccola diversa (stesse cose: ci pensa il vanilla, es. altre candele o petali)
				if (!floorAt(s) && !registerItem(s)) return InteractionResult.PASS;
				if (s.is(nuovo.getBlock()) && (floorAt(s) || siSommaDaSolo(s))) return InteractionResult.PASS;
				if (floorAt(s) && floorAt(nuovo)) return InteractionResult.PASS;
				if (spicchi(s) && s.getValue(quantita(s)) >= 4) return InteractionResult.PASS;
			}
			if (!l.isClientSide()) {
				BE be;
				if (giaGruppetto) {
					if (!(l.getBlockEntity(p) instanceof BE b)) return InteractionResult.PASS;
					be = b;
				} else {
					BlockState vecchio = s;
					l.setBlock(p, GRUPPETTO.defaultBlockState(), 3);
					if (!(l.getBlockEntity(p) instanceof BE b)) {
						l.setBlock(p, vecchio, 3);
						return InteractionResult.PASS;
					}
					be = b;
					if (floorAt(vecchio)) be.floorAt = vecchio;
					else if (spicchi(vecchio)) {
						// divide i pezzi negli angoli dove già stavano
						int k = vecchio.getValue(quantita(vecchio));
						int giri = passi(vecchio.getValue(BlockStateProperties.HORIZONTAL_FACING));
						be.verso = vecchio.getValue(BlockStateProperties.HORIZONTAL_FACING);
						for (int i = 0; i < k; i++) {
							int a = turn(angoloBase(vecchio, i), giri);
							be.oggetti[a] = tipo(vecchio) >= 0 ? vecchio.setValue(quantita(vecchio), i + 1) : pezzo(vecchio, a, p, null);
						}
					} else be.oggetti[floorAt(nuovo) ? q : 3 - q] = vecchio;
				}
				if (floorAt(nuovo)) {
					if (!be.floorAt.isAir()) {
						semplifica(l, p, be);
						return InteractionResult.FAIL;
					}
					be.floorAt = nuovo;
				} else {
					int dove = q;
					if (!be.oggetti[dove].isAir()) {
						dove = -1;
						for (int i = 0; i < 4; i++) if (be.oggetti[i].isAir()) { dove = i; break; }
					}
					if (dove < 0) {
						semplifica(l, p, be);
						return InteractionResult.FAIL;
					}
					if (spicchi(nuovo) && be.verso == null) be.verso = Direction.fromYRot(pl.getYRot()).getOpposite();
					be.oggetti[dove] = spicchi(nuovo) ? pezzo(nuovo, dove, p, be.verso) : nuovo;
				}
				l.playSound(null, p, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 0.7F, 1.1F);
				if (!pl.isCreative()) st.shrink(1);
				be.refresh();
			}
			return InteractionResult.SUCCESS;
		});

		// rompendo il gruppetto cadono tutti i pezzi
		PlayerBlockBreakEvents.AFTER.register((l, pl, p, s, be) -> {
			if (!(be instanceof BE g) || pl.isCreative()) return;
			if (!g.floorAt.isAir()) Block.dropResources(g.floorAt, l, p, null, pl, pl.getMainHandItem());
			for (BlockState o : g.oggetti) if (!o.isAir()) Block.dropResources(daRompere(o), l, p, null, pl, pl.getMainHandItem());
		});
	}
}
