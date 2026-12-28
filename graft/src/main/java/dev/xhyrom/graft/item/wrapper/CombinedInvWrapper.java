/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item.wrapper;

import dev.xhyrom.graft.item.IItemHandlerModifiable;
import net.minecraft.world.item.ItemStack;

/** Combines several modifiable handlers into one handler. */
public class CombinedInvWrapper implements IItemHandlerModifiable {
    protected final IItemHandlerModifiable[] itemHandler;
    protected final int[] baseIndex;
    protected final int slotCount;

    public CombinedInvWrapper(IItemHandlerModifiable... itemHandler) {
        this.itemHandler = itemHandler;
        this.baseIndex = new int[itemHandler.length];
        int index = 0;
        for (int i = 0; i < itemHandler.length; i++) {
            index += itemHandler[i].getSlots();
            this.baseIndex[i] = index;
        }
        this.slotCount = index;
    }

    protected int getIndexForSlot(int slot) {
        if (slot < 0) return -1;
        for (int i = 0; i < this.baseIndex.length; i++) {
            if (slot - this.baseIndex[i] < 0) return i;
        }
        return -1;
    }

    protected IItemHandlerModifiable getHandlerFromIndex(int index) {
        if (index < 0 || index >= this.itemHandler.length) return (IItemHandlerModifiable) EmptyItemHandler.INSTANCE;
        return this.itemHandler[index];
    }

    protected int getSlotFromIndex(int slot, int index) {
        if (index <= 0 || index >= this.baseIndex.length) return slot;
        return slot - this.baseIndex[index - 1];
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        int index = this.getIndexForSlot(slot);
        this.getHandlerFromIndex(index).setStackInSlot(this.getSlotFromIndex(slot, index), stack);
    }

    @Override
    public int getSlots() {
        return this.slotCount;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        int index = this.getIndexForSlot(slot);
        return this.getHandlerFromIndex(index).getStackInSlot(this.getSlotFromIndex(slot, index));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        int index = this.getIndexForSlot(slot);
        return this.getHandlerFromIndex(index).insertItem(this.getSlotFromIndex(slot, index), stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        int index = this.getIndexForSlot(slot);
        return this.getHandlerFromIndex(index).extractItem(this.getSlotFromIndex(slot, index), amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        int index = this.getIndexForSlot(slot);
        return this.getHandlerFromIndex(index).getSlotLimit(this.getSlotFromIndex(slot, index));
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        int index = this.getIndexForSlot(slot);
        return this.getHandlerFromIndex(index).isItemValid(this.getSlotFromIndex(slot, index), stack);
    }
}
