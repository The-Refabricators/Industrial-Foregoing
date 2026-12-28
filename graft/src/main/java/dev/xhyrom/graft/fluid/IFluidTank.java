/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid;

import dev.xhyrom.graft.fluid.capability.IFluidHandler.FluidAction;

/** Convenience interface for a single fluid tank. */
public interface IFluidTank {
    FluidStack getFluid();

    int getFluidAmount();

    int getCapacity();

    boolean isFluidValid(FluidStack stack);

    int fill(FluidStack resource, FluidAction action);

    FluidStack drain(int maxDrain, FluidAction action);

    FluidStack drain(FluidStack resource, FluidAction action);
}
