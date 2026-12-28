/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item.wrapper;

import com.google.common.base.Preconditions;
import dev.xhyrom.graft.item.IItemHandlerModifiable;
import net.minecraft.world.item.ItemStack;

/** Exposes a range of slots of another handler, shifting the slot indices. */
public class RangedWrapper implements IItemHandlerModifiable {
    private final IItemHandlerModifiable compose;
    private final int minSlot;
    private final int maxSlot;

    public RangedWrapper(IItemHandlerModifiable compose, int minSlot, int maxSlotExclusive) {
        Preconditions.checkArgument(maxSlotExclusive > minSlot, "Max slot must be greater than min slot");
        this.compose = compose;
        this.minSlot = minSlot;
        this.maxSlot = maxSlotExclusive;
    }

    private boolean inRange(int localSlot) {
        return localSlot + this.minSlot < this.maxSlot;
    }

    @Override
    public int getSlots() {
        return this.maxSlot - this.minSlot;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.inRange(slot) ? this.compose.getStackInSlot(slot + this.minSlot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return this.inRange(slot) ? this.compose.insertItem(slot + this.minSlot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return this.inRange(slot) ? this.compose.extractItem(slot + this.minSlot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (this.inRange(slot)) this.compose.setStackInSlot(slot + this.minSlot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.inRange(slot) ? this.compose.getSlotLimit(slot + this.minSlot) : 0;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.inRange(slot) && this.compose.isItemValid(slot + this.minSlot, stack);
    }
}
