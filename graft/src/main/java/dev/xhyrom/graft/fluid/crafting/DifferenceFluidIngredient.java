/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.registry.NeoForgeMod;

import java.util.Objects;
import java.util.stream.Stream;

/** Matches everything in {@code base} that is not in {@code subtracted}. */
public final class DifferenceFluidIngredient extends FluidIngredient {
    public static final MapCodec<DifferenceFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("base").forGetter(DifferenceFluidIngredient::base),
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("subtracted").forGetter(DifferenceFluidIngredient::subtracted)
    ).apply(builder, DifferenceFluidIngredient::new));

    private final FluidIngredient base;
    private final FluidIngredient subtracted;

    public DifferenceFluidIngredient(FluidIngredient base, FluidIngredient subtracted) {
        this.base = base;
        this.subtracted = subtracted;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return this.base.generateStacks().filter(this.subtracted.negate());
    }

    @Override
    public boolean test(FluidStack stack) {
        return this.base.test(stack) && !this.subtracted.test(stack);
    }

    @Override
    public boolean isSimple() {
        return this.base.isSimple() && this.subtracted.isSimple();
    }

    @Override
    public FluidIngredientType<?> getType() {
        return NeoForgeMod.DIFFERENCE_FLUID_INGREDIENT_TYPE.get();
    }

    public static FluidIngredient of(FluidIngredient base, FluidIngredient subtracted) {
        return new DifferenceFluidIngredient(base, subtracted);
    }

    public FluidIngredient base() {
        return this.base;
    }

    public FluidIngredient subtracted() {
        return this.subtracted;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.base, this.subtracted);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof DifferenceFluidIngredient ingredient
                && ingredient.base.equals(this.base) && ingredient.subtracted.equals(this.subtracted);
    }
}
