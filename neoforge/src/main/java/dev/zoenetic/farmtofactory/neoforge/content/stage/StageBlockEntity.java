package dev.zoenetic.farmtofactory.neoforge.content.stage;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.zoenetic.farmtofactory.neoforge.content.ExtractOnly;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

public abstract class StageBlockEntity extends SmartBlockEntity {

    public record Outcome(ItemStack product, ItemStack remainder) {
    }

    public static final float WORK_REQUIRED = 1024.0F;

    private final ItemStackHandler output = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler outputView = new ExtractOnly(output);

    private float progress;

    protected StageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract Outcome outcomeFor(ItemStack cargo);

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public ItemStackHandler output() {
        return output;
    }

    public IItemHandler outputView() {
        return outputView;
    }

    public boolean accepts(ItemStack cargo) {
        return outcomeFor(cargo) != null;
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) {
            return;
        }

        DragChainBlockEntity chain = chainAbove();
        if (chain == null) {
            progress = 0.0F;
            return;
        }

        float speed = Math.abs(chain.getSpeed());
        if (speed == 0.0F) {
            return;
        }

        Outcome outcome = outcomeFor(chain.cargo());
        if (outcome == null || chain.position() < 0.5F) {
            return;
        }

        if (!ItemHandlerHelper.insertItemStacked(output, outcome.product().copy(), true).isEmpty()) {
            return;
        }

        progress += speed;
        if (progress >= WORK_REQUIRED) {
            return;
        }

        progress = 0.0F;
        ItemHandlerHelper.insertItemStacked(output, outcome.product(), false);
        chain.replaceCargo(outcome.remainder());
    }

    private DragChainBlockEntity chainAbove() {
        BlockEntity above = level.getBlockEntity(getBlockPos().above());

        if (above instanceof DragChainBlockEntity chain) {
            return chain;
        }

        return null;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Progress", progress);
        tag.put("Output", output.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progress = tag.getFloat("Progress");
        output.deserializeNBT(registries, tag.getCompound("Output"));
    }
}
