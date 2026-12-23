package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

/**
 * Armatura luminosa: al tavolo da forgia, armatura al centro e inchiostro luminoso a destra (senza stampo).
 * Chi la indossa fa un po' di luce: un blocco di luce invisibile che lo segue e sparisce quando se ne va.
 */
public class ArmaturaLuminosa extends SimpleSmithingRecipe {
	static final String CHIAVE = "riccos_luminosa";
	static final String[] ARMATURE = {"leather", "chainmail", "iron", "golden", "diamond", "netherite", "copper"};
	static final String[] PEZZI = {"helmet", "chestplate", "leggings", "boots"};

	public static final MapCodec<ArmaturaLuminosa> MAP_CODEC = MapCodec.unit(() -> new ArmaturaLuminosa(new Recipe.CommonInfo(false)));
	public static final StreamCodec<RegistryFriendlyByteBuf, ArmaturaLuminosa> STREAM_CODEC = StreamCodec.unit(new ArmaturaLuminosa(new Recipe.CommonInfo(false)));
	public static final RecipeSerializer<ArmaturaLuminosa> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient base;
	private final Ingredient inchiostro = Ingredient.of(Items.GLOW_INK_SAC);

	public ArmaturaLuminosa(Recipe.CommonInfo info) {
		super(info);
		java.util.List<Item> armi = new java.util.ArrayList<>();
		for (String a : ARMATURE) for (String p : PEZZI) BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace(a + "_" + p)).ifPresent(armi::add);
		armi.add(Items.TURTLE_HELMET);
		base = Ingredient.of(armi.stream());
	}

	static boolean luminosa(ItemStack st) {
		CustomData d = st.get(DataComponents.CUSTOM_DATA);
		return d != null && d.copyTag().getBooleanOr(CHIAVE, false);
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput in) {
		ItemStack b = in.base();
		if (luminosa(b)) return ItemStack.EMPTY;
		ItemStack out = b.copyWithCount(1);
		CompoundTag t = out.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		t.putBoolean(CHIAVE, true);
		out.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
		out.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); // luccica, così si riconosce
		return out;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return Optional.empty();
	}

	@Override
	public Ingredient baseIngredient() {
		return base;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return Optional.of(inchiostro);
	}

	@Override
	public RecipeSerializer<ArmaturaLuminosa> getSerializer() {
		return SERIALIZER;
	}

	@Override
	protected PlacementInfo createPlacementInfo() {
		return PlacementInfo.createFromOptionals(List.of(Optional.empty(), Optional.of(base), Optional.of(inchiostro)));
	}

	// ---------------- la luce che segue chi la indossa ----------------
	private record Luce(ResourceKey<Level> mondo, BlockPos pos) {
	}

	private static final Map<UUID, Luce> LUCI = new HashMap<>();

	private static void spegni(net.minecraft.server.MinecraftServer srv, UUID id) {
		Luce l = LUCI.remove(id);
		if (l == null) return;
		ServerLevel w = srv.getLevel(l.mondo());
		if (w == null || !w.isLoaded(l.pos())) return;
		BlockState s = w.getBlockState(l.pos());
		if (s.is(Blocks.LIGHT)) w.setBlock(l.pos(), s.getValue(BlockStateProperties.WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
	}

	static void aggiorna(ServerPlayer p) {
		int pezzi = 0;
		for (EquipmentSlot sl : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
			if (luminosa(p.getItemBySlot(sl))) pezzi++;
		var srv = p.level().getServer();
		if (pezzi == 0 || p.isSpectator() || p.isRemoved()) { spegni(srv, p.getUUID()); return; }
		ServerLevel w = (ServerLevel) p.level();
		BlockPos qui = BlockPos.containing(p.getX(), p.getEyeY() - 0.5, p.getZ());
		Luce prima = LUCI.get(p.getUUID());
		if (prima != null && prima.pos().equals(qui) && prima.mondo() == w.dimension()) return;
		BlockState s = w.getBlockState(qui);
		boolean acqua = s.is(Blocks.WATER) && s.getFluidState().isSource();
		if (!s.isAir() && !acqua) return;   // non sostituisco niente: se lì c'è un blocco, la luce resta dov'era
		spegni(srv, p.getUUID());
		int livello = 4 + pezzi;            // da 5 (un pezzo) a 8 (armatura completa): luce bassa
		w.setBlock(qui, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, livello).setValue(BlockStateProperties.WATERLOGGED, acqua), 3);
		LUCI.put(p.getUUID(), new Luce(w.dimension(), qui));
	}

	public static void registra() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath("riccos", "armatura_luminosa"), SERIALIZER);
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(srv -> {
			for (ServerPlayer p : srv.getPlayerList().getPlayers()) aggiorna(p);
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((h, srv) -> spegni(srv, h.player.getUUID()));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(srv -> {
			for (UUID id : new java.util.ArrayList<>(LUCI.keySet())) spegni(srv, id);
		});
	}
}
