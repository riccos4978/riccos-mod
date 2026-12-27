package it.riccos.mod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Farmer's Delight (vectorwing, licenza MIT) dentro riccos's mod: cibi, coltelli, tagliere da taglio, piatti grandi, torte, cavolo. */
public final class FD {
	private FD() {
	}

	public static final Set<String> IDS = new HashSet<>();
	public static final List<Item> TAB = new ArrayList<>();
	public static Holder<MobEffect> COMFORT, NOURISHMENT;
	public static Block TAGLIERE;
	public static BlockEntityType<TagliereBE> TAGLIERE_BE;

	static Identifier id(String s) {
		return s.contains(":") ? Names.parse(s) : Names.id(s);
	}

	static JsonArray readJson(String f) {
		return JsonParser.parseReader(new InputStreamReader(FD.class.getResourceAsStream("/data/riccos/fd/" + f))).getAsJsonArray();
	}

	static Item item(String s) {
		return BuiltInRegistries.ITEM.getValue(id(s));
	}

	/** Ingrediente da JSON: "#tag", "id", oppure lista di alternative. */
	static Predicate<ItemStack> ingr(JsonElement e) {
		if (e.isJsonArray()) {
			List<Predicate<ItemStack>> l = new ArrayList<>();
			for (JsonElement x : e.getAsJsonArray()) l.add(ingr(x));
			return st -> l.stream().anyMatch(p -> p.test(st));
		}
		String s = e.getAsString();
		if (s.startsWith("#")) return new IngrTag(TagKey.create(Registries.ITEM, id(s.substring(1))));
		Item i = item(s);
		if (s.equals("riccos:salsa_pomodoro")) return Kitchen.ingredient(java.util.Arrays.copyOfRange(new Item[] {item("salsa_pomodoro"), item("salsa_pomodoro_3"), item("salsa_pomodoro_2"), item("salsa_pomodoro_1")}, 0, 4));
		return Kitchen.ingredient(i);
	}

	public record IngrTag(TagKey<Item> tag) implements Predicate<ItemStack> {
		@Override
		public boolean test(ItemStack st) {
			return st.is(tag);
		}
	}

	static Holder<MobEffect> effetto(String n) {
		if (n.equals("COMFORT")) return COMFORT;
		if (n.equals("NOURISHMENT")) return NOURISHMENT;
		try {
			@SuppressWarnings("unchecked")
			Holder<MobEffect> h = (Holder<MobEffect>) MobEffects.class.getField(n).get(null);
			return h;
		} catch (Exception ex) {
			return null;
		}
	}

	// ---------- effetti ----------
	/** Nutrimento: la fame non scende finché dura. */
	static class Nutrimento extends MobEffect {
		Nutrimento() {
			super(MobEffectCategory.BENEFICIAL, 0xCC7A32);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int d, int a) {
			return true;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amp) {
			if (e instanceof Player p) p.getFoodData().addExhaustion(-0.05F);
			return true;
		}
	}

	/** Comodità: niente lentezza, debolezza o fame, e ci si cura piano piano se si è sazi. */
	static class Comodita extends MobEffect {
		Comodita() {
			super(MobEffectCategory.BENEFICIAL, 0xB1834D);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int d, int a) {
			return d % 80 == 0 || d % 20 == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amp) {
			e.removeEffect(MobEffects.SLOWNESS);
			e.removeEffect(MobEffects.WEAKNESS);
			e.removeEffect(MobEffects.HUNGER);
			if (e instanceof Player p && p.getFoodData().getSaturationLevel() == 0 && p.getHealth() < p.getMaxHealth() && level.getGameTime() % 80 == 0) p.heal(1.0F);
			return true;
		}
	}

	// ---------- piatti grandi e torte ----------
	public static class Festa extends Block {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 8, 15);
		final String[] porzioni;
		final boolean ciotola, torta;

