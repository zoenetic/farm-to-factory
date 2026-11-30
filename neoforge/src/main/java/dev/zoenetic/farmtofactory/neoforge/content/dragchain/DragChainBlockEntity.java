package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.hidepuller.HidePullerBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

public class DragChainBlockEntity extends KineticBlockEntity {

    public static final float TRAVEL_DIVISOR = 750.0F;

    private final IItemHandler handler = new LoadHandler();
    private final HookTrack track = new HookTrack();

    public DragChainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public boolean hasHook() {
        return hook() != null;
    }

    public ItemStack load() {
        HookTrack.Hook hook = hook();
        return hook == null ? ItemStack.EMPTY : hook.load;
    }

    public float position() {
        HookTrack.Hook hook = hook();
        return hook == null ? 0.0F : HookTrack.progress(hook.position, index(), forward());
    }

    public record RenderedHook(float progress, ItemStack load) {
    }

    public RenderedHook renderedHook(float partialTick) {
        DragChainBlockEntity controller = controller();
        return controller.track.rendered(index(), forward(), partialTick, controller.runLength());
    }

    public boolean addHook() {
        DragChainBlockEntity controller = controller();

        if (!controller.track.add(index(), forward())) {
            return false;
        }

        controller.notifyUpdate();
        return true;
    }

    public boolean load(ItemStack stack) {
        HookTrack.Hook hook = hook();

        if (hook == null || !hook.load.isEmpty() || stack.isEmpty()) {
            return false;
        }

        hook.load = stack.copyWithCount(1);
        controller().notifyUpdate();
        return true;
    }

    public void replaceLoad(ItemStack stack) {
        HookTrack.Hook hook = hook();

        if (hook == null) {
            return;
        }

        hook.load = stack.copyWithCount(1);
        controller().notifyUpdate();
    }

    public ItemStack unload() {
        HookTrack.Hook hook = hook();

        if (hook == null) {
            return ItemStack.EMPTY;
        }

        ItemStack taken = hook.load;
        hook.load = ItemStack.EMPTY;
        controller().notifyUpdate();
        return taken;
    }

    public List<ItemStack> removeHooks() {
        DragChainBlockEntity controller = controller();
        List<HookTrack.Hook> removed = index() == 0
                ? controller.track.removeAll()
                : controller.track.removeIn(index(), forward());

        if (!removed.isEmpty()) {
            controller.notifyUpdate();
        }

        return HookTrack.drops(removed);
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || index() != 0) {
            return;
        }

        int length = runLength();
        boolean forward = forward();

        if (!level.isClientSide()) {
            List<HookTrack.Hook> stranded = track.removeOutside(length, forward);

            for (ItemStack drop : HookTrack.drops(stranded)) {
                BlockPos at = worldPosition.relative(facing(), length);
                Containers.dropItemStack(level, at.getX(), at.getY(), at.getZ(), drop);
            }

            if (!stranded.isEmpty()) {
                notifyUpdate();
            }
        }

        track.move(Math.abs(getSpeed()) / TRAVEL_DIVISOR, forward, length, this::holds);
    }

    public float travelSpeed() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return facing.getClockWise().getAxisDirection().getStep() * getSpeed();
    }

    public Direction travelDirection() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return travelSpeed() < 0.0F ? facing.getOpposite() : facing;
    }

    private boolean forward() {
        return travelSpeed() >= 0.0F;
    }

    private Direction facing() {
        return getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
    }

    private HookTrack.Hook hook() {
        return controller().track.in(index(), forward());
    }

    private int index() {
        Direction back = facing().getOpposite();
        int index = 0;

        while (index < DragChainRun.MAX_LENGTH - 1 && inRun(worldPosition.relative(back, index + 1))) {
            index++;
        }

        return index;
    }

    private DragChainBlockEntity controller() {
        BlockPos at = worldPosition.relative(facing().getOpposite(), index());
        return level.getBlockEntity(at) instanceof DragChainBlockEntity controller ? controller : this;
    }

    private int runLength() {
        int length = 1;

        while (length < DragChainRun.MAX_LENGTH && inRun(worldPosition.relative(facing(), length))) {
            length++;
        }

        return length;
    }

    private boolean inRun(BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DragChainBlockEntity other && other.facing() == facing();
    }

    private boolean holds(int block, ItemStack load) {
        BlockPos below = worldPosition.relative(facing(), block).below();
        return level.getBlockEntity(below) instanceof StageBlockEntity stage && stage.accepts(load);
    }


    @Override
    public List<BlockPos>
    addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        return super.addPropagationLocations(block, state, neighbours);
    }

    @Override
    public float propagateRotationTo(
            KineticBlockEntity target,
            BlockState state,
            BlockState other,
            BlockPos diff,
            boolean connectedViaAxes,
            boolean connectedViaCogs
    ) {
        if (!(other.getBlock() instanceof DragChainBlock)) {
            return 0.0F;
        }

        Direction.Axis travel = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING).getAxis();
        if (other.getValue(HorizontalKineticBlock.HORIZONTAL_FACING).getAxis() != travel) {
            return 0.0F;
        }

        Direction step = Direction.fromDelta(diff.getX(), diff.getY(), diff.getZ());
        if (step == null || step.getAxis() != travel) {
            return 0.0F;
        }

        return 1.0F;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        track.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        track.read(tag, registries, clientPacket && level != null ? runLength() : 0);
    }

    @Override
    public float calculateStressApplied() {
        float impact = 1.0F;
        this.lastStressApplied = impact;
        return impact;
    }

    private final class LoadHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return load();
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!hasHook() || !load().isEmpty() || stack.isEmpty()) {
                return stack;
            }

            if (!simulate) {
                load(stack);
            }

            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (load().isEmpty() || amount < 1) {
                return ItemStack.EMPTY;
            }

            ItemStack extracted = load().copy();

            if (!simulate) {
                unload();
            }

            return extracted;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return hasHook() && load().isEmpty();
        }
    }
}
