/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.item;

import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.capability.IFluidHandler;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** A slot based item inventory. Returned stacks must not be modified. */
public interface IItemHandler {
    int getSlots();

    ItemStack getStackInSlot(int slot);

    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    /** Mirrors {@link Container#canPlaceItem(int, ItemStack)} without looking at current contents. */
    boolean isItemValid(int slot, ItemStack stack);
}