		public Festa(Properties p, String porzioni, boolean ciotola, boolean torta) {
			super(p);
			this.porzioni = porzioni.split(",");
			this.ciotola = ciotola;
			this.torta = torta;
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(prop(), max()));
		}

		IntegerProperty prop() {
			return Festa4.SERVINGS;
		}

		int max() {
			return 4;
		}

		int rimaste(BlockState s) {
			return torta ? 4 - s.getValue(Torta.BITES) : s.getValue(prop());
		}

		BlockState togli(BlockState s) {
			return torta ? s.setValue(Torta.BITES, s.getValue(Torta.BITES) + 1) : s.setValue(prop(), s.getValue(prop()) - 1);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
			return l.getBlockState(p.below()).isSolid();
		}

		ItemStack porzione(Level level) {
			return new ItemStack(item(porzioni[level.getRandom().nextInt(porzioni.length)]));
		}

		void dopo(BlockState s, Level level, BlockPos pos) {
			BlockState n = togli(s);
			if (rimaste(n) <= 0 && torta) level.removeBlock(pos, false);
			else level.setBlock(pos, n, 3);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			boolean prende = (ciotola && st.is(Items.BOWL)) || (!ciotola && st.is(TagKey.create(Registries.ITEM, id("c:tools/knife"))));
			if (!prende || rimaste(s) <= 0) return super.useItemOn(st, s, level, pos, player, hand, hit);
			if (!level.isClientSide()) {
				ItemStack p = porzione(level);
				if (ciotola && !player.isCreative()) st.shrink(1);
				if (!player.getInventory().add(p)) Block.popResource(level, pos, p);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
				dopo(s, level, pos);
			}
			return InteractionResult.SUCCESS;
		}

		/** A mano vuota: si mangia una porzione direttamente. */
		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (rimaste(s) <= 0) {
				if (!level.isClientSide()) {
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 0.8F);
					level.removeBlock(pos, false);
				}
				return InteractionResult.SUCCESS;
			}
			FoodProperties f = porzione(level).get(net.minecraft.core.component.DataComponents.FOOD);
			if (f == null || !player.canEat(false)) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				player.getFoodData().eat(f.nutrition(), f.saturation() / Math.max(1, 2f * f.nutrition()));
				level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1F, 1F);
				dopo(s, level, pos);
			}
			return InteractionResult.SUCCESS;
		}
	}

	public static class Festa4 extends Festa {
		public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);

		public Festa4(Properties p, String porz, boolean ciotola) {
			super(p, porz, ciotola, false);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SERVINGS);
		}
	}

	public static class Festa8 extends Festa {
		public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 8);

		public Festa8(Properties p, String porz, boolean ciotola) {
			super(p, porz, ciotola, false);
		}

		@Override
		IntegerProperty prop() {
			return SERVINGS;
		}

		@Override
		int max() {
			return 8;
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, SERVINGS);
		}
	}

	public static class Torta extends Festa {
		public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 3);

		public Torta(Properties p, String fetta) {
			super(p, fetta, false, true);
		}

		@Override
		IntegerProperty prop() {
			return BITES;
		}

		@Override
		int max() {
			return 0;
		}

		@Override
		BlockState togli(BlockState s) {
			int b = s.getValue(BITES);
			return b >= 3 ? s : s.setValue(BITES, b + 1);
		}

		@Override
		void dopo(BlockState s, Level level, BlockPos pos) {
			if (s.getValue(BITES) >= 3) level.removeBlock(pos, false);
			else level.setBlock(pos, s.setValue(BITES, s.getValue(BITES) + 1), 3);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING, BITES);
		}
	}

	// ---------- tagliere da taglio ----------
	public record Taglio(Predicate<ItemStack> in, String tool, List<JsonObject> out, String suono) {
	}

	public static final List<Taglio> TAGLI = new ArrayList<>();

	static boolean attrezzo(ItemStack st, String tool) {
		if (tool.startsWith("#")) {
			String t = tool.substring(1);
			if (t.equals("minecraft:axes")) return st.is(net.minecraft.tags.ItemTags.AXES);
			if (t.equals("minecraft:pickaxes")) return st.is(net.minecraft.tags.ItemTags.PICKAXES);
			if (t.equals("minecraft:shovels")) return st.is(net.minecraft.tags.ItemTags.SHOVELS);
			if (t.equals("minecraft:hoes")) return st.is(net.minecraft.tags.ItemTags.HOES);
			if (t.equals("c:tools/shear")) return st.is(Items.SHEARS);
			return st.is(TagKey.create(Registries.ITEM, id(t)));
		}
		return st.is(item(tool));
	}

	public static class TagliereBlock extends BaseEntityBlock {
		public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
		private static final VoxelShape FORMA = box(1, 0, 1, 15, 1, 15);

		public TagliereBlock(Properties p) {
			super(p);
			registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
			return FORMA;
		}

		@Override
		protected RenderShape getRenderShape(BlockState s) {
			return RenderShape.MODEL;
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new TagliereBE(pos, s);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack st, BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof TagliereBE be)) return InteractionResult.PASS;
			if (be.sopra.isEmpty()) {
				if (st.isEmpty()) return InteractionResult.PASS;
				if (!level.isClientSide()) {
					be.sopra = st.copyWithCount(1);
					if (!player.isCreative()) st.shrink(1);
					level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1F, 0.8F);
					be.refresh();
				}
				return InteractionResult.SUCCESS;
			}
			for (Taglio t : TAGLI) {
				if (!t.in().test(be.sopra) || !attrezzo(st, t.tool())) continue;
				if (!level.isClientSide()) {
					for (JsonObject o : t.out()) {
						float p = o.get("p").getAsFloat();
						if (level.getRandom().nextFloat() > p) continue;
						Block.popResource(level, pos.above(), new ItemStack(item(o.get("id").getAsString()), o.get("n").getAsInt()));
					}
					SoundEvent snd = t.suono() != null ? BuiltInRegistries.SOUND_EVENT.getValue(Names.parse(t.suono())) : SoundEvents.SHEEP_SHEAR;
					level.playSound(null, pos, snd != null ? snd : SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1F);
					if (st.isDamageableItem()) st.hurtAndBreak(1, player, hand);
					be.sopra = ItemStack.EMPTY;
					be.refresh();
				}
				return InteractionResult.SUCCESS;
			}
			return useWithoutItem(s, level, pos, player, hit);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!(level.getBlockEntity(pos) instanceof TagliereBE be) || be.sopra.isEmpty()) return InteractionResult.PASS;
			if (!level.isClientSide()) {
				if (!player.getInventory().add(be.sopra)) Block.popResource(level, pos.above(), be.sopra);
				be.sopra = ItemStack.EMPTY;
				be.refresh();
			}
			return InteractionResult.SUCCESS;
		}
	}

	public static class TagliereBE extends BlockEntity {
		public ItemStack sopra = ItemStack.EMPTY;

		public TagliereBE(BlockPos pos, BlockState s) {
			super(TAGLIERE_BE, pos, s);
		}

		void refresh() {
			setChanged();
			if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}

		@Override
		protected void loadAdditional(ValueInput in) {
			super.loadAdditional(in);
			sopra = in.read("sopra", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		}

		@Override
		protected void saveAdditional(ValueOutput out) {
			super.saveAdditional(out);
			out.store("sopra", ItemStack.OPTIONAL_CODEC, sopra);
		}

		@Override
		public Packet<ClientGamePacketListener> getUpdatePacket() {
			return ClientboundBlockEntityDataPacket.create(this);
		}

		@Override
		public CompoundTag getUpdateTag(HolderGetter.Provider r) {
			return saveWithoutMetadata(r);
		}

		@Override
		public void preRemoveSideEffects(BlockPos pos, BlockState state) {
			super.preRemoveSideEffects(pos, state);
			if (level != null && !level.isClientSide() && !sopra.isEmpty()) Block.popResource(level, pos, sopra);
		}
	}

	// ---------- registrazione ----------
	static Item reg(String n, Item i) {
		IDS.add(n);
		Item it = Registry.register(BuiltInRegistries.ITEM, id(n), i);
		TAB.add(it);
		return it;
	}

	static Item.Properties ip(String n) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n)));
	}

	static BlockBehaviour.Properties bp(String n, Block base) {
		return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(n)));
	}

	static Block registerBlock(String n, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, id(n), b);
	}

	/** Oggetti nostri le cui ricette ora sono quelle originali della Farmer's Delight. */
	static final Set<String> SOSTITUITI = Set.of("panino_manzo_verdure", "panino_pollo_verdure", "panino_maiale_verdure", "panino_montone_verdure",
		"pollo_arrosto", "prosciutto_miele", "zucca_ripiena", "zuppa_zucca", "patata_ripiena", "polpette_salsa", "manzo_umido", "macedonia", "insalata_mista", "zuppa_pesce");

	public static void register() {
		COMFORT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id("comfort"), new Comodita());
		NOURISHMENT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id("nourishment"), new Nutrimento());

		List<JsonObject> blocchi = new ArrayList<>();
		java.util.Map<String, String> resti = new java.util.HashMap<>();
		for (JsonElement el : readJson("oggetti.json")) {
			JsonObject o = el.getAsJsonObject();
			String n = o.get("id").getAsString(), k = o.get("kind").getAsString();
			if (o.has("resto")) resti.put("riccos:" + n, o.get("resto").getAsString());
			switch (k) {
				case "item" -> reg(n,
					// il pomodoro marcio si lancia come una palla di neve e nella compostiera riempie sempre un livello
					n.equals("rotten_tomato") ? new net.minecraft.world.item.SnowballItem(proprieta(n, o).stacksTo(16)
						.compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE))
					: new Item(proprieta(n, o)));
				case "knife" -> {
					ToolMaterial m = n.startsWith("flint") ? ToolMaterial.STONE : n.startsWith("golden") ? ToolMaterial.GOLD
						: n.startsWith("diamond") ? ToolMaterial.DIAMOND : n.startsWith("netherite") ? ToolMaterial.NETHERITE : ToolMaterial.IRON;
					Item.Properties p = ip(n).sword(m, 0.5F, -2.0F);
					if (m == ToolMaterial.NETHERITE) p = p.fireResistant();
					reg(n, new Item(p));
				}
				default -> blocchi.add(o);
			}
		}
		for (JsonObject o : blocchi) {
			String n = o.get("id").getAsString(), k = o.get("kind").getAsString();
			Block b = switch (k) {
				case "crate" -> registerBlock(n, new Block(bp(n, Blocks.OAK_PLANKS)));
				case "cutting_board" -> TAGLIERE = registerBlock(n, new TagliereBlock(bp(n, Blocks.OAK_PLANKS).noOcclusion()));
				case "feast" -> {
					String porz = o.get("porzione").getAsString();
					if (n.equals("rice_roll_medley_block")) porz = "kelp_roll_slice,salmon_roll,cod_roll";
					boolean ciot = o.get("ciotola").getAsBoolean();
					BlockBehaviour.Properties p = bp(n, Blocks.CAKE).noOcclusion();
					yield registerBlock(n, o.get("servings").getAsInt() == 8 ? new Festa8(p, porz, ciot)
						: n.endsWith("_block") ? new Festa4(p, porz, ciot) : new Torta(p, porz));
				}
				default -> null;
			};
			if (b != null) reg(n, new BlockItem(b, ip(n).stacksTo(k.equals("feast") ? 1 : 64).useBlockDescriptionPrefix()));
		}
		// casse e sacchi (Crate Delight, MIT)
		for (JsonElement el : readJson("casse.json")) {
			String n = el.getAsString();
			Block b = registerBlock(n, new Block(bp(n, n.endsWith("_bag") ? Blocks.HAY_BLOCK : Blocks.OAK_PLANKS)));
			reg(n, new BlockItem(b, ip(n).useBlockDescriptionPrefix()));
		}
		// case dello chef nei villaggi (Chefs Delight, MIT)
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			var pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
			for (String v : new String[] {"plains", "desert", "savanna", "snowy", "taiga"}) {
				casa(pools, "minecraft:village/" + v + "/houses", "riccos:village/houses/" + v + "_chef_house", 3);
				casa(pools, "minecraft:village/" + v + "/houses", "riccos:village/houses/" + v + "_cook_house", 3);
			}
		});
		TAGLIERE_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("cutting_board"), new BlockEntityType<>(TagliereBE::new, Set.of(TAGLIERE)));

		// ricette: tolgo le nostre per gli oggetti che ora usano quelle della Farmer's Delight
		Kitchen.PENTOLA.removeIf(r -> SOSTITUITI.contains(Names.percorso(BuiltInRegistries.ITEM.getKey(r.risultato()))));
		Kitchen.TAGLIERE.removeIf(r -> SOSTITUITI.contains(Names.percorso(BuiltInRegistries.ITEM.getKey(r.risultato()))));
		for (JsonElement el : readJson("pentola.json")) {
			JsonObject o = el.getAsJsonObject();
			List<Predicate<ItemStack>> in = new ArrayList<>();
			for (JsonElement x : o.getAsJsonArray("ingr")) in.add(ingr(x));
			Item out = item(o.get("out").getAsString());
			if (out == Items.AIR) continue;
			String oid = o.get("out").getAsString();
			Item cont = resti.containsKey(oid) ? item(resti.get(oid)) : Kitchen.CONTENITORE.get(out);
			if (cont == null && BuiltInRegistries.ITEM.getKey(out).getNamespace().equals("minecraft")) cont = Items.BOWL;
			Kitchen.PENTOLA.add(new Kitchen.RicettaPentola(in, cont, out, o.get("n").getAsInt(), o.get("tempo").getAsInt()));
			if (cont != null) Kitchen.CONTENITORE.put(out, cont);
		}
		for (JsonElement el : readJson("taglio.json")) {
			JsonObject o = el.getAsJsonObject();
			List<JsonObject> out = new ArrayList<>();
			for (JsonElement x : o.getAsJsonArray("out")) out.add(x.getAsJsonObject());
			TAGLI.add(new Taglio(ingr(o.get("in")), o.get("tool").getAsString(), out, o.has("sound") && !o.get("sound").isJsonNull() ? o.get("sound").getAsString() : null));
		}
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS)
			.register(out -> TAB.forEach(out::accept));
	}

	static void casa(Registry<net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool> pools, String pool, String nbt, int peso) {
		var p = pools.getValue(Names.parse(pool));
		if (p == null) return;
		var el = net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement.single(nbt)
			.apply(net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection.RIGID);
		for (int i = 0; i < peso; i++) p.templates.add(el);
		List<com.mojang.datafixers.util.Pair<net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement, Integer>> raw = new ArrayList<>(p.rawTemplates);
		raw.add(com.mojang.datafixers.util.Pair.of(el, peso));
		p.rawTemplates = raw;
	}

	static Item.Properties proprieta(String n, JsonObject o) {
		Item.Properties p = ip(n);
		boolean drink = o.has("drink");
		if (o.has("resto")) {
			Item r = item(o.get("resto").getAsString());
			p = p.stacksTo(16).usingConvertsTo(r).craftRemainder(r);
		}
		if (o.has("food")) {
			JsonObject f = o.getAsJsonObject("food");
			int nut = f.get("n").getAsInt();
			FoodProperties.Builder fb = new FoodProperties.Builder().nutrition(nut).saturationModifier(f.get("s").getAsFloat());
			if (f.get("always").getAsBoolean()) fb = fb.alwaysEdible();
			Consumable.Builder cb = drink ? Consumable.builder().consumeSeconds(1.6F).animation(net.minecraft.world.item.ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK).hasConsumeParticles(false)
				: Consumable.builder();
			for (JsonElement e : f.getAsJsonArray("eff")) {
				JsonArray a = e.getAsJsonArray();
				Holder<MobEffect> h = effetto(a.get(0).getAsString());
				if (h != null) cb = cb.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(h, a.get(1).getAsInt(), a.get(2).getAsInt()), a.get(3).getAsFloat()));
			}
			p = p.food(fb.build(), cb.build());
		} else if (o.has("milk")) {
			p = p.stacksTo(16).usingConvertsTo(item("riccos:bottiglia_allungata")).craftRemainder(item("riccos:bottiglia_allungata")).component(net.minecraft.core.component.DataComponents.CONSUMABLE,
				Consumable.builder().consumeSeconds(1.6F).animation(net.minecraft.world.item.ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK)
					.hasConsumeParticles(false).onConsume(ClearAllStatusEffectsConsumeEffect.INSTANCE).build());
		}
		return p;
	}
}
