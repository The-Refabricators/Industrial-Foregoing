/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item.wrapper;

import dev.xhyrom.graft.item.IItemHandlerModifiable;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Exposes a vanilla {@link Container} as an item handler. */
public class InvWrapper implements IItemHandlerModifiable {
    private final Container inv;

    public InvWrapper(Container inv) {
        this.inv = inv;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof InvWrapper wrapper && this.getInv().equals(wrapper.getInv());
    }

    @Override
    public int hashCode() {
        return this.getInv().hashCode();
    }

    @Override
    public int getSlots() {
        return this.inv.getContainerSize();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.inv.getItem(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack existing = this.inv.getItem(slot);
        int limit = Math.min(stack.getMaxStackSize(), this.getSlotLimit(slot));
        if (!existing.isEmpty()) {
            if (existing.getCount() >= Math.min(existing.getMaxStackSize(), this.getSlotLimit(slot))) return stack;
            if (!ItemStack.isSameItemSameComponents(stack, existing)) return stack;
            if (!this.inv.canPlaceItem(slot, stack)) return stack;
            limit -= existing.getCount();
        } else if (!this.inv.canPlaceItem(slot, stack)) {
            return stack;
        }

        if (stack.getCount() <= limit) {
            if (!simulate) {
                ItemStack placed = stack.copy();
                if (!existing.isEmpty()) {
                    placed.grow(existing.getCount());
                    this.inv.setItem(slot, placed);
                } else {
                    this.inv.setItem(slot, stack);
                }
                this.inv.setChanged();
            }
            return ItemStack.EMPTY;
        }

        ItemStack remainder = stack.copy();
        ItemStack placed = remainder.split(limit);
        if (!simulate) {
            if (!existing.isEmpty()) placed.grow(existing.getCount());
            this.inv.setItem(slot, placed);
            this.inv.setChanged();
            return remainder;
        }
        return stack.copyWithCount(stack.getCount() - limit);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.EMPTY;
        ItemStack existing = this.inv.getItem(slot);
        if (existing.isEmpty()) return ItemStack.EMPTY;
        if (simulate) return existing.copyWithCount(Math.min(existing.getCount(), amount));
        int extracted = Math.min(existing.getCount(), amount);
        ItemStack removed = this.inv.removeItem(slot, extracted);
        this.inv.setChanged();
        return removed;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        this.inv.setItem(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.inv.getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.inv.canPlaceItem(slot, stack);
    }

    public Container getInv() {
        return this.inv;
    }
}
