package it.riccos.mod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tronchetti di legna (cataste fino a 4), ceppi spezzati e segheria per il legno. */
public final class Legna {
	public static final String[] LEGNI = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "crimson", "warped", "willow", "baobab", "palm", "charcoal"};
	public static Block SEGHERIA;
	public static net.minecraft.world.inventory.MenuType<SegheriaMenu> SEGHERIA_MENU;
	public static net.minecraft.world.entity.EntityType<Sedile> SEDILE;

	/** Legno: tronchi e assi, gli unici oggetti che la segheria accetta (e che il tagliapietre rifiuta). */
	public static boolean legno(net.minecraft.world.item.ItemStack st) {
		return st.is(net.minecraft.tags.ItemTags.LOGS) || st.is(net.minecraft.tags.ItemTags.PLANKS)
			|| BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().startsWith("charcoal_log");
	}

	private Legna() {
	}

	static Identifier id(String n) {
		return Identifier.fromNamespaceAndPath("riccos", n);
	}

	static BlockBehaviour.Properties bp(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	/** Ceppo spezzato: mezzo tronco, da sgabello vicino al falò. */
	public static class Ceppo extends Block {
		private static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 8, 14);

		public Ceppo(Properties p) {
			super(p);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (player.isShiftKeyDown() || player.isPassenger()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				if (!level.getEntitiesOfClass(Sedile.class, new net.minecraft.world.phys.AABB(pos)).isEmpty()) return InteractionResult.FAIL;
				Sedile sed = new Sedile(SEDILE, level);
				sed.setPos(pos.getX() + 0.5, pos.getY() + 0.45, pos.getZ() + 0.5);
				level.addFreshEntity(sed);
				player.startRiding(sed);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}
	}

	/** Sedile invisibile sul ceppo (come un cuscino): niente vita, sparisce quando ti alzi o il ceppo non c'è più. */
	public static class Sedile extends net.minecraft.world.entity.Entity {
		public Sedile(net.minecraft.world.entity.EntityType<?> t, Level l) {
			super(t, l);
			noPhysics = true;
		}

		@Override
		protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {
		}

		@Override
		public boolean hurtServer(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource src, float d) {
			return false;
		}

		@Override
		protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
		}

		@Override
		protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
		}

		@Override
		public void tick() {
			super.tick();
			if (!level().isClientSide() && (getPassengers().isEmpty() || !(level().getBlockState(blockPosition()).getBlock() instanceof Ceppo))) discard();
		}
	}

	/** Menu della segheria: è il menu del tagliapietre, ma resta aperto sulla segheria. */
	public static class SegheriaMenu extends StonecutterMenu {
		private final ContainerLevelAccess accesso;

		public SegheriaMenu(int id, Inventory inv) {
			this(id, inv, ContainerLevelAccess.NULL);
		}

		public SegheriaMenu(int id, Inventory inv, ContainerLevelAccess a) {
			super(id, inv, a);
			accesso = a;
		}

		@Override
		public net.minecraft.world.inventory.MenuType<?> getType() {
			return SEGHERIA_MENU;
		}

		@Override
		public boolean stillValid(Player p) {
			return stillValid(accesso, p, SEGHERIA);
		}
	}

	public static class Segheria extends Block {
		private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 9, 16);

		public Segheria(Properties p) {
			super(p);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide())
				player.openMenu(new SimpleMenuProvider((id, inv, pl) -> new SegheriaMenu(id, inv, ContainerLevelAccess.create(level, pos)),
					Component.translatable("container.riccos.segheria")));
			return InteractionResult.SUCCESS;
		}
	}

	public static void registra() {
		for (String l : LEGNI) {
			Block base = l.equals("crimson") || l.equals("warped") ? Blocks.CRIMSON_PLANKS : Blocks.OAK_PLANKS;
			String cp = l + "_stump";
			Block ce = Registry.register(BuiltInRegistries.BLOCK, id(cp), new Ceppo(bp(cp, base).strength(2.0F)));
			Registry.register(BuiltInRegistries.ITEM, id(cp), new BlockItem(ce, ip(cp).useBlockDescriptionPrefix()));
		}
		// falò di salice e pioppo (Nemo's Campfires, MIT): normale, delle anime, di rame
		for (String l : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar", "willow", "baobab", "palm"})
			for (String v : new String[] {"", "soul_", "copper_"}) {
				if (l.equals("oak") && !v.equals("copper_")) continue;
				String n = l + "_" + v + "campfire";
				Block f = Registry.register(BuiltInRegistries.BLOCK, id(n), new net.minecraft.world.level.block.CampfireBlock(!v.equals("soul_"), v.equals("soul_") ? 2 : 1,
					bp(n, v.equals("soul_") ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE)));
				Registry.register(BuiltInRegistries.ITEM, id(n), new BlockItem(f, ip(n).useBlockDescriptionPrefix()));
				((net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType) net.minecraft.world.level.block.entity.BlockEntityTypes.CAMPFIRE).addValidBlock(f);
			}
		SEGHERIA = Registry.register(BuiltInRegistries.BLOCK, id("segheria"), new Segheria(bp("segheria", Blocks.OAK_PLANKS).noOcclusion().strength(2.0F)));
		Registry.register(BuiltInRegistries.ITEM, id("segheria"), new BlockItem(SEGHERIA, ip("segheria").useBlockDescriptionPrefix()));
		SEGHERIA_MENU = Registry.register(BuiltInRegistries.MENU, id("segheria"), new net.minecraft.world.inventory.MenuType<>(SegheriaMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
		net.minecraft.resources.ResourceKey<net.minecraft.world.entity.EntityType<?>> ks = ResourceKey.create(Registries.ENTITY_TYPE, id("sedile"));
		SEDILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ks, net.minecraft.world.entity.EntityType.Builder.<Sedile>of(Sedile::new, net.minecraft.world.entity.MobCategory.MISC)
			.sized(0.01F, 0.01F).noLootTable().clientTrackingRange(10).build(ks));
	}
}
