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
public final class ColoredFrames {
	/** 0 = colore vanilla, 1..16 = colore del colorante (id + 1). */
	public static final AttachmentType<Integer> COLORE = AttachmentRegistry.<Integer>builder()
		.persistent(com.mojang.serialization.Codec.INT)
		.syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all())
		.buildAndRegister(Mud.id("colore_cornice"));
	public static Block MODELLO;
	/** [colore 1..16][0 normale, 1 luminosa] */
	public static final Item[][] ITEM = new Item[ColoriDati.MAX + 1][2];

	/** Colore (1..16) di un colorante, 0 se non lo è. */
	static int colore(Item it) {
		String p = Names.percorso(BuiltInRegistries.ITEM.getKey(it));
		if (!p.endsWith("_dye")) return 0;
		for (int i = 0; i < Colori.ORDINE.length; i++) if (p.equals(Colori.ORDINE[i] + "_dye")) return i + 1;
		return 0;
	}

	public static ItemStack registerItem(int colore, boolean luminosa) {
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

	private ColoredFrames() {}

	/** Blocco finto che tiene i 32 modelli delle cornici colorate. */
	public static class Modello extends Block {
		public static final IntegerProperty C = IntegerProperty.create("colore", 1, ColoriDati.VANILLA + ColoriDati.NOMI.length);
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

	public static void register() {
		var id = Mud.id("modello_cornice_colorata");
		MODELLO = Registry.register(BuiltInRegistries.BLOCK, id, new Modello(BlockBehaviour.Properties.of().noOcclusion().setId(ResourceKey.create(Registries.BLOCK, id))));
		for (int ci = 0; ci < Colori.ORDINE.length; ci++)
			for (int g = 0; g < 2; g++) {
				var iid = Mud.id(Colori.ORDINE[ci] + (g == 1 ? "_glow_item_frame" : "_item_frame"));
				ITEM[ci + 1][g] = Registry.register(BuiltInRegistries.ITEM, iid,
					new Oggetto(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, iid)), ci + 1, g == 1));
			}
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof ItemFrame f) || e instanceof SpectralFrame) return InteractionResult.PASS;
			var st = pl.getItemInHand(h);
			String cp = Mud.colorePennello(st.getItem());
			boolean pennello = cp != null;
			int c = pennello ? Colori.indice(cp) + 1 : pl.isShiftKeyDown() ? colore(st.getItem()) : 0;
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
