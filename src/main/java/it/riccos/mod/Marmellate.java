package it.riccos.mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Marmellate a 4 morsi: oggetti per ogni livello, fino a 3 barattoli per blocco, ognuno col suo livello. */
public final class Marmellate {
	private Marmellate() {
	}

	public static final List<Item> TAB = new ArrayList<>();
	/** gusto -> oggetti per livello (indice 1..4). */
	public static final Map<String, Item[]> LIVELLI = new HashMap<>();

	static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath("riccos", s);
	}

	static String nome(String g, int liv) {
		return liv == 4 ? "marmellata_" + g : "marmellata_" + g + "_" + liv;
	}

	public static class Blocco extends Block {
		public static final IntegerProperty BARATTOLI = IntegerProperty.create("barattoli", 1, 3);
		public static final IntegerProperty M1 = IntegerProperty.create("m1", 1, 4);
		public static final IntegerProperty M2 = IntegerProperty.create("m2", 1, 4);
		public static final IntegerProperty M3 = IntegerProperty.create("m3", 1, 4);
		static final IntegerProperty[] M = {M1, M2, M3};
		private static final VoxelShape[] SHAPES = {Block.box(4, 0, 4, 12, 10, 12), Block.box(1, 0, 1, 15, 10, 15), Block.box(1, 0, 1, 15, 10, 15)};
		final String gusto;

		public Blocco(Properties p, String gusto) {
			super(p);
			this.gusto = gusto;
			registerDefaultState(stateDefinition.any().setValue(BARATTOLI, 1).setValue(M1, 4).setValue(M2, 4).setValue(M3, 4));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(BARATTOLI, M1, M2, M3);
		}

		int livello(ItemStack st) {
			Item[] l = LIVELLI.get(gusto);
			for (int i = 1; i <= 4; i++) if (st.is(l[i])) return i;
			return 0;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext ctx) {
			int liv = Math.max(1, livello(ctx.getItemInHand()));
			BlockState c = ctx.getLevel().getBlockState(ctx.getClickedPos());
			if (c.is(this)) {
				int n = Math.min(3, c.getValue(BARATTOLI) + 1);
				return c.setValue(BARATTOLI, n).setValue(M[n - 1], liv);
			}
			return defaultBlockState().setValue(M1, liv);
		}

		@Override
		protected boolean canBeReplaced(BlockState s, BlockPlaceContext ctx) {
			if (!ctx.isSecondaryUseActive() && livello(ctx.getItemInHand()) > 0 && s.getValue(BARATTOLI) < 3) return true;
			return super.canBeReplaced(s, ctx);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return SHAPES[s.getValue(BARATTOLI) - 1];
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
			return Block.canSupportCenter(level, pos.below(), Direction.UP);
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos np, BlockState ns, RandomSource r) {
			if (d == Direction.DOWN && !s.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
			return super.updateShape(s, level, t, pos, d, np, ns, r);
		}

		@Override
		protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState s, boolean data) {
			return new ItemStack(LIVELLI.get(gusto)[4]);
		}

		/** Mangia un morso: dal barattolo più consumato, o dal più pieno se accovacciato. */
		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!player.canEat(false)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				int n = s.getValue(BARATTOLI);
				int scelto = 0;
				for (int i = 1; i < n; i++) {
					int a = s.getValue(M[i]), b = s.getValue(M[scelto]);
					if (player.isShiftKeyDown() ? a > b : a < b) scelto = i;
				}
				player.getFoodData().eat(3, 0.25F);
				level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1F, 1F);
				if (gusto.equals("chorus")) new TeleportRandomlyConsumeEffect(Config.raggioChorus, true).apply(level, ItemStack.EMPTY, player);
				int liv = s.getValue(M[scelto]) - 1;
				if (liv > 0) level.setBlock(pos, s.setValue(M[scelto], liv), 3);
				else {
					ItemStack vuoto = new ItemStack(BuiltInRegistries.ITEM.getValue(id("barattolo_vuoto")));
					if (!player.getInventory().add(vuoto)) Block.popResource(level, pos, vuoto);
					if (n == 1) level.removeBlock(pos, false);
					else {
						BlockState ns = s.setValue(BARATTOLI, n - 1);
						for (int i = scelto; i < n - 1; i++) ns = ns.setValue(M[i], s.getValue(M[i + 1]));
						level.setBlock(pos, ns, 3);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState s, Player player) {
			if (!level.isClientSide() && !player.isCreative())
				for (int i = 0; i < s.getValue(BARATTOLI); i++) Block.popResource(level, pos, new ItemStack(LIVELLI.get(gusto)[s.getValue(M[i])]));
			return super.playerWillDestroy(level, pos, s, player);
		}
	}

	public static void registra() {
		Item vuoto = BuiltInRegistries.ITEM.getValue(id("barattolo_vuoto"));
		Item[][] frutti = {{RiccosMod.MIRTILLI}, {Items.SWEET_BERRIES}, {Items.GLOW_BERRIES}, {Items.APPLE}, {Items.PUMPKIN}, {Items.CHORUS_FRUIT}, {RiccosMod.FRAGOLE}, {FicoRosa.FRUTTO}};
		for (int g = 0; g < RiccosMod.MARMELLATE.length; g++) {
			String gusto = RiccosMod.MARMELLATE[g];
			Identifier bi = id("marmellata_" + gusto);
			BlockBehaviour.Properties p = BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).noOcclusion().instabreak().noLootTable()
				.setId(ResourceKey.create(Registries.BLOCK, bi));
			if (gusto.equals("bacche_luminose")) p = p.lightLevel(st -> 3 + 3 * st.getValue(Blocco.BARATTOLI));
			Block b = Registry.register(BuiltInRegistries.BLOCK, bi, new Blocco(p, gusto));
			Item[] l = new Item[5];
			LIVELLI.put(gusto, l);
			Item resto = vuoto;
			// dal livello più basso al pieno, così il pieno resta l'oggetto "del blocco"
			for (int liv = 1; liv <= 4; liv++) {
				Identifier ii = id(nome(gusto, liv));
				Consumable cons = gusto.equals("chorus")
					? Consumable.builder().onConsume(new TeleportRandomlyConsumeEffect(Config.raggioChorus, true)).build()
					: Consumables.DEFAULT_FOOD;
				Item it = Registry.register(BuiltInRegistries.ITEM, ii, new BlockItem(b, new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, ii)).stacksTo(16)
					.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.25F).build(), cons)
					.component(DataComponents.USE_COOLDOWN, new UseCooldown(Config.pausaMorsi / 20F, java.util.Optional.of(bi)))
					.usingConvertsTo(resto).craftRemainder(resto).useItemDescriptionPrefix()));
				l[liv] = it;
				resto = it;
			}
			TAB.add(l[4]);
			List<java.util.function.Predicate<ItemStack>> ingr = new ArrayList<>();
			ingr.add(Cucina.di(Items.SUGAR));
			int quanti = gusto.equals("zucca") ? 1 : 3;
			for (int k = 0; k < quanti; k++) ingr.add(Cucina.di(frutti[g]));
			Cucina.PENTOLA.add(new Cucina.RicettaPentola(ingr, vuoto, l[4], 1, 200));
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS)
			.register(out -> TAB.forEach(out::accept));
	}
}
