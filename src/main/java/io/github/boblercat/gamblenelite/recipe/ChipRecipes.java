package io.github.boblercat.gamblenelite.recipe;

import io.github.boblercat.gamblenelite.init.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Every Chips Maker recipe. To add or change one, edit its line in the list below:
 * <pre>
 * add(result, ingredient, ...);   1 to 4 ingredients
 * </pre>
 * Each ingredient goes in its own input slot, in any order, and the other slots must be empty. To need several of
 * something, list it several times. The result is an Item, or an ItemStack to make more than one. An ingredient is an
 * ore dictionary name (accepts that material from any mod), an Item, a Block or an ItemStack. Each craft uses one item
 * from every filled slot.
 */
public final class ChipRecipes {

    public static final int MAX_INGREDIENTS = 4;

    private static final List<Recipe> RECIPES = new ArrayList<>();

    static {
        // From materials
        add(ModItems.WHITE_CHIP, "ingotIron");
        add(ModItems.RED_CHIP, "ingotGold");
        add(ModItems.BLUE_CHIP, "ingotSilver");
        add(ModItems.GREEN_CHIP, "ingotGilver");
        add(ModItems.BLACK_CHIP, "gemDiamond", "ingotGilver");

        // Compression: four of a chip make one of the next tier
        add(ModItems.RED_CHIP, ModItems.WHITE_CHIP, ModItems.WHITE_CHIP, ModItems.WHITE_CHIP, ModItems.WHITE_CHIP);
        add(ModItems.BLUE_CHIP, ModItems.RED_CHIP, ModItems.RED_CHIP, ModItems.RED_CHIP, ModItems.RED_CHIP);
        add(ModItems.GREEN_CHIP, ModItems.BLUE_CHIP, ModItems.BLUE_CHIP, ModItems.BLUE_CHIP, ModItems.BLUE_CHIP);
        add(ModItems.BLACK_CHIP, ModItems.GREEN_CHIP, ModItems.GREEN_CHIP, ModItems.GREEN_CHIP, ModItems.GREEN_CHIP);
    }

    private ChipRecipes() {
    }

    private static void add(Item result, Object... ingredients) {
        add(new ItemStack(result), ingredients);
    }

    private static void add(ItemStack result, Object... ingredients) {
        if (ingredients.length < 1 || ingredients.length > MAX_INGREDIENTS) {
            throw new IllegalArgumentException("A chip recipe needs 1 to " + MAX_INGREDIENTS + " ingredients: " + result);
        }
        List<Ingredient> list = new ArrayList<>();
        for (Object object : ingredients) {
            Ingredient ingredient = CraftingHelper.getIngredient(object);
            if (ingredient == null) {
                throw new IllegalArgumentException("Unsupported ingredient in the chip recipe for " + result + ": " + object);
            }
            list.add(ingredient);
        }
        RECIPES.add(new Recipe(result, list));
    }

    /**
     * What these inputs make.
     *
     * @param inputs the filled slots only, without empty stacks
     * @return a new stack, or an empty one if they make nothing
     */
    public static ItemStack getResult(List<ItemStack> inputs) {
        for (Recipe recipe : RECIPES) {
            if (inputs.size() == recipe.ingredients.size() && fits(inputs, recipe.ingredients)) {
                return recipe.result.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    /** True if these inputs are all of a recipe, or could become one by filling more slots. No empty stacks. */
    public static boolean isStartOfRecipe(List<ItemStack> inputs) {
        for (Recipe recipe : RECIPES) {
            if (fits(inputs, recipe.ingredients)) {
                return true;
            }
        }
        return false;
    }

    /** True if every input can be paired with an ingredient of its own. */
    private static boolean fits(List<ItemStack> inputs, List<Ingredient> ingredients) {
        if (inputs.isEmpty()) {
            return true;
        }
        for (int i = 0; i < ingredients.size(); i++) {
            if (ingredients.get(i).apply(inputs.get(0))) {
                List<Ingredient> rest = new ArrayList<>(ingredients);
                rest.remove(i);
                if (fits(inputs.subList(1, inputs.size()), rest)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final class Recipe {

        private final ItemStack result;
        private final List<Ingredient> ingredients;

        private Recipe(ItemStack result, List<Ingredient> ingredients) {
            this.result = result;
            this.ingredients = ingredients;
        }

    }

}
