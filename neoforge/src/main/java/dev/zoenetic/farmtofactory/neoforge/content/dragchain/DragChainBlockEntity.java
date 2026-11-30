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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

public class DragChainBlockEntity extends KineticBlockEntity {

    public static final float TRAVEL_DIVISOR = 750.0F;

    private final IItemHandler handler = new LoadHandler();
    private boolean hook;
    private ItemStack load = ItemStack.EMPTY;
    private float position;

    public DragChainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public boolean hasHook() {
        return hook;
    }

    public ItemStack load() {
        return load;
    }

    public float position() {
        return position;
    }

    public float renderedPosition(float partialTick) {
        if (!hook || position >= 1.0F) {
            return position;
        }

        return Math.min(1.0F, position + Math.abs(getSpeed()) / TRAVEL_DIVISOR * partialTick);
    }

    public boolean addHook() {
        if (hook) {
            return false;
        }

        hook = true;
        load = ItemStack.EMPTY;
        position = 0.0F;
        notifyUpdate();
        return true;
    }

    public boolean load(ItemStack stack) {
        if (!hook || !load.isEmpty() || stack.isEmpty()) {
            return false;
        }

        load = stack.copyWithCount(1);
        notifyUpdate();
        return true;
    }

    public void replaceLoad(ItemStack stack) {
        load = stack.copyWithCount(1);
        notifyUpdate();
    }

    public ItemStack unload() {
        ItemStack taken = load;
        load = ItemStack.EMPTY;
        notifyUpdate();
        return taken;
    }

    private void receive(ItemStack carried) {
        hook = true;
        load = carried;
        position = 0.0F;
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null) {
            return;
        }

        if (!hook || getSpeed() == 0.0F) {
            return;
        }

        StageBlockEntity stage = stageBelow();
        boolean held = stage != null && stage.accepts(load);
        float limit = held ? 0.5F : 1.0F;

        if (position < limit) {
            position = Math.min(1.0F, position + Math.abs(getSpeed()) / TRAVEL_DIVISOR);
            return;
        }

        if (level.isClientSide() || held) {
            return;
        }

        DragChainBlockEntity next = nextInLine();
        if (next == null) {
            return;
        }

        next.receive(load);
        hook = false;
        load = ItemStack.EMPTY;
        position = 0.0F;
        notifyUpdate();
    }

    public float travelSpeed() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return facing.getClockWise().getAxisDirection().getStep() * getSpeed();
    }

    public Direction travelDirection() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return travelSpeed() < 0.0F ? facing.getOpposite() : facing;
    }

    private DragChainBlockEntity nextInLine() {
        Direction travel = travelDirection();
        BlockEntity ahead = level.getBlockEntity(worldPosition.relative(travel));
        if (ahead instanceof DragChainBlockEntity chain) {
            return chain;
        }
        return runStart(travel);
    }

    private DragChainBlockEntity runStart(Direction travel) {
        BlockPos cursor = getBlockPos();
        Direction back = travel.getOpposite();
        for (int step = 0; step < DragChainRun.MAX_LENGTH; step++) {
            BlockPos candidate = cursor.relative(back);
            if (!(level.getBlockEntity(candidate) instanceof DragChainBlockEntity)) {
                break;
            }
            cursor = candidate;
        }
        if (cursor.equals(getBlockPos())) {
            return null;
        }
        return (DragChainBlockEntity) level.getBlockEntity(cursor);
    }

    private StageBlockEntity stageBelow() {
        BlockEntity below = level.getBlockEntity(getBlockPos().below());
        if (below instanceof StageBlockEntity stage) {
            return stage;
        }
        return null;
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
        tag.putBoolean("Hook", hook);
        tag.putFloat("Position", position);
        if (!load.isEmpty()) {
            tag.put("Load", load.save(registries));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        hook = tag.getBoolean("Hook");
        position = tag.getFloat("Position");
        load = tag.contains("Load") ? ItemStack.parseOptional(registries, tag.getCompound("Load")) : ItemStack.EMPTY;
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
            return load;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!hook || !load.isEmpty() || stack.isEmpty()) {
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
            if (load.isEmpty() || amount < 1) {
                return ItemStack.EMPTY;
            }

            ItemStack extracted = load.copy();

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
            return hook && load.isEmpty();
        }
    }
}
