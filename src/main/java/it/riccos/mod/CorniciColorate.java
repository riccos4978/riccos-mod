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
import net.minecraft.world.item.DyeItem;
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
		UseEntityCallback.EVENT.register((pl, l, h, e, hit) -> {
			if (!(e instanceof ItemFrame f) || e instanceof CorniceSpettrale || !pl.isShiftKeyDown()) return InteractionResult.PASS;
			var st = pl.getItemInHand(h);
			if (!(st.getItem() instanceof DyeItem dye)) return InteractionResult.PASS;
			int c = dye.getDyeColor().getId() + 1;
			if (Integer.valueOf(c).equals(f.getAttached(COLORE))) return InteractionResult.PASS;
			if (!l.isClientSide()) {
				f.setAttached(COLORE, c);
				l.playSound(null, f.blockPosition(), SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
				if (!pl.isCreative()) st.shrink(1);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
