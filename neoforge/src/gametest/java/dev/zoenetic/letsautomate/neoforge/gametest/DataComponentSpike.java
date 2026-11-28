package dev.zoenetic.letsautomate.neoforge.gametest;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import dev.zoenetic.letsautomate.LetsAutomate;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * M1 spike 1: can a Create recipe output carry item data components?
 *
 * <p>Throwaway. Delete this class and spike_milling_components.json once M1 is reported —
 * M2's real tests cover the same ground through actual machines.
 */
@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DataComponentSpike {

    private static final String TEMPLATE = "test_platform";

    private static final ResourceLocation RECIPE =
            ResourceLocation.fromNamespaceAndPath(LetsAutomate.MOD_ID, "spike_milling_components");

    @GameTest(template = TEMPLATE)
    public static void millingResultKeepsDataComponents(GameTestHelper helper) {
        RecipeHolder<?> holder = helper.getLevel()
                .getServer()
                .getRecipeManager()
                .byKey(RECIPE)
                .orElseThrow(() -> new AssertionError("recipe did not load: " + RECIPE));

        helper.assertTrue(
                holder.value() instanceof ProcessingRecipe<?, ?>,
                "expected a Create ProcessingRecipe, got " + holder.value().getClass().getName());

        ProcessingRecipe<?, ?> recipe = (ProcessingRecipe<?, ?>) holder.value();
        ItemStack output = recipe.getRollableResults().getFirst().getStack();

        helper.assertTrue(output.is(Items.PAPER), "output was " + output);

        CustomModelData data = output.get(DataComponents.CUSTOM_MODEL_DATA);
        helper.assertTrue(
                data != null && data.value() == 4242,
                "custom_model_data survived as " + data + ", so the components field was dropped");

        helper.succeed();
    }

    private DataComponentSpike() {
    }
}
