package dev.zoenetic.letsautomate.neoforge.gametest;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.integration.ModIds;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The harness check: if these two pass, the mod constructed, the platform works, and the
 * dev-runtime Create and Let's Do jars really are on the classpath. Everything in M2
 * onwards assumes all three.
 *
 * <p>GameTests live in the loader module rather than in common, because Create is
 * NeoForge-only on 1.21.1 and so every test that puts an item into a Create machine has to
 * be here anyway. common/src/gametest is kept for tests that touch nothing but vanilla.
 *
 * <p>{@code @PrefixGameTestTemplate(false)} stops NeoForge prefixing the template name with
 * this class's simple name, so the template is {@code lets_automate:test_platform} rather
 * than {@code lets_automate:loadingtests.test_platform}.
 */
@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LoadingTests {

    private static final String TEMPLATE = "test_platform";

    @GameTest(template = TEMPLATE)
    public static void createIsLoaded(GameTestHelper helper) {
        helper.assertTrue(
                LetsAutomate.platform().isModLoaded(ModIds.CREATE),
                "Create is not loaded, so nothing this mod does can work");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void farmAndCharmIsLoadedInDev(GameTestHelper helper) {
        helper.assertTrue(
                LetsAutomate.platform().isModLoaded(ModIds.FARM_AND_CHARM),
                "Farm & Charm is not loaded: check the additionalRuntimeClasspath entry in neoforge/build.gradle.kts");
        helper.succeed();
    }

    // TODO(zoe): M2's real tests go here, one per mapped recipe type: place the Create
    // machine, give it the Let's Do input, run it, assert the output. The assertion that
    // matters most is the one your notes flagged — that data components survive, so a
    // mirrored Vinery recipe comes out with the right wine_year.

    private LoadingTests() {
    }
}
