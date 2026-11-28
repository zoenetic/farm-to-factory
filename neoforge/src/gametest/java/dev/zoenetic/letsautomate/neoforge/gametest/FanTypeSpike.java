package dev.zoenetic.letsautomate.neoforge.gametest;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingTypeRegistry;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.neoforge.FanProcessingSpike;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * M1 spike 4. Throwaway alongside {@link FanProcessingSpike}.
 */
@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FanTypeSpike {

    private static final String TEMPLATE = "test_platform";

    @GameTest(template = TEMPLATE)
    public static void customFanTypeSurvivesTheRegistryBake(GameTestHelper helper) {
        // The registry rebuilds its priority-sorted list in an onBake callback, so a type
        // registered too late would be in the registry but never consulted.
        helper.assertTrue(
                FanProcessingTypeRegistry.SORTED_TYPES_VIEW.contains(FanProcessingSpike.DRYING.get()),
                "the drying type is not in Create's sorted fan type list");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void customFanTypeIsFoundAtItsCatalyst(GameTestHelper helper) {
        BlockPos catalyst = new BlockPos(1, 1, 1);
        helper.setBlock(catalyst, Blocks.HAY_BLOCK);

        FanProcessingType found = FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(catalyst));

        helper.assertTrue(
                found == FanProcessingSpike.DRYING.get(),
                "FanProcessingType.getAt returned " + found + " over a hay block");
        helper.succeed();
    }

    private FanTypeSpike() {
    }
}
