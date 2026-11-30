package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class DragChainRun {

    public static final int MAX_LENGTH = 20;

    public record Run(Direction direction, List<BlockPos> positions) {
    }

    private DragChainRun() {
    }

    public static boolean isShaft(BlockState state) {
        return AllBlocks.SHAFT.has(state);
    }

    public static Run plan(Level level, BlockPos from, BlockPos to) {
        BlockState fromState = level.getBlockState(from);
        BlockState toState = level.getBlockState(to);
        if (!isShaft(fromState) || !isShaft(toState)) {
            return null;
        }

        Direction.Axis shaftAxis = ((IRotate) fromState.getBlock()).getRotationAxis(fromState);
        if (shaftAxis != ((IRotate) toState.getBlock()).getRotationAxis(toState)) {
            return null;
        }

        if (shaftAxis.isVertical() || from.getY() != to.getY()) {
            return null;
        }

        BlockPos diff = to.subtract(from);
        if (diff.getX() != 0 && diff.getZ() != 0) {
            return null;
        }

        Direction direction = Direction.fromDelta(
                Integer.signum(diff.getX()), 0, Integer.signum(diff.getZ())
        );
        if (direction == null || direction.getAxis() == shaftAxis) {
            return null;
        }

        int length = Math.abs(diff.getX()) + Math.abs(diff.getZ()) + 1;
        if (length < 2 || length > MAX_LENGTH) {
            return null;
        }

        List<BlockPos> positions = new ArrayList<>();
        BlockPos cursor = from;
        for (int step = 0; step < length; step++) {
            boolean endpoint = step == 0 || step == length - 1;
            if (!endpoint && !level.getBlockState(cursor).canBeReplaced()) {
                return null;
            }

            positions.add(cursor);
            cursor = cursor.relative(direction);
        }

        return new Run(direction, positions);
    }

    public static void build(Level level, Run run) {
        BlockState chain =
                FarmToFactoryBlocks.DRAG_CHAIN.get().defaultBlockState().setValue(HorizontalKineticBlock.HORIZONTAL_FACING, run.direction);

        List<BlockPos> positions = run.positions;

        for (int i = 0; i < positions.size(); i++) {
            DragChainBlock.Part part = DragChainBlock.Part.MIDDLE;

            if (i == 0) {
                part = DragChainBlock.Part.START;
            } else if (i == positions.size() - 1) {
                part = DragChainBlock.Part.END;
            }

            level.setBlock(positions.get(i), chain.setValue(DragChainBlock.PART, part), Block.UPDATE_ALL);
        }
    }
}
