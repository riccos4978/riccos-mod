package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lampadari, vaso pensile, orologio da parete, manichino, barattolo vuoto. */
public final class Decorazioni {
	public static final List<Item> TAB = new ArrayList<>();
	public static final String[] COLORI = {"", "white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green",
		"cyan", "light_blue", "blue", "purple", "magenta", "pink"};
	/** Piante del vaso pensile: id oggetto (lo 0 è vuoto). */
	public static final String[] PIANTE = {"", "minecraft:dandelion", "minecraft:poppy", "minecraft:blue_orchid", "minecraft:allium",
		"minecraft:azure_bluet", "minecraft:red_tulip", "minecraft:orange_tulip", "minecraft:white_tulip", "minecraft:pink_tulip",
		"minecraft:oxeye_daisy", "minecraft:cornflower", "minecraft:lily_of_the_valley", "minecraft:wither_rose", "minecraft:torchflower",
		"minecraft:open_eyeblossom", "minecraft:closed_eyeblossom", "minecraft:golden_dandelion", "minecraft:fern", "minecraft:glow_berries",
		"riccos:camomilla"};
	public static final int BACCHE = 19;
	public static EntityType<Manichino> MANICHINO;

	private Decorazioni() {
	}

	static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	private static Block blocco(String nome, java.util.function.Function<BlockBehaviour.Properties, Block> f, BlockBehaviour.Properties p) {
		Identifier i = id(nome);
		Block b = Registry.register(BuiltInRegistries.BLOCK, i, f.apply(p.setId(ResourceKey.create(Registries.BLOCK, i))));
		TAB.add(Registry.register(BuiltInRegistries.ITEM, i, new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, i)).useBlockDescriptionPrefix())));
		return b;
	}

	static boolean appeso(LevelReader level, BlockPos pos) {
		BlockPos su = pos.above();
		BlockState s = level.getBlockState(su);
		return Block.canSupportCenter(level, su, Direction.DOWN) || (s.getBlock() instanceof ChainBlock && s.getValue(ChainBlock.AXIS) == Direction.Axis.Y);
	}

	/** Lampadario: candelabro appeso al soffitto o a una catena, 4 candele. */
	public static class Lampadario extends LumeBlock {
		private static final VoxelShape FORMA = Block.box(2, 2, 2, 14, 16, 14);

		public Lampadario(Properties p) {
			super(p);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			return appeso(ctx.getLevel(), ctx.getClickedPos()) ? super.getStateForPlacement(ctx) : null;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return appeso(level, pos);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return d == Direction.UP && !canSurvive(s, level, pos) ? Blocks.AIR.defaultBlockState() : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
			return FORMA;
		}

		@Override
		public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
			if (!s.getValue(LIT)) return;
			double[][] w = {{8, 3}, {8, 13}, {3, 8}, {13, 8}};
			for (double[] p : w) {
				double px = pos.getX() + p[0] / 16.0, py = pos.getY() + 12.6 / 16.0, pz = pos.getZ() + p[1] / 16.0;
				if (r.nextFloat() < 0.3f) level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0, 0);
				level.addParticle(ParticleTypes.SMALL_FLAME, px, py, pz, 0, 0, 0);
			}
		}
	}

	/** Vaso pensile: al soffitto/catena o a muro, con un fiore, una felce o le bacche luminose. */
	public static class VasoPensile extends HorizontalDirectionalBlock {
		public static final BooleanProperty MURO = BooleanProperty.create("muro");
		public static final IntegerProperty PIANTA = IntegerProperty.create("pianta", 0, PIANTE.length - 1);
		private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 16, 12);

		public VasoPensile(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(MURO, false).setValue(PIANTA, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, MURO, PIANTA);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			Direction f = ctx.getClickedFace();
			if (f.getAxis().isHorizontal() && LumeBlock.muroRegge(ctx.getLevel(), ctx.getClickedPos(), f))
				return defaultBlockState().setValue(MURO, true).setValue(FACING, f);
			return appeso(ctx.getLevel(), ctx.getClickedPos()) ? defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()) : null;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return s.getValue(MURO) ? LumeBlock.muroRegge(level, pos, s.getValue(FACING)) : appeso(level, pos);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return !canSurvive(s, level, pos) ? Blocks.AIR.defaultBlockState() : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
			return FORMA;
		}

		static int indice(ItemStack st) {
			String k = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
			for (int i = 1; i < PIANTE.length; i++) if (PIANTE[i].equals(k)) return i;
			return 0;
		}

		static ItemStack oggetto(int i) {
			return i == 0 ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(PIANTE[i])));
		}

		@Override
		protected InteractionResult useItemOn(ItemStack stack, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			int i = indice(stack);
			if (i == 0 || s.getValue(PIANTA) != 0) return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (!level.isClientSide()) {
				level.setBlock(pos, s.setValue(PIANTA, i), 3);
				level.playSound(null, pos, SoundEvents.CROP_PLANTED.value(), SoundSource.BLOCKS, 1f, 1f);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			int i = s.getValue(PIANTA);
			if (i == 0) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				if (!player.getInventory().add(oggetto(i))) Block.popResource(level, pos, oggetto(i));
				level.setBlock(pos, s.setValue(PIANTA, 0), 3);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Orologio da parete: la lancetta delle ore segue il tempo del mondo (12 posizioni). */
	public static class Orologio extends HorizontalDirectionalBlock {
		public static final IntegerProperty ORA = IntegerProperty.create("ora", 0, 11);

		public Orologio(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ORA, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, ORA);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			Direction f = ctx.getClickedFace();
			if (!f.getAxis().isHorizontal() || !LumeBlock.muroRegge(ctx.getLevel(), ctx.getClickedPos(), f)) return null;
			return defaultBlockState().setValue(FACING, f).setValue(ORA, ora(ctx.getLevel()));
		}

		static int ora(Level level) {
			long t = level.getOverworldClockTime() % 24000L;
			return (int) ((t / 1000L + 6) % 12);
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return LumeBlock.muroRegge(level, pos, s.getValue(FACING));
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			return !canSurvive(s, level, pos) ? Blocks.AIR.defaultBlockState() : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
			return LumeBlock.box(s.getValue(FACING), 2, 2, 15, 14, 14, 16);
		}

		@Override
		protected void onPlace(BlockState s, Level level, BlockPos pos, BlockState old, boolean moved) {
			level.scheduleTick(pos, this, 20);
		}

		@Override
		protected void tick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
			int o = ora(level);
			if (s.getValue(ORA) != o) level.setBlock(pos, s.setValue(ORA, o), 2);
			level.scheduleTick(pos, this, 40);
		}
	}

	/** Manichino da allenamento: come un supporto per armature, ma mostra il danno e non si rompe (si toglie da accovacciati). */
	public static class Manichino extends ArmorStand {
		private int timer;

		public Manichino(EntityType<? extends ArmorStand> t, Level l) {
			super(t, l);
			setShowArms(true);
		}

		@Override
		public boolean hurtServer(ServerLevel level, DamageSource src, float danno) {
			if (isRemoved()) return false;
			if (src.getEntity() instanceof Player p && p.isShiftKeyDown()) {
				spawnAtLocation(level, new ItemStack(MANICHINO_ITEM));
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.NEUTRAL, 1f, 1f);
				discard();
				return true;
			}
			if (src.getEntity() == null && !src.isCreativePlayer()) return false;
			setCustomName(Component.literal(String.format(java.util.Locale.ROOT, "%.1f", danno)).withStyle(net.minecraft.ChatFormatting.RED));
			setCustomNameVisible(true);
			timer = 30;
			level.broadcastEntityEvent(this, (byte) 32);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.NEUTRAL, 0.6f, 1f);
			return true;
		}

		@Override
		public void tick() {
			super.tick();
			if (timer > 0 && --timer == 0) {
				setCustomName(null);
				setCustomNameVisible(false);
			}
		}
	}

	public static Item MANICHINO_ITEM;

	public static void registra() {
		for (String c : COLORI) {
			String n = c.isEmpty() ? "lampadario" : "lampadario_" + c;
			blocco(n, Lampadario::new, BlockBehaviour.Properties.of().strength(1.0f).noOcclusion()
				.sound(net.minecraft.world.level.block.SoundType.LANTERN).lightLevel(s -> s.getValue(LumeBlock.LIT) ? 12 : 0));
		}
		blocco("vaso_pensile", VasoPensile::new, BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion()
			.lightLevel(s -> s.getValue(VasoPensile.PIANTA) == BACCHE ? 7 : 0));
		blocco("orologio_parete", Orologio::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.0f).noOcclusion());

		ResourceKey<EntityType<?>> km = ResourceKey.create(Registries.ENTITY_TYPE, id("manichino"));
		MANICHINO = Registry.register(BuiltInRegistries.ENTITY_TYPE, km, EntityType.Builder.<Manichino>of(Manichino::new, MobCategory.MISC)
			.sized(0.5F, 1.975F).eyeHeight(1.7775F).clientTrackingRange(10).build(km));
		FabricDefaultAttributeRegistry.register(MANICHINO, ArmorStand.createAttributes());
		Identifier mi = id("manichino");
		MANICHINO_ITEM = Registry.register(BuiltInRegistries.ITEM, mi, new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, mi)).stacksTo(16)) {
			@Override
			public InteractionResult useOn(UseOnContext ctx) {
				if (ctx.getClickedFace() == Direction.DOWN) return InteractionResult.FAIL;
				Level level = ctx.getLevel();
				BlockPos pos = new BlockPlaceContext(ctx).getClickedPos();
				if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos.above()).canBeReplaced()) return InteractionResult.FAIL;
				if (level instanceof ServerLevel sl) {
					Manichino m = new Manichino(MANICHINO, level);
					float yaw = (float) Mth.floor((Mth.wrapDegrees(ctx.getRotation() - 180.0F) + 11.25F) / 22.5F) * 22.5F;
					m.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0);
					sl.addFreshEntity(m);
					level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
					ctx.getItemInHand().shrink(1);
				}
				return InteractionResult.SUCCESS;
			}
		});
		TAB.add(MANICHINO_ITEM);

		// barattolo vuoto con tappo di sughero (piazzabile come gli altri barattoli)
		Identifier bv = id("barattolo_vuoto");
		Item[] tieni = new Item[1];
		Block b = Registry.register(BuiltInRegistries.BLOCK, bv, new BarattoliBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT)
			.noOcclusion().instabreak().setId(ResourceKey.create(Registries.BLOCK, bv)), () -> tieni[0]));
		tieni[0] = Registry.register(BuiltInRegistries.ITEM, bv, new BlockItem(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, bv)).useBlockDescriptionPrefix()));
		TAB.add(tieni[0]);
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS).register(out -> TAB.forEach(out::accept));
	}
}
