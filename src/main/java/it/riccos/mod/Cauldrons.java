package it.riccos.mod;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cauldrons come nella Bedrock: acqua colorata (tinte che si mescolano, ci intingi le armature di pelle)
 * e calderone delle pozioni (riempi e svuoti con le boccette, ci intingi le frecce).
 */
public final class Cauldrons {
	private Cauldrons() {}

	public static Block COLORATO, POZIONE;
	/** Colore dell'acqua nello stato del blocco (4 bit per canale): così la tinta non dipende dal blocco-entità e non sbaglia mai. */
	public static final net.minecraft.world.level.block.state.properties.IntegerProperty TINTA = net.minecraft.world.level.block.state.properties.IntegerProperty.create("tinta", 0, 4095);

	public static int compress(int c) {
		return ((c >> 20 & 15) << 8) | ((c >> 12 & 15) << 4) | (c >> 4 & 15);
	}

	public static int espandi(int t) {
		return (t >> 8 & 15) * 17 << 16 | (t >> 4 & 15) * 17 << 8 | (t & 15) * 17;
	}

	static void dye(Level l, BlockPos p, int colore) {
		BlockState s = l.getBlockState(p);
		if (s.hasProperty(TINTA) && s.getValue(TINTA) != compress(colore)) l.setBlockAndUpdate(p, s.setValue(TINTA, compress(colore)));
	}
	public static BlockEntityType<BE> TIPO_BE;
	/** Frecce intinte per ogni livello di pozione (come la Bedrock). */
	static final int FRECCE_PER_LIVELLO = 16;

