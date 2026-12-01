package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DragChainBlockEntity extends KineticBlockEntity {

    public static final float TRAVEL_DIVISOR = 750.0F;

    private final IItemHandler handler = new LoadHandler();
    private final HookTrack track = new HookTrack();
    private BlockPos toController = BlockPos.ZERO;
    private int index;
    private List<BlockPos> path = List.of();
    private boolean dismantling;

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
        return hook == null ? 0.0F : layout().progress(hook.position, index(), forward());
    }

    public record RenderedHook(float progress, ItemStack load) {
    }

    public RenderedHook renderedHook(float partialTick) {
        DragChainBlockEntity controller = controller();
        return controller.track.rendered(index(), forward(), partialTick, layout());
    }

    public boolean addHook() {
        DragChainBlockEntity controller = controller();

        if (!controller.track.add(index(), forward(), layout())) {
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

    public void join(BlockPos controller, int index) {
        this.toController = controller.subtract(worldPosition);
        this.index = index;

        if (index != 0) {
            path = List.of();
        }

        notifyUpdate();
    }

    public void lay(List<BlockPos> route) {
        path = route.stream().map(pos -> pos.subtract(worldPosition)).toList();
        notifyUpdate();
    }

    public List<BlockPos> route() {
        DragChainBlockEntity controller = controller();
        if (controller.path.isEmpty()) {
            return List.of(controller.worldPosition);
        }

        return controller.path.stream().map(controller.worldPosition::offset).toList();
    }

    public List<ItemStack> dismantle() {
        DragChainBlockEntity controller = controller();
        if (level == null || level.isClientSide || controller.dismantling) {
            return List.of();
        }

        controller.dismantling = true;

        List<BlockPos> route = route();
        List<ItemStack> drops = new ArrayList<>(HookTrack.drops(controller.track.removeAll()));
        drops.add(new ItemStack(Items.CHAIN, route.size()));

        if (DragChainBlock.isPulley(getBlockState())) {
            drops.add(AllBlocks.SHAFT.asStack());
        }

        for (BlockPos pos : route) {
            BlockState state = level.getBlockState(pos);
            if (pos.equals(worldPosition) || !(state.getBlock() instanceof DragChainBlock)) {
                continue;
            }

            BlockState replacement = DragChainBlock.isPulley(state)
                    ? DragChainRun.shaftFor(state)
                    : Blocks.AIR.defaultBlockState();
            level.setBlock(pos, replacement, Block.UPDATE_ALL);
        }

        return drops;
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || index() != 0) {
            return;
        }

        track.move(Math.abs(getSpeed()) / TRAVEL_DIVISOR, forward(), layout(), this::holds);
    }

    public float travelSpeed() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return facing.getClockWise().getAxisDirection().getStep() * getSpeed();
    }

    public Direction travelDirection() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        return travelSpeed() < 0.0F ? facing.getOpposite() : facing;
    }

    public void adoptHooks(DragChainBlockEntity from, HookTrack.Layout before, HookTrack.Layout after, int shift) {
        track.absorb(from.track, before, after, shift);
        from.notifyUpdate();
        notifyUpdate();
    }

    private boolean forward() {
        return travelSpeed() >= 0.0F;
    }

    private HookTrack.Hook hook() {
        return controller().track.in(index(), forward(), layout());
    }

    private int index() {
        return index;
    }

    private DragChainBlockEntity controller() {
        BlockPos at = worldPosition.offset(toController);
        return level.getBlockEntity(at) instanceof DragChainBlockEntity controller ? controller : this;
    }

    private HookTrack.Layout layout() {
        return HookTrack.Layout.of(route());
    }

    private static boolean flat(List<BlockPos> route, int block) {
        int y = route.get(block).getY();
        boolean in = block == 0 || route.get(block - 1).getY() == y;
        boolean out = block + 1 == route.size() || route.get(block + 1).getY() == y;
        return in && out;
    }

    private boolean holds(int block, ItemStack load) {
        List<BlockPos> route = route();

        if (!flat(route, block)) {
            return false;
        }

        BlockPos below = route.get(block).below(2);
        return level.getBlockEntity(below) instanceof StageBlockEntity stage && stage.accepts(load);
    }


    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        List<BlockPos> route = route();
        if (index > 0 && !neighbours.contains(route.get(index - 1))) {
            neighbours.add(route.get(index - 1));
        }

        if (index + 1 < route.size() && !neighbours.contains(route.get(index + 1))) {
            neighbours.add(route.get(index + 1));
        }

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
        if (!(target instanceof DragChainBlockEntity chain) || chain.controller() != controller()) {
            return 0.0F;
        }

        return Math.abs(chain.index - index) == 1 ? 1.0F : 0.0F;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Controller", toController.asLong());
        tag.putInt("Index", index);
        tag.putLongArray("Path", path.stream().mapToLong(BlockPos::asLong).toArray());
        track.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        toController = BlockPos.of(tag.getLong("Controller"));
        index = tag.getInt("Index");
        path = Arrays.stream(tag.getLongArray("Path")).mapToObj(BlockPos::of).toList();
        track.read(tag, registries, clientPacket && level != null ? layout().total() : 0.0F);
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
