package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainRun;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DragChainTests {

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void aDrivenChainCarriesCargoToTheEnd(GameTestHelper helper) {
        Helpers.placeChainRig(helper);

        DragChainBlockEntity first = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(first != null, "the first chain block has no block entity");
        helper.assertTrue(first.addHook(), "the chain refused a hook");
        helper.assertTrue(
                first.load(new ItemStack(FarmToFactoryItems.DEAD_COW.get())),
                "the hook refused a carcass");
        helper.succeedWhen(() -> {
            helper.assertTrue(first.travelDirection() == Direction.EAST, "the chain is not travelling east");
            DragChainBlockEntity last = (DragChainBlockEntity) helper.getBlockEntity(Helpers.LAST);
            helper.assertTrue(last != null, "the last chain block has no block entity");
            helper.assertTrue(last.load().is(FarmToFactoryItems.DEAD_COW.get()),
                    "the carcass has not reached the end of the chain"
            );
        });
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 200)
    public static void aConnectorBuildsADrivenRun(GameTestHelper helper) {
        BlockPos from = Helpers.FIRST;
        BlockPos to = Helpers.LAST;

        helper.setBlock(from, AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        helper.setBlock(to, AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        helper.setBlock(from.north(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));

        DragChainRun.Run run = DragChainRun.plan(
                helper.getLevel(), helper.absolutePos(from), helper.absolutePos(to));
        helper.assertTrue(run != null, "the connector refused two aligned shafts");
        DragChainRun.build(helper.getLevel(), run);

        helper.succeedWhen(() -> {
            helper.assertTrue(
                    helper.getBlockEntity(to) instanceof DragChainBlockEntity chain && chain.getSpeed() != 0.0F,
                    "the built run is not turning at the far end");
        });
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void aHookIsNeededBeforeLoading(GameTestHelper helper) {
        Helpers.placeChainRig(helper);

        DragChainBlockEntity chain = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(chain != null, "the chain has no block entity");

        ItemStack carcass = new ItemStack(FarmToFactoryItems.DEAD_COW.get());
        helper.assertTrue(!chain.load(carcass), "a hookless chain accepted a carcass");
        helper.assertTrue(chain.addHook(), "the chain refused a hook");
        helper.assertTrue(!chain.addHook(), "the chain took a second hook");
        helper.assertTrue(chain.load(carcass), "the hook refused a carcass");

        helper.succeed();
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void breakingAChainReturnsItsHookAndLoad(GameTestHelper helper) {
        Helpers.placeChainRig(helper);

        DragChainBlockEntity chain = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(chain != null, "the chain has no block entity");
        chain.addHook();
        chain.load(new ItemStack(FarmToFactoryItems.DEAD_COW.get()));

        helper.destroyBlock(Helpers.FIRST);

        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(FarmToFactoryItems.HOOK.get(), Helpers.FIRST, 2.0);
        });
    }

    private DragChainTests() {
    }
}
