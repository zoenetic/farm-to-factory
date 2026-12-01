package dev.zoenetic.farmtofactory.neoforge.gametest;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.hidepuller.HidePullerBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HidePullerTests {

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void aHidePullerSkinsACarcass(GameTestHelper helper) {
        Helpers.placeChainRig(helper);
        helper.setBlock(Helpers.FIRST.below(2), FarmToFactoryBlocks.HIDE_PULLER.get());

        DragChainBlockEntity chain = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(chain != null, "the chain has no block entity");
        helper.assertTrue(chain.addHook(), "the chain refused a hook");
        helper.assertTrue(
                chain.load(new ItemStack(FarmToFactoryItems.DEAD_COW.get())),
                "the hook refused a carcass");

        helper.succeedWhen(() -> {
            HidePullerBlockEntity puller = (HidePullerBlockEntity) helper.getBlockEntity(Helpers.FIRST.below(2));
            helper.assertTrue(puller != null, "the hide puller has no block entity");

            boolean leather = false;
            for (int slot = 0; slot < puller.output().getSlots(); slot++) {
                leather |= puller.output().getStackInSlot(slot).is(Items.LEATHER);
            }
            helper.assertTrue(leather, "no leather in the hide puller");

            DragChainBlockEntity held = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
            helper.assertTrue(held != null, "the chain has no block entity");
            helper.assertTrue(
                    held.load().is(FarmToFactoryItems.SKINNED_COW.get()),
                    "the carcass was not skinned");
        });
    }

    private HidePullerTests() {
    }
}