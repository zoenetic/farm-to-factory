package dev.zoenetic.letsautomate.neoforge;

import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import dev.zoenetic.letsautomate.LetsAutomate;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * M1 spike 3: where does the runtime mirror hook in, and does an injected Create recipe
 * stick?
 *
 * <p>Throwaway. Delete once M1 is reported; M2 replaces it with the real mirror.
 */
public final class RecipeMirrorSpike {

    public static final ResourceLocation RECIPE_ID =
            ResourceLocation.fromNamespaceAndPath(LetsAutomate.MOD_ID, "spike_injected_milling");

    public static final int MARKER = 7777;

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(RecipeMirrorSpike::onAddReloadListener);
    }

    private static void onAddReloadListener(AddReloadListenerEvent event) {
        RecipeManager recipeManager = event.getServerResources().getRecipeManager();

        // Listeners added here run after the vanilla ones, so RecipeManager has already
        // collapsed every datapack into its final recipe set by the time this fires. That
        // is also why datapack load order does not matter to the mirror.
        event.addListener((ResourceManagerReloadListener) resourceManager -> inject(recipeManager));
    }

    private static void inject(RecipeManager recipeManager) {
        List<RecipeHolder<?>> recipes = new ArrayList<>(recipeManager.getRecipes());

        // replaceRecipes builds an ImmutableMap by id, so a duplicate id throws. Dropping
        // our own ids first keeps a second injection without a reload harmless.
        recipes.removeIf(holder -> holder.id().equals(RECIPE_ID));
        recipes.add(new RecipeHolder<>(RECIPE_ID, build()));

        recipeManager.replaceRecipes(recipes);
        LetsAutomate.LOGGER.info("spike: injected {} into {} recipes", RECIPE_ID, recipes.size());
    }

    private static MillingRecipe build() {
        ItemStack output = new ItemStack(Items.PAPER);
        output.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(MARKER));

        return new StandardProcessingRecipe.Builder<MillingRecipe>(MillingRecipe::new, RECIPE_ID)
                .withItemIngredients(Ingredient.of(Items.ANDESITE))
                .output(output)
                .duration(50)
                .build();
    }

    private RecipeMirrorSpike() {
    }
}
