/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.registry.NeoForgeMod;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Matches only when every child ingredient matches. */
public final class IntersectionFluidIngredient extends FluidIngredient {
    public static final MapCodec<IntersectionFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            FluidIngredient.LIST_CODEC_NON_EMPTY.fieldOf("children").forGetter(IntersectionFluidIngredient::children)
    ).apply(builder, IntersectionFluidIngredient::new));

    private final List<FluidIngredient> children;

    public IntersectionFluidIngredient(List<FluidIngredient> children) {
        if (children.isEmpty()) throw new IllegalArgumentException("Cannot create an IntersectionFluidIngredient with no children, use FluidIngredient.of() to create an empty ingredient");
        this.children = children;
    }

    public static FluidIngredient of(FluidIngredient... ingredients) {
        if (ingredients.length == 0) {
            throw new IllegalArgumentException("Cannot create an IntersectionFluidIngredient with no children, use FluidIngredient.of() to create an empty ingredient");
        }
        if (ingredients.length == 1) return ingredients[0];
        return new IntersectionFluidIngredient(Arrays.asList(ingredients));
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : this.children) {
            if (!child.test(stack)) return false;
        }
        return true;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return this.children.stream().flatMap(FluidIngredient::generateStacks).filter(this);
    }

    @Override
    public boolean isSimple() {
        for (FluidIngredient child : this.children) {
            if (!child.isSimple()) return false;
        }
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return NeoForgeMod.INTERSECTION_FLUID_INGREDIENT_TYPE.get();
    }

    public List<FluidIngredient> children() {
        return this.children;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.children);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof IntersectionFluidIngredient ingredient && this.children.equals(ingredient.children);
    }
}
