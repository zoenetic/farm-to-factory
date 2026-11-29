package dev.zoenetic.farmtofactory.neoforge.gametest;

import dev.zoenetic.farmtofactory.FarmToFactory;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RecipeTests {

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 20)
    public static void theSawRecipesLoad(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getServer().getRecipeManager();

        for (String id : new String[] { "breaking_cow", "boning_cow" }) {
            helper.assertTrue(
                    recipes.byKey(ResourceLocation.fromNamespaceAndPath(FarmToFactory.MOD_ID, id)).isPresent(),
                    "recipe " + id + " did not load");
        }

        helper.succeed();
    }

    private RecipeTests() {
    }
}
