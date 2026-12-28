/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.crafting;

import com.mojang.serialization.MapCodec;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.FluidType;
import dev.xhyrom.graft.registry.NeoForgeMod;
import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.stream.Stream;

/** Matches one specific fluid, ignoring components. */
public class SingleFluidIngredient extends FluidIngredient {
    public static final MapCodec<SingleFluidIngredient> CODEC = FluidStack.FLUID_NON_EMPTY_CODEC
            .xmap(SingleFluidIngredient::new, SingleFluidIngredient::fluid).fieldOf("fluid");

    private final Holder<Fluid> fluid;

    public SingleFluidIngredient(Holder<Fluid> fluid) {
        if (fluid.is(Fluids.EMPTY.builtInRegistryHolder())) {
            throw new IllegalStateException("SingleFluidIngredient must not be constructed with minecraft:empty, use FluidIngredient.empty() instead!");
        }
        this.fluid = fluid;
    }

    @Override
    public boolean test(FluidStack fluidStack) {
        return fluidStack.is(this.fluid);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.of(new FluidStack(this.fluid, FluidType.BUCKET_VOLUME));
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return NeoForgeMod.SINGLE_FLUID_INGREDIENT_TYPE.get();
    }

    @Override
    public int hashCode() {
        return this.fluid.value().hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof SingleFluidIngredient ingredient && ingredient.fluid.is(this.fluid);
    }

    public Holder<Fluid> fluid() {
        return this.fluid;
    }
}
