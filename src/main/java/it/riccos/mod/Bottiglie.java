package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bottiglie allungate appoggiabili: fino a 6 per blocco (due file da 3), ognuna col suo contenuto. */
public final class Bottiglie {
	private Bottiglie() {
	}

	/** Ordine dei modelli (proprietà "tipo" del blocco modello). */
	public static final String[] TIPI = {"bottiglia_allungata", "salsa_pomodoro", "salsa_pomodoro_3", "salsa_pomodoro_2", "salsa_pomodoro_1",
		"succo_anguria", "sidro_mele", "succo_bacche", "succo_mirtilli", "succo_carota"};

	public static Block BLOCCO;
	public static Block MODELLO;
	public static BlockEntityType<BE> TIPO_BE;

	static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	public static int tipo(ItemStack st) {
		String p = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
		for (int i = 0; i < TIPI.length; i++) if (TIPI[i].equals(p)) return i;
		return 0;
	}

	/** Oggetto bottiglia: da accovacciato si appoggia per terra. */
	public static class Bottiglia extends Item {
		public Bottiglia(Properties p) {
			super(p);
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			Player pl = c.getPlayer();
			if (pl == null || !pl.isShiftKeyDown()) return super.useOn(c);
			Level level = c.getLevel();
			BlockPos pos = c.getClickedPos();
			if (level.getBlockState(pos).is(BLOCCO)) {
				if (level.getBlockEntity(pos) instanceof BE be && be.aggiungi(c.getItemInHand(), pl)) return InteractionResult.SUCCESS;
				return InteractionResult.FAIL;
			}
			BlockPos dove = pos.relative(c.getClickedFace());
			if (!level.getBlockState(dove).canBeReplaced() || !level.getBlockState(dove.below()).isFaceSturdy(level, dove.below(), Direction.UP))
				return InteractionResult.FAIL;
			if (!level.isClientSide()) {
				level.setBlock(dove, BLOCCO.defaultBlockState(), 3);
				if (level.getBlockEntity(dove) instanceof BE be) be.aggiungi(c.getItemInHand(), pl);
			}
			return InteractionResult.SUCCESS;
		}
	}

	public static class Blocco extends BaseEntityBlock {
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 12, 15);

		public Blocco(Properties p) {
			super(p);
		}

		@Override
		protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
			return simpleCodec(Blocco::new);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new BE(pos, s);
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.INVISIBLE;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof BE be) || be.bottiglie.isEmpty()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				ItemStack st = be.bottiglie.remove(be.bottiglie.size() - 1);
				if (!player.getInventory().add(st)) Block.popResource(level, pos, st);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
				if (be.bottiglie.isEmpty()) level.removeBlock(pos, false);
				else be.aggiorna();
			}
			return InteractionResult.SUCCESS;
		}
	}

	public static class Modello extends Block {
		public static final IntegerProperty TIPO = IntegerProperty.create("tipo", 0, TIPI.length - 1);

		public Modello(Properties p) {
			super(p);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(TIPO);
		}
	}

	public static class BE extends BlockEntity {
		public final List<ItemStack> bottiglie = new ArrayList<>();

		public BE(BlockPos pos, BlockState s) {
			super(TIPO_BE, pos, s);
		}

		boolean aggiungi(ItemStack mano, Player pl) {
			if (bottiglie.size() >= 6) return false;
			if (level != null && !level.isClientSide()) {
				bottiglie.add(mano.copyWithCount(1));
				if (!pl.isCreative()) mano.shrink(1);
				level.playSound(null, getBlockPos(), SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7F, 1.3F);
				aggiorna();
			}
			return true;
		}

		void aggiorna() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			bottiglie.clear();
			for (int i = 0; i < 6; i++) in.read("b" + i, ItemStack.OPTIONAL_CODEC).filter(s -> !s.isEmpty()).ifPresent(bottiglie::add);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			for (int i = 0; i < bottiglie.size(); i++) out.store("b" + i, ItemStack.OPTIONAL_CODEC, bottiglie.get(i));
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
			return saveWithoutMetadata(registries);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			super.preRemoveSideEffects(pos, state);
			if (level != null && !level.isClientSide()) {
				for (ItemStack s : bottiglie) Block.popResource(level, pos, s);
				bottiglie.clear();
			}
		}
	}

	public static void registra() {
		Identifier bi = id("bottiglie");
		BLOCCO = Registry.register(BuiltInRegistries.BLOCK, bi, new Blocco(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
			.strength(0.3F).noOcclusion().noLootTable().setId(ResourceKey.create(Registries.BLOCK, bi))));
		Identifier mi = id("bottiglia_modello");
		MODELLO = Registry.register(BuiltInRegistries.BLOCK, mi, new Modello(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
			.noOcclusion().noLootTable().setId(ResourceKey.create(Registries.BLOCK, mi))));
		TIPO_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, bi, new BlockEntityType<>(BE::new, java.util.Set.of(BLOCCO)));
	}
}
