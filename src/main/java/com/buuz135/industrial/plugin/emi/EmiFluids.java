package com.buuz135.industrial.plugin.emi;

import dev.xhyrom.neoport.neoforge.fluids.FluidStack;
import dev.xhyrom.neoport.transfer.FluidBridge;
import dev.emi.emi.api.stack.EmiStack;

/**
 * EMI on Fabric measures fluids in droplets, while the mod works in millibuckets.
 */
public final class EmiFluids {

    public static EmiStack of(FluidStack stack) {
        return stack.isEmpty() ? EmiStack.EMPTY : EmiStack.of(stack.getFluid(), stack.getComponentsPatch(), droplets(stack.getAmount()));
    }

    public static EmiStack of(net.minecraft.world.level.material.Fluid fluid, long millibuckets) {
        return EmiStack.of(fluid, droplets(millibuckets));
    }

    public static long droplets(long millibuckets) {
        return millibuckets * FluidBridge.DROPLETS_PER_MB;
    }
}
