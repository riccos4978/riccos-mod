package it.riccos.mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Tasto "A-Z" nei bauli, barili e shulker: unisce le pile e mette tutto in ordine alfabetico. */
public final class ChestSorting {
	private ChestSorting() {}

	public record Richiesta() implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<Richiesta> TIPO = new CustomPacketPayload.Type<>(Mud.id("ordina"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Richiesta> CODEC = StreamCodec.unit(new Richiesta());

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TIPO;
		}
	}

	public static boolean ordinabile(AbstractContainerMenu m) {
		return m instanceof ChestMenu || m instanceof ShulkerBoxMenu;
	}

	public static void registra() {
		PayloadTypeRegistry.serverboundPlay().register(Richiesta.TIPO, Richiesta.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Richiesta.TIPO, (r, ctx) -> ctx.server().execute(() -> ordina(ctx.player())));
	}

	static void ordina(ServerPlayer pl) {
		AbstractContainerMenu m = pl.containerMenu;
		if (!ordinabile(m) || !m.getCarried().isEmpty()) return;
		List<Slot> caselle = new ArrayList<>();
		for (Slot s : m.slots) if (s.container != pl.getInventory()) caselle.add(s);
		if (caselle.isEmpty() || !caselle.get(0).container.stillValid(pl)) return;

		// unisce le pile uguali
		List<ItemStack> pile = new ArrayList<>();
		for (Slot s : caselle) {
			ItemStack st = s.getItem().copy();
			if (st.isEmpty()) continue;
			for (ItemStack p : pile) {
				if (st.isEmpty()) break;
				if (ItemStack.isSameItemSameComponents(p, st) && p.getCount() < p.getMaxStackSize()) {
					int n = Math.min(st.getCount(), p.getMaxStackSize() - p.getCount());
					p.grow(n);
					st.shrink(n);
				}
			}
			if (!st.isEmpty()) pile.add(st);
		}
		pile.sort(Comparator.<ItemStack, String>comparing(st -> st.getHoverName().getString().toLowerCase(java.util.Locale.ROOT))
			.thenComparing(st -> BuiltInRegistries.ITEM.getKey(st.getItem()).toString())
			.thenComparing(st -> -st.getCount()));
		for (int i = 0; i < caselle.size(); i++) caselle.get(i).set(i < pile.size() ? pile.get(i) : ItemStack.EMPTY);
		m.broadcastChanges();
	}
}
