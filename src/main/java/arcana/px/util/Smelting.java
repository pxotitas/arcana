package arcana.px.util;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

public final class Smelting {
    private static Map<Material, ItemStack> results;

    private Smelting() {
    }

    public static ItemStack smelt(ItemStack input) {
        ItemStack result = results().get(input.getType());
        if (result == null) {
            return input;
        }
        ItemStack output = result.clone();
        output.setAmount(Math.min(output.getMaxStackSize(), result.getAmount() * input.getAmount()));
        return output;
    }

    public static boolean canSmelt(Material material) {
        return results().containsKey(material);
    }

    private static Map<Material, ItemStack> results() {
        if (results == null) {
            results = new EnumMap<>(Material.class);
            Iterator<Recipe> recipes = Bukkit.recipeIterator();
            while (recipes.hasNext()) {
                if (recipes.next() instanceof FurnaceRecipe furnace
                        && furnace.getInputChoice() instanceof RecipeChoice.MaterialChoice choice) {
                    for (Material material : choice.getChoices()) {
                        results.putIfAbsent(material, furnace.getResult());
                    }
                }
            }
        }
        return results;
    }
}
