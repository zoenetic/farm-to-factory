package dev.zoenetic.farmtofactory.neoforge.gametest;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.integration.ModIds;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LoadingTests {

    private static final String TEMPLATE = "test_platform";

    @GameTest(template = TEMPLATE)
    public static void createIsLoaded(GameTestHelper helper) {
        helper.assertTrue(
                FarmToFactory.platform().isModLoaded(ModIds.CREATE),
                "Create is not loaded, so nothing this mod does can work");
        helper.succeed();
    }

    private LoadingTests() {
    }
}
