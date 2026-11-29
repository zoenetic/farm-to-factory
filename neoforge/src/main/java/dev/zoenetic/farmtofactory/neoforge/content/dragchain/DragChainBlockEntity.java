package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.hidepuller.HidePullerBlockEntity;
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

    private static final float TRAVEL_DIVISOR = 640.0F;

    private final IItemHandler handler = new CargoHandler();

    private ItemStack cargo = ItemStack.EMPTY;

    private float position;

    public DragChainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public float position() {
        return position;
    }

    public float renderedPosition(float partialTick) {
        if (cargo.isEmpty() || position >= 1.0F) {
            return position;
        }

        return Math.min(1.0F, position + Math.abs(getSpeed()) / TRAVEL_DIVISOR * partialTick);
    }

    public IItemHandler handler() {
        return handler;
    }

    public ItemStack cargo() {
        return cargo;
    }

    public boolean acceptCargo(ItemStack stack) {
        if (!cargo.isEmpty() || stack.isEmpty()) {
            return false;
        }

        cargo = stack.copyWithCount(1);
        position = 0.0F;
        notifyUpdate();
        return true;
    }

    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        super.addPropagationLocations(block, state, neighbours);
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        neighbours.add(getBlockPos().relative(facing));
        neighbours.add(getBlockPos().relative(facing.getOpposite()));
        return neighbours;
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

        if (diff.distManhattan(BlockPos.ZERO) != 1 || Direction.fromDelta(diff.getX(), diff.getY(), diff.getZ()).getAxis() != travel) {
            return 0.0F;
        }

        return 1.0F;
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null) {
            return;
        }

        if (cargo.isEmpty() || getSpeed() == 0.0F) {
            return;
        }

        HidePullerBlockEntity stage = stageBelow();
        boolean held = stage != null && stage.accepts(cargo);
        float limit = held ? 0.5F : 1.0F;

        if (position < limit) {
            position = Math.min(1.0F, position + Math.abs(getSpeed()) / TRAVEL_DIVISOR);
            return;
        }

        if (level.isClientSide()) {
            return;
        }

        DragChainBlockEntity next = nextInLine();
        if (next == null) {
            return;
        }

        if (next.acceptCargo(cargo)) {
            cargo = ItemStack.EMPTY;
            position = 0.0F;
            notifyUpdate();
        }
    }

    public void replaceCargo(ItemStack stack) {
        cargo = stack.copyWithCount(1);
        notifyUpdate();
    }

    public Direction travelDirection() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return getSpeed() < 0.0F ? facing.getOpposite() : facing;
    }

    private DragChainBlockEntity nextInLine() {
        BlockEntity next = level.getBlockEntity(getBlockPos().relative(travelDirection()));
        if (next instanceof DragChainBlockEntity chain) {
            return chain;
        }
        return null;
    }

    private HidePullerBlockEntity stageBelow() {
        BlockEntity below = level.getBlockEntity(getBlockPos().below());
        if (below instanceof HidePullerBlockEntity stage) {
            return stage;
        }
        return null;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Position", position);
        if (!cargo.isEmpty()) {
            tag.put("Cargo", cargo.save(registries));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        position = tag.getFloat("Position");
        cargo = tag.contains("Cargo") ? ItemStack.parseOptional(registries, tag.getCompound("Cargo")) : ItemStack.EMPTY;
    }

    @Override
    public float calculateStressApplied() {
        float impact = 1.0F;
        this.lastStressApplied = impact;
        return impact;
    }

    private final class CargoHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return cargo;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!cargo.isEmpty() || stack.isEmpty()) {
                return stack;
            }

            if (!simulate) {
                acceptCargo(stack);
            }

            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (cargo.isEmpty() || amount < 1) {
                return ItemStack.EMPTY;
            }

            ItemStack extracted = cargo.copy();

            if (!simulate) {
                cargo = ItemStack.EMPTY;
                position = 0.0F;
                setChanged();
            }

            return extracted;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return cargo.isEmpty();
        }
    }
}
