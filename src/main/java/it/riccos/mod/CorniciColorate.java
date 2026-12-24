package it.riccos.mod;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Cornici colorate: shift + clic col colorante su una cornice (normale o luminosa) le dà uno dei 16 colori. */
public final class CorniciColorate {
	/** 0 = colore vanilla, 1..16 = colore del colorante (id + 1). */
	public static final AttachmentType<Integer> COLORE = AttachmentRegistry.<Integer>builder()
		.persistent(com.mojang.serialization.Codec.INT)
		.syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all())
		.buildAndRegister(Fango.id("colore_cornice"));
	public static Block MODELLO;
	/** [colore 1..16][0 normale, 1 luminosa] */
	public static final Item[][] ITEM = new Item[17][2];

	/** Colore (1..16) di un colorante, 0 se non lo è. */
	static int colore(Item it) {
		String p = it.riccos.mod.Nomi.percorso(BuiltInRegistries.ITEM.getKey(it));
		if (!p.endsWith("_dye")) return 0;
		for (DyeColor d : DyeColor.values()) if (p.equals(d.getSerializedName() + "_dye")) return d.getId() + 1;
		return 0;
	}

	public static ItemStack oggetto(int colore, boolean luminosa) {
		return new ItemStack(ITEM[colore][luminosa ? 1 : 0]);
	}

	/** Cornice colorata in mano: si piazza come quella vanilla, già colorata. */
	public static class Oggetto extends Item {
		final int colore;
		final boolean luminosa;

		public Oggetto(Item.Properties p, int colore, boolean luminosa) {
			super(p);
			this.colore = colore;
			this.luminosa = luminosa;
		}

		@Override
		public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
			var dir = ctx.getClickedFace();
			var at = ctx.getClickedPos().relative(dir);
			var pl = ctx.getPlayer();
			var stack = ctx.getItemInHand();
			if (pl != null && !pl.mayUseItemAt(at, dir, stack)) return InteractionResult.FAIL;
			var level = ctx.getLevel();
			ItemFrame f = luminosa ? new net.minecraft.world.entity.decoration.GlowItemFrame(level, at, dir) : new ItemFrame(level, at, dir);
			if (!f.canBePlaced()) return InteractionResult.CONSUME;
			if (!level.isClientSide()) {
				f.setAttached(COLORE, colore);
				f.playPlacementSound();
				level.gameEvent(pl, net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE, f.position());
				level.addFreshEntity(f);
			}
			stack.shrink(1);
			return InteractionResult.SUCCESS;
		}
	}

	private CorniciColorate() {}

	/** Blocco finto che tiene i 32 modelli delle cornici colorate. */
	public static class Modello extends Block {
		public static final IntegerProperty C = IntegerProperty.create("colore", 1, 16);
		public static final BooleanProperty LUMINOSA = BooleanProperty.create("luminosa");

		public Modello(BlockBehaviour.Properties p) {
			super(p);
			registerDefaultState(stateDefinition.any().setValue(C, 1).setValue(LUMINOSA, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			b.add(C, LUMINOSA);
		}
	}

	public static BlockState stato(int colore, boolean luminosa) {
		return MODELLO.defaultBlockState().setValue(Modello.C, colore).setValue(Modello.LUMINOSA, luminosa);
	}

	public static void registra() {
		var id = Fango.id("modello_cornice_colorata");
		MODELLO = Registry.register(BuiltInRegistries.BLOCK, id, new Modello(BlockBehaviour.Properties.of().noOcclusion().setId(ResourceKey.create(Registries.BLOCK, id))));
		for (DyeColor d : DyeColor.values())
			for (int g = 0; g < 2; g++) {
				var iid = Fango.id(d.getSerializedName() + (g == 1 ? "_glow_item_frame" : "_item_frame"));
				ITEM[d.getId() + 1][g] = Registry.register(BuiltInRegistries.ITEM, iid,
					new Oggetto(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, iid)), d.getId() + 1, g == 1));
			}
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof ItemFrame f) || e instanceof CorniceSpettrale) return InteractionResult.PASS;
			var st = pl.getItemInHand(h);
			String cp = Fango.colorePennello(st.getItem());
			boolean pennello = cp != null;
			int c = pennello ? DyeColor.byName(cp, DyeColor.WHITE).getId() + 1 : pl.isShiftKeyDown() ? colore(st.getItem()) : 0;
			if (c == 0) return InteractionResult.PASS;
			if (Integer.valueOf(c).equals(f.getAttached(COLORE))) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				f.setAttached(COLORE, c);
				l.playSound(null, f.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
				if (!pl.isCreative()) {
					if (pennello) st.hurtAndBreak(1, pl, h);
					else st.shrink(1);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}
}
