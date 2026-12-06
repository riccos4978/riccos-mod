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
public class FornoRecipe extends AbstractCookingRecipe {
	public static final MapCodec<FornoRecipe> MAP_CODEC = cookingMapCodec(FornoRecipe::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, FornoRecipe> STREAM_CODEC = cookingStreamCodec(FornoRecipe::new);
	public static final RecipeSerializer<FornoRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public FornoRecipe(Recipe.CommonInfo info, CookingBookInfo book, Ingredient input, ItemStackTemplate result, float xp, int time) {
		super(info, book, input, result, xp, time);
	}

	@Override
	protected Item furnaceIcon() {
		return RiccosMod.FORNO_ITEM;
	}

	@Override
	public RecipeSerializer<FornoRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<FornoRecipe> getType() {
		return RiccosMod.COTTURA;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return category() == net.minecraft.world.item.crafting.CookingBookCategory.BLOCKS ? RiccosMod.COTTURA_BLOCCHI : RiccosMod.COTTURA_VARIE;
	}
}
