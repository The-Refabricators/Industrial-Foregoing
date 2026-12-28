package dev.xhyrom.graft.capability.transfer;

import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.minecraft.world.item.ItemStack;

/** A slot that is not part of any inventory. */
public class StackSlot extends SingleStackStorage {
    private ItemStack stack;

    public StackSlot(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public ItemStack getStack() {
        return this.stack;
    }

    @Override
    protected void setStack(ItemStack stack) {
        this.stack = stack;
    }
}
