package com.buuz135.industrial.plugin.jei;

import dev.xhyrom.neoport.neoforge.fluids.FluidStack;
import dev.xhyrom.neoport.transfer.FluidBridge;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.fabric.ingredients.fluids.JeiFluidIngredient;

import java.util.Arrays;
import java.util.List;

/**
 * JEI on Fabric describes fluids as variants measured in droplets, while the mod works in millibuckets.
 */
public final class JeiFluids {

    public static long droplets(long millibuckets) {
        return millibuckets * FluidBridge.DROPLETS_PER_MB;
    }

    public static List<IJeiFluidIngredient> of(FluidStack stack) {
        return of(List.of(stack));
    }

    public static List<IJeiFluidIngredient> of(FluidStack[] stacks) {
        return of(Arrays.asList(stacks));
    }

    public static List<IJeiFluidIngredient> of(List<FluidStack> stacks) {
        return stacks.stream()
                .filter(stack -> !stack.isEmpty())
                .<IJeiFluidIngredient>map(stack -> new JeiFluidIngredient(FluidBridge.toVariant(stack), droplets(stack.getAmount())))
                .toList();
    }
}
