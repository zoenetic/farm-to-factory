package dev.zoenetic.farmtofactory.neoforge.gametest;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public class EvisceratorTests {
    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void anEvisceratorGutsASkinnedCarcass(GameTestHelper helper) {
        Helpers.placeChainRig(helper);
        helper.setBlock(Helpers.FIRST.below(2), FarmToFactoryBlocks.EVISCERATOR.get());

        DragChainBlockEntity chain = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(chain != null, "the chain has no block entity");
        helper.assertTrue(chain.addHook(), "the chain refused a hook");
        helper.assertTrue(
                chain.load(new ItemStack(FarmToFactoryItems.SKINNED_COW.get())),
                "the hook refused a skinned carcass");

        helper.succeedWhen(() -> {
            StageBlockEntity stage = (StageBlockEntity) helper.getBlockEntity(Helpers.FIRST.below(2));
            helper.assertTrue(stage != null, "the eviscerator has no block entity");

            boolean offal = false;
            for (int slot = 0; slot < stage.output().getSlots(); slot++) {
                offal |= stage.output().getStackInSlot(slot).is(FarmToFactoryItems.OFFAL.get());
            }
            helper.assertTrue(offal, "no offal in the eviscerator");

            DragChainBlockEntity held = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
            helper.assertTrue(held != null, "the chain has no block entity");
            helper.assertTrue(
                    held.load().is(FarmToFactoryItems.DRESSED_COW.get()),
                    "the carcass was not dressed");
        });
    }
}
