package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlock;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainRun;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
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

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void breakingAMiddleBlockRestoresBothShafts(GameTestHelper helper) {
        Helpers.placeChainRig(helper);

        helper.destroyBlock(Helpers.FIRST.east());

        helper.succeedWhen(() -> {
            helper.assertBlockPresent(AllBlocks.SHAFT.get(), Helpers.FIRST);
            helper.assertBlockPresent(AllBlocks.SHAFT.get(), Helpers.LAST);
            helper.assertItemEntityPresent(Items.CHAIN, Helpers.FIRST.east(), 2.0);
        });
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void diagonalShaftsBuildASlopedRun(GameTestHelper helper) {
        BlockPos low = new BlockPos(1, 2, 2);
        BlockPos high = new BlockPos(3, 4, 2);
        placeShaft(helper, low);
        placeShaft(helper, high);

        DragChainRun.Run run = DragChainRun.plan(helper.getLevel(), helper.absolutePos(low), helper.absolutePos(high));
        helper.assertTrue(run != null, "two shafts on a 45 degree line did not make a run");
        DragChainRun.build(helper.getLevel(), run);

        helper.assertTrue(part(helper, low) == DragChainBlock.Part.START, "the low shaft is not the start");
        helper.assertTrue(part(helper, high) == DragChainBlock.Part.END, "the high shaft is not the end");
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 3, 2)).getValue(DragChainBlock.SLOPED),
                "the middle of the run is not sloped");
        helper.succeed();
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void extendingFromAnEndToAShaftLaysAJoint(GameTestHelper helper) {
        Helpers.placeChainRig(helper);
        BlockPos shaft = Helpers.LAST.east().above();
        placeShaft(helper, shaft);

        int laid = DragChainRun.extendTo(helper.getLevel(), helper.absolutePos(Helpers.LAST),
                helper.absolutePos(shaft), Integer.MAX_VALUE);

        helper.assertTrue(laid == 1, "the bend laid " + laid + " blocks, not 1");
        helper.assertTrue(part(helper, Helpers.LAST) == DragChainBlock.Part.JOINT, "the old end is not a joint");
        helper.assertTrue(part(helper, shaft) == DragChainBlock.Part.END, "the shaft did not become the end");
        helper.succeed();
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 100)
    public static void extendingASlopeByOneFollowsTheSlope(GameTestHelper helper) {
        BlockPos low = new BlockPos(0, 2, 2);
        BlockPos high = new BlockPos(1, 3, 2);
        placeShaft(helper, low);
        placeShaft(helper, high);
        DragChainRun.build(helper.getLevel(),
                DragChainRun.plan(helper.getLevel(), helper.absolutePos(low), helper.absolutePos(high)));

        boolean extended = DragChainRun.extend(helper.getLevel(), helper.absolutePos(high), Direction.EAST);

        BlockPos next = new BlockPos(2, 4, 2);
        helper.assertTrue(extended, "the sloped end refused to extend");
        helper.assertTrue(part(helper, next) == DragChainBlock.Part.END, "the new end is not up the slope");
        helper.assertTrue(helper.getBlockState(high).getValue(DragChainBlock.SLOPED), "the old end is not a sloped middle");
        helper.succeed();
    }

    private static void placeShaft(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, AllBlocks.SHAFT.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
    }

    private static DragChainBlock.Part part(GameTestHelper helper, BlockPos pos) {
        BlockState state = helper.getBlockState(pos);
        return state.getBlock() instanceof DragChainBlock ? state.getValue(DragChainBlock.PART) : null;
    }

    private DragChainTests() {
    }
}
