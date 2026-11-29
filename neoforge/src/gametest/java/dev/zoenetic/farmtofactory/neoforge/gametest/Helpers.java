package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;

public final class Helpers {

    public static final String TEMPLATE = "test_platform";

    public static final BlockPos BOX = new BlockPos(2, 2, 2);

    public static final BlockPos FIRST = new BlockPos(1, 2, 2);

    public static final BlockPos LAST = new BlockPos(3, 2, 2);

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
        for (int x = FIRST.getX(); x <= LAST.getX(); x++) {
            helper.setBlock(new BlockPos(x, FIRST.getY(), FIRST.getZ()), FarmToFactoryBlocks.DRAG_CHAIN.get()
                    .defaultBlockState()
                    .setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.EAST));
        }

        helper.setBlock(FIRST.north(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));
    }
}