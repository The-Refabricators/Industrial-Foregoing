/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.capability;

import net.minecraft.world.item.ItemStack;

/** Fluid handler for a container item; call {@link #getContainer()} after changing it. */
public interface IFluidHandlerItem extends IFluidHandler {
    ItemStack getContainer();
}
