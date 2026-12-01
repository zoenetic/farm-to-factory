package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainRun;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;

public final class Helpers {

    public static final String TEMPLATE = "test_platform";

    public static final BlockPos BOX = new BlockPos(2, 2, 2);

    public static final BlockPos FIRST = new BlockPos(1, 3, 2);

    public static final BlockPos LAST = new BlockPos(3, 3, 2);

    private Helpers() {
    }

    public static void placeBoxRig(GameTestHelper helper) {
        helper.setBlock(BOX, FarmToFactoryBlocks.KNOCKING_BOX.get()
                .defaultBlockState()
                .setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.NORTH));

        helper.setBlock(BOX.east(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(DirectionalKineticBlock.FACING, Direction.WEST));
    }

    public static void placeChainRig(GameTestHelper helper) {
        helper.setBlock(FIRST, AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        helper.setBlock(LAST, AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        helper.setBlock(FIRST.north(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));

        DragChainRun.Run run = DragChainRun.plan(helper.getLevel(), helper.absolutePos(FIRST), helper.absolutePos(LAST));
        helper.assertTrue(run != null, "the rig's shafts do not make a run");
        DragChainRun.build(helper.getLevel(), run);
    }
}