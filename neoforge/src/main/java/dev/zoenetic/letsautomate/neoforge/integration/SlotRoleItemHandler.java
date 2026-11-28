package dev.zoenetic.letsautomate.neoforge.integration;

import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class SlotRoleItemHandler extends InvWrapper {

    private final MachineAccess machine;

    SlotRoleItemHandler(Container container, MachineAccess machine) {
        super(container);
        this.machine = machine;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return machine.inputSlots().contains(slot) ? super.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return machine.outputSlots().contains(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return machine.inputSlots().contains(slot) && super.isItemValid(slot, stack);
    }
}
