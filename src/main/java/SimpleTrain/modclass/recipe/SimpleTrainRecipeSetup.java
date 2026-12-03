package SimpleTrain.modclass.recipe;

import necesse.engine.registries.RecipeTechRegistry;
import necesse.inventory.recipe.Recipe;
import necesse.inventory.recipe.Recipes;

public class SimpleTrainRecipeSetup {

    public static void registerAll() {
        Recipes.registerModRecipe(new Recipe("locomotive", 1, RecipeTechRegistry.IRON_ANVIL, Recipes.ingredientsFromScript("{{anylog, 50}, {ironbar, 50}, {copperbar, 50}}")));
        Recipes.registerModRecipe(new Recipe("cargowagon", 1, RecipeTechRegistry.IRON_ANVIL, Recipes.ingredientsFromScript("{{anylog, 50}, {ironbar, 50}, {copperbar, 50}}")));
        Recipes.registerModRecipe(new Recipe("passengerwagon", 1, RecipeTechRegistry.IRON_ANVIL, Recipes.ingredientsFromScript("{{anylog, 50}, {ironbar, 50}, {copperbar, 50}}")));
    }
}