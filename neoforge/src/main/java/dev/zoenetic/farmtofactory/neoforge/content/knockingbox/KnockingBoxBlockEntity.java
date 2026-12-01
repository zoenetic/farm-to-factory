package dev.zoenetic.farmtofactory.neoforge.content.knockingbox;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorPackage;
import dev.zoenetic.farmtofactory.FarmToFactoryTags;
import dev.zoenetic.farmtofactory.neoforge.content.ExtractOnly;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

public class KnockingBoxBlockEntity extends KineticBlockEntity {

    private static final float WORK_REQUIRED = 1024.0F;

    private final ItemStackHandler output = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler outputView = new ExtractOnly(output);

    private float progress;

    public KnockingBoxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler output() {
        return output;
    }

    public IItemHandler outputView() {
        return outputView;
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide()) {
            return;
        }

        if (getSpeed() == 0.0F || !isSpeedRequirementFulfilled()) {
            return;
        }

        Mob target = findTarget();
        if (target == null) {
            progress = 0.0F;
            return;
        }

        progress += Math.abs(getSpeed());
        if (progress < WORK_REQUIRED) {
            return;
        }

        if (!deliver(target)) {
            return;
        }

        progress = 0.0F;
        target.discard();
    }

    private boolean deliver(Mob target) {
        DragChainBlockEntity chain = chainAbove();
        Item carcass = carcassFor(target);

        if (chain != null && carcass != null) {
            return chain.hasHook() && chain.load(new ItemStack(carcass));
        }

        return insertLoot(rollLoot(target));
    }

    private Item carcassFor(Mob target) {
        if (target.getType() == EntityType.COW || target.getType() == EntityType.MOOSHROOM) {
            return FarmToFactoryItems.DEAD_COW.get();
        }

        return null;
    }

    private Mob findTarget() {
        BlockPos front = getBlockPos().relative(getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING));

        AABB area = new AABB(front).expandTowards(0.0, 1.0, 0.0);

        List<Mob> mobs = level.getEntitiesOfClass(
                Mob.class,
                area,
                mob -> mob.isAlive() && !mob.isBaby() && mob.getType().is(FarmToFactoryTags.KNOCKABLE));

        return mobs.isEmpty() ? null : mobs.getFirst();
    }

    private DragChainBlockEntity chainAbove() {
        BlockEntity above = level.getBlockEntity(getBlockPos().above(2));

        if (above instanceof DragChainBlockEntity chain) {
            return chain;
        }

        return null;
    }

    private List<ItemStack> rollLoot(Mob target) {
        ServerLevel serverLevel = (ServerLevel) level;
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(target.getLootTable());
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, target)
                .withParameter(LootContextParams.ORIGIN, target.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, serverLevel.damageSources().genericKill())
                .create(LootContextParamSets.ENTITY);
        List<ItemStack> loot = new ArrayList<>();
        table.getRandomItems(params, loot::add);
        return loot;
    }

    private boolean insertLoot(List<ItemStack> loot) {
        for (ItemStack stack : loot) {
            if (!ItemHandlerHelper.insertItemStacked(output, stack.copy(), true).isEmpty()) {
                return false;
            }
        }

        for (ItemStack stack : loot) {
            ItemHandlerHelper.insertItemStacked(output, stack, false);
        }

        return true;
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

    @Override
    public float calculateStressApplied() {
        float impact = 8.0F;
        this.lastStressApplied = impact;
        return impact;
    }
}
