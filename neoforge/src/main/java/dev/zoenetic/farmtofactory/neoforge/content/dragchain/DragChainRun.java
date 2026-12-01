package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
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

        if (shaftAxis.isVertical()) {
            return null;
        }

        BlockPos diff = to.subtract(from);
        int along = Math.abs(diff.getX()) + Math.abs(diff.getZ());

        if ((diff.getX() != 0 && diff.getZ() != 0) || (diff.getY() != 0 && Math.abs(diff.getY()) != along)) {
            return null;
        }

        Direction direction = Direction.fromDelta(
                Integer.signum(diff.getX()), 0, Integer.signum(diff.getZ())
        );
        if (direction == null || direction.getAxis() == shaftAxis) {
            return null;
        }

        int length = along + 1;
        if (length > MAX_LENGTH) {
            return null;
        }

        BlockPos step = BlockPos.ZERO.relative(direction).offset(0, Integer.signum(diff.getY()), 0);
        List<BlockPos> positions = new ArrayList<>();
        BlockPos cursor = from;

        for (int i = 0; i < length; i++) {
            boolean endpoint = i == 0 || i == length - 1;

            if (!endpoint && !level.getBlockState(cursor).canBeReplaced()) {
                return null;
            }

            positions.add(cursor);
            cursor = cursor.offset(step);
        }

        return new Run(direction, positions);
    }

    public static boolean extend(Level level, BlockPos clicked, Direction face) {
        BlockState state = level.getBlockState(clicked);

        if (face == null || !(state.getBlock() instanceof DragChainBlock) || !(level.getBlockEntity(clicked) instanceof DragChainBlockEntity chain)) {
            return false;
        }

        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        DragChainBlock.Part part = state.getValue(DragChainBlock.PART);
        boolean front = part == DragChainBlock.Part.END && face == facing;
        boolean back = part == DragChainBlock.Part.START && face == facing.getOpposite();
        List<BlockPos> route = chain.route();

        if ((!front && !back) || route.size() < 2 || route.size() >= MAX_LENGTH) {
            return false;
        }

        BlockPos inner = front ? route.get(route.size() - 2) : route.get(1);
        BlockPos step = clicked.subtract(inner);
        BlockPos target = clicked.offset(step);

        if (!level.getBlockState(target).canBeReplaced()) {
            return false;
        }

        level.setBlock(target, state, Block.UPDATE_ALL);
        level.setBlock(clicked, state.setValue(DragChainBlock.PART, DragChainBlock.Part.MIDDLE)
                .setValue(DragChainBlock.SLOPED, step.getY() != 0), Block.UPDATE_ALL);

        List<BlockPos> extended = new ArrayList<>(route);

        if (front) {
            extended.add(target);
        } else {
            extended.addFirst(target);
        }

        relink(level, route, extended);
        return true;
    }

    public static int extendTo(Level level, BlockPos end, BlockPos shaft, int available) {
        BlockState state = level.getBlockState(end);
        BlockState shaftState = level.getBlockState(shaft);

        if (!(state.getBlock() instanceof DragChainBlock) || !DragChainBlock.isEnd(state) || !isShaft(shaftState)
                || !(level.getBlockEntity(end) instanceof DragChainBlockEntity chain)) {
            return 0;
        }

        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        DragChainBlock.Part part = state.getValue(DragChainBlock.PART);
        Direction outward = part == DragChainBlock.Part.END ? facing : facing.getOpposite();
        Direction.Axis axis = ((IRotate) shaftState.getBlock()).getRotationAxis(shaftState);
        BlockPos diff = shaft.subtract(end);
        int along = diff.getX() * outward.getStepX() + diff.getZ() * outward.getStepZ();
        boolean inLine = BlockPos.ZERO.relative(outward, along).equals(new BlockPos(diff.getX(), 0, diff.getZ()));
        List<BlockPos> route = chain.route();

        if (axis != facing.getClockWise().getAxis() || along < 1 || !inLine
                || (diff.getY() != 0 && Math.abs(diff.getY()) != along)
                || along > available || route.size() < 2 || route.size() + along > MAX_LENGTH) {
            return 0;
        }

        BlockPos step = BlockPos.ZERO.relative(outward).offset(0, Integer.signum(diff.getY()), 0);
        List<BlockPos> added = new ArrayList<>();

        for (int i = 1; i <= along; i++) {
            BlockPos pos = end.offset(step.multiply(i));

            if (i < along && !level.getBlockState(pos).canBeReplaced()) {
                return 0;
            }

            added.add(pos);
        }

        boolean sloped = step.getY() != 0;

        for (int i = 0; i < along; i++) {
            boolean last = i == along - 1;
            BlockState laid = state.setValue(DragChainBlock.PART, last ? part : DragChainBlock.Part.MIDDLE)
                    .setValue(DragChainBlock.SLOPED, !last && sloped);
            level.setBlock(added.get(i), laid, Block.UPDATE_ALL);
        }

        level.setBlock(end, state.setValue(DragChainBlock.PART, DragChainBlock.Part.JOINT), Block.UPDATE_ALL);

        List<BlockPos> extended = new ArrayList<>(route);

        if (part == DragChainBlock.Part.END) {
            extended.addAll(added);
        } else {
            added.forEach(extended::addFirst);
        }

        relink(level, route, extended);
        return along;
    }

    public static BlockState shaftFor(BlockState chain) {
        Direction.Axis axis = chain.getValue(HorizontalKineticBlock.HORIZONTAL_FACING).getClockWise().getAxis();
        return AllBlocks.SHAFT.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, axis);
    }

    static void link(Level level, List<BlockPos> route) {
        for (int i = 0; i <= route.size() - 1; i++) {
            if (level.getBlockEntity(route.get(i)) instanceof DragChainBlockEntity chain) {
                chain.join(route.getFirst(), i);
            }
        }
        if (level.getBlockEntity(route.getFirst()) instanceof DragChainBlockEntity controller) {
            controller.lay(route);
        }
    }

    static void relink(Level level, List<BlockPos> before, List<BlockPos> after) {
        if (level.getBlockEntity(before.getFirst()) instanceof DragChainBlockEntity from
                && level.getBlockEntity(after.getFirst()) instanceof DragChainBlockEntity to) {
            to.adoptHooks(from, HookTrack.Layout.of(before), HookTrack.Layout.of(after),
                    after.indexOf(before.getFirst()));
        }

        link(level, after);
    }

    public static void build(Level level, Run run) {
        BlockState chain =
                FarmToFactoryBlocks.DRAG_CHAIN.get().defaultBlockState().setValue(HorizontalKineticBlock.HORIZONTAL_FACING, run.direction);

        List<BlockPos> positions = run.positions;

        boolean sloped = positions.get(1).getY() != positions.getFirst().getY();

        for (int i = 0; i < positions.size(); i++) {
            DragChainBlock.Part part = DragChainBlock.Part.MIDDLE;

            if (i == 0) {
                part = DragChainBlock.Part.START;
            } else if (i == positions.size() - 1) {
                part = DragChainBlock.Part.END;
            }

            level.setBlock(positions.get(i), chain.setValue(DragChainBlock.PART, part).setValue(DragChainBlock.SLOPED
                    , part == DragChainBlock.Part.MIDDLE && sloped), Block.UPDATE_ALL);
        }

        link(level, positions);
    }
}