	/** Colori delle tinte vanilla, nell'ordine di DyeColor. */
	static final int[] COLORI = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21};
	static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> TINGIBILI = net.minecraft.tags.TagKey.create(Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace("dyeable"));
	static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> LAVABILI = net.minecraft.tags.TagKey.create(Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace("cauldron_can_remove_dye"));

	/** Il colore di una tinta, o -1 se l'oggetto non è una tinta. */
	static int coloreTinta(ItemStack st) {
		String p = Names.percorso(BuiltInRegistries.ITEM.getKey(st.getItem()));
		if (p.endsWith("_dye") && ColoriDati.indice(p.substring(0, p.length() - 4)) >= 0) return ColoriDati.RGB[ColoriDati.indice(p.substring(0, p.length() - 4))];
		if (!p.endsWith("_dye") || !BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace().equals("minecraft")) return -1;
		DyeColor d = DyeColor.byName(p.substring(0, p.length() - 4), null);
		return d == null ? -1 : COLORI[d.getId()];
	}

	/** Mescola due colori come la tintura delle armature di pelle vanilla (media, poi luminosità della media dei massimi). */
	static int mescola(int a, int b) {
		int[] ca = {a >> 16 & 255, a >> 8 & 255, a & 255}, cb = {b >> 16 & 255, b >> 8 & 255, b & 255};
		int r = (ca[0] + cb[0]) / 2, g = (ca[1] + cb[1]) / 2, bl = (ca[2] + cb[2]) / 2;
		float maxMedio = (Math.max(ca[0], Math.max(ca[1], ca[2])) + Math.max(cb[0], Math.max(cb[1], cb[2]))) / 2f;
		float max = Math.max(r, Math.max(g, bl));
		if (max > 0) {
			r = (int) (r * maxMedio / max);
			g = (int) (g * maxMedio / max);
			bl = (int) (bl * maxMedio / max);
		}
		return Math.min(r, 255) << 16 | Math.min(g, 255) << 8 | Math.min(bl, 255);
	}

	public static class BE extends BlockEntity {
		public int colore = 0x3F76E4;
		public PotionContents pozione = PotionContents.EMPTY;

		public BE(BlockPos p, BlockState s) {
			super(TIPO_BE, p, s);
		}

		void refresh() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			colore = in.getIntOr("colore", 0x3F76E4);
			pozione = in.read("pozione", PotionContents.CODEC).orElse(PotionContents.EMPTY);
			if (level != null && level.isClientSide()) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.putInt("colore", colore);
			out.store("pozione", PotionContents.CODEC, pozione);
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

	/** Calderone a livelli con un blocco-entità; le interazioni le facciamo noi. */
	public static class Blocco extends LayeredCauldronBlock implements EntityBlock {
		final boolean pozioni;

		public Blocco(BlockBehaviour.Properties p, boolean pozioni) {
			super(Biome.Precipitation.NONE, new net.minecraft.core.cauldron.CauldronInteraction.Dispatcher(), p);
			this.pozioni = pozioni;
			registerDefaultState(defaultBlockState().setValue(TINTA, compress(0x3F76E4)));
		}

		@Override
		protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b);
			b.add(TINTA);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
			return new BE(p, s);
		}

		@Override
		protected ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s, boolean data) {
			return new ItemStack(Items.CAULDRON);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
			if (!(l.getBlockEntity(p) instanceof BE be)) return InteractionResult.PASS;
			return pozioni ? usaPozione(st, s, l, p, pl, h, be) : usaColorato(st, s, l, p, pl, be);
		}
	}

	static void lower(BlockState s, Level l, BlockPos p) {
		LayeredCauldronBlock.lowerFillLevel(s, l, p);
	}

	static InteractionResult usaColorato(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, BE be) {
		int tinta = coloreTinta(st);
		if (tinta >= 0) {
			if (!l.isClientSide()) {
				be.colore = mescola(be.colore, tinta);
				be.refresh();
				dye(l, p, be.colore);
				if (!pl.isCreative()) st.shrink(1);
				l.playSound(null, p, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (st.is(LAVABILI) || st.is(TINGIBILI) || st.has(DataComponents.DYED_COLOR)) {
			if (!l.isClientSide()) {
				st.set(DataComponents.DYED_COLOR, new DyedItemColor(be.colore));
				lower(s, l, p);
				l.playSound(null, p, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	static InteractionResult usaPozione(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BE be) {
		int liv = s.getValue(LayeredCauldronBlock.LEVEL);
		if (st.is(Items.GLASS_BOTTLE)) {
			if (!l.isClientSide()) {
				ItemStack piena = new ItemStack(Items.POTION);
				piena.set(DataComponents.POTION_CONTENTS, be.pozione);
				pl.setItemInHand(h, ItemUtils.createFilledResult(st, pl, piena));
				lower(s, l, p);
				l.playSound(null, p, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (st.is(Items.POTION)) {
			PotionContents pc = st.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
			if (!l.isClientSide()) {
				if (!pc.equals(be.pozione)) {
					// pozioni diverse non si mescolano: il calderone si svuota con uno sbuffo
					l.setBlockAndUpdate(p, Blocks.CAULDRON.defaultBlockState());
					l.playSound(null, p, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
					if (l instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 12, 0.25, 0.1, 0.25, 0.02);
				} else if (liv < 3) {
					l.setBlockAndUpdate(p, s.setValue(LayeredCauldronBlock.LEVEL, liv + 1));
					l.playSound(null, p, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
				} else return InteractionResult.PASS;
				pl.setItemInHand(h, ItemUtils.createFilledResult(st, pl, new ItemStack(Items.GLASS_BOTTLE)));
			}
			return InteractionResult.SUCCESS;
		}
		if (st.is(Items.ARROW)) {
			if (!l.isClientSide()) {
				int n = Math.min(st.getCount(), FRECCE_PER_LIVELLO);
				ItemStack frecce = new ItemStack(Items.TIPPED_ARROW, n);
				frecce.set(DataComponents.POTION_CONTENTS, be.pozione);
				if (!pl.isCreative()) st.shrink(n);
				if (!pl.getInventory().add(frecce)) Block.popResource(l, p, frecce);
				lower(s, l, p);
				l.playSound(null, p, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	public static void register() {
		COLORATO = Registry.register(BuiltInRegistries.BLOCK, Mud.id("dyed_water_cauldron"), new Blocco(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON)
			.setId(ResourceKey.create(Registries.BLOCK, Mud.id("dyed_water_cauldron"))), false));
		POZIONE = Registry.register(BuiltInRegistries.BLOCK, Mud.id("potion_cauldron"), new Blocco(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON)
			.setId(ResourceKey.create(Registries.BLOCK, Mud.id("potion_cauldron"))), true));
		TIPO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Mud.id("calderone"), new BlockEntityType<>(BE::new, java.util.Set.of(COLORATO, POZIONE)));

		// dai calderoni vanilla ai nostri: tinta nell'acqua, pozione nel calderone vuoto
		UseBlockCallback.EVENT.register((pl, l, h, hit) -> {
			ItemStack st = pl.getItemInHand(h);
			BlockPos p = hit.getBlockPos();
			BlockState s = l.getBlockState(p);
			int tinta = coloreTinta(st);
			if (s.is(Blocks.WATER_CAULDRON) && tinta >= 0) {
				if (!l.isClientSide()) {
					l.setBlockAndUpdate(p, COLORATO.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, s.getValue(LayeredCauldronBlock.LEVEL)));
					if (l.getBlockEntity(p) instanceof BE be) {
						be.colore = tinta;
						be.refresh();
					}
					dye(l, p, tinta);
					if (!pl.isCreative()) st.shrink(1);
					l.playSound(null, p, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				}
				return InteractionResult.SUCCESS;
			}
			if (s.is(Blocks.CAULDRON) && st.is(Items.POTION)) {
				PotionContents pc = st.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
				if (pc.is(Potions.WATER) || !pc.hasEffects()) return InteractionResult.PASS; // acqua: ci pensa il vanilla
				if (!l.isClientSide()) {
					l.setBlockAndUpdate(p, POZIONE.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1));
					if (l.getBlockEntity(p) instanceof BE be) {
						be.pozione = pc;
						be.refresh();
					}
					dye(l, p, pc.getColor());
					pl.setItemInHand(h, ItemUtils.createFilledResult(st, pl, new ItemStack(Items.GLASS_BOTTLE)));
					l.playSound(null, p, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}
}
