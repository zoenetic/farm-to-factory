package dev.zoenetic.letsautomate.neoforge.gametest;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.neoforge.RecipeMirrorSpike;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * M1 spike 3. Throwaway alongside {@link RecipeMirrorSpike}.
 */
@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MirrorHookSpike {

    private static final String TEMPLATE = "test_platform";

    @GameTest(template = TEMPLATE)
    public static void injectedRecipeSurvivesTheReload(GameTestHelper helper) {
        RecipeManager recipeManager = helper.getLevel().getServer().getRecipeManager();

        RecipeHolder<?> holder = recipeManager.byKey(RecipeMirrorSpike.RECIPE_ID)
                .orElseThrow(() -> new AssertionError(
                        "injected recipe is not in the manager: " + RecipeMirrorSpike.RECIPE_ID));

        helper.assertTrue(
                holder.value() instanceof MillingRecipe,
                "expected a MillingRecipe, got " + holder.value().getClass().getName());

        CustomModelData marker = ((ProcessingRecipe<?, ?>) holder.value())
                .getRollableResults()
                .getFirst()
                .getStack()
                .get(DataComponents.CUSTOM_MODEL_DATA);
        helper.assertTrue(
                marker != null && marker.value() == RecipeMirrorSpike.MARKER,
                "the programmatically built output lost its components: " + marker);

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void injectedRecipeIsFoundByType(GameTestHelper helper) {
        // By type is how the millstone and Create's JEI plugin both look recipes up, so
        // being in byName is not enough.
        RecipeType<MillingRecipe> type = AllRecipeTypes.MILLING.getType();

        boolean found = helper.getLevel()
                .getServer()
                .getRecipeManager()
                .getAllRecipesFor(type)
                .stream()
                .anyMatch(holder -> holder.id().equals(RecipeMirrorSpike.RECIPE_ID));

        helper.assertTrue(found, "injected recipe is not indexed under create:milling");
        helper.succeed();
    }

    private MirrorHookSpike() {
    }
}
