package dev.zoenetic.letsautomate.neoforge.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class LiveContainer implements Container {

    private final Level level;
    private final BlockPos pos;

    LiveContainer(Level level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    private Container current() {
        return level.getBlockEntity(pos) instanceof Container container ? container : null;
    }

    @Override
    public int getContainerSize() {
        Container container = current();
        return container == null ? 0 : container.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        Container container = current();
        return container == null || !container.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        Container container = current();
        return container == null ? ItemStack.EMPTY : container.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        Container container = current();
        return container == null ? ItemStack.EMPTY : container.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        Container container = current();
        return container == null ? ItemStack.EMPTY : container.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        Container container = current();
        if (container != null) {
            container.setItem(slot, stack);
        }
    }

    @Override
    public int getMaxStackSize() {
        Container container = current();
        return container == null ? 0 : container.getMaxStackSize();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        Container container = current();
        return container != null && container.canPlaceItem(slot, stack);
    }

    @Override
    public void setChanged() {
        Container container = current();
        if (container != null) {
            container.setChanged();
        }
    }

    @Override
    public void clearContent() {
        Container container = current();
        if (container != null) {
            container.clearContent();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }
}
