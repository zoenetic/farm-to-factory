package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.knockingbox.KnockingBoxBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KnockingBoxTests {

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 200)
    public static void aMotorPowersTheKnockingBox(GameTestHelper helper) {
        helper.setBlock(Helpers.BOX,
                FarmToFactoryBlocks.KNOCKING_BOX.get().defaultBlockState().setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.NORTH));

        helper.setBlock(Helpers.BOX.east(),
                AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(DirectionalKineticBlock.FACING, Direction.WEST));

        helper.succeedWhen(() -> {
            KnockingBoxBlockEntity knockingBox = (KnockingBoxBlockEntity) helper.getBlockEntity(Helpers.BOX);
            helper.assertTrue(knockingBox != null, "the knocking box has no block entity");
            helper.assertTrue(knockingBox.getSpeed() != 0.0F, "the knocking box is not turning");
        });
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void anUnchainedBoxYieldsOrdinaryLoot(GameTestHelper helper) {
        Helpers.placeBoxRig(helper);
        helper.spawn(EntityType.COW, Helpers.BOX.north()).setNoAi(true);

        helper.succeedWhen(() -> {
            KnockingBoxBlockEntity box = (KnockingBoxBlockEntity) helper.getBlockEntity(Helpers.BOX);
            helper.assertTrue(box != null, "the knocking box has no block entity");

            boolean beef = false;
            for (int slot = 0; slot < box.output().getSlots(); slot++) {
                beef |= box.output().getStackInSlot(slot).is(Items.BEEF);
            }

            helper.assertTrue(beef, "no beef in the knocking box");
        });
    }

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void aChainedBoxYieldsACarcass(GameTestHelper helper) {
        Helpers.placeBoxRig(helper);
        helper.setBlock(Helpers.BOX.above(2),
                FarmToFactoryBlocks.DRAG_CHAIN.get().defaultBlockState().setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.EAST));
        DragChainBlockEntity hooked = (DragChainBlockEntity) helper.getBlockEntity(Helpers.BOX.above(2));
        helper.assertTrue(hooked != null, "the chain has no block entity");
        helper.assertTrue(hooked.addHook(), "the chain refused a hook");
        helper.spawn(EntityType.COW, Helpers.BOX.north()).setNoAi(true);

        helper.succeedWhen(() -> {
            DragChainBlockEntity chain = (DragChainBlockEntity) helper.getBlockEntity(Helpers.BOX.above(2));
            helper.assertTrue(chain != null, "the chain has no block entity");
            helper.assertTrue(chain.load().is(FarmToFactoryItems.DEAD_COW.get()),
                    "no carcass on the chain");
        });
    }
}
