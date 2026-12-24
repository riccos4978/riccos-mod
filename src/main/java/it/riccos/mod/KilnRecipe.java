package it.riccos.mod;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Ricetta del forno da vasaio: come quelle di fornace/altoforno, ma con un tipo suo
 * (riccos:cottura), così il forno accetta solo blocchi e materiali da costruzione.
 */
public class KilnRecipe extends AbstractCookingRecipe {
	public static final MapCodec<KilnRecipe> MAP_CODEC = cookingMapCodec(KilnRecipe::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, KilnRecipe> STREAM_CODEC = cookingStreamCodec(KilnRecipe::new);
	public static final RecipeSerializer<KilnRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public KilnRecipe(Recipe.CommonInfo info, CookingBookInfo book, Ingredient input, ItemStackTemplate result, float xp, int time) {
		super(info, book, input, result, xp, time);
	}

	@Override
	protected Item furnaceIcon() {
		return RiccosMod.FORNO_ITEM;
	}

	@Override
	public RecipeSerializer<KilnRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<KilnRecipe> getType() {
		return RiccosMod.COTTURA;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return category() == net.minecraft.world.item.crafting.CookingBookCategory.BLOCKS ? RiccosMod.COTTURA_BLOCCHI : RiccosMod.COTTURA_VARIE;
	}
}
