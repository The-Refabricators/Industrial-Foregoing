/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.plugin.jei;

import com.buuz135.industrial.plugin.RecipeViewerHelper;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.crafting.SizedFluidIngredient;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public class JEIHelper {

    public static boolean isInstalled() {
        return false;
    }

    public static void openBlockUses(ItemStack stack) {
        if (isInstalled()) JEICustomPlugin.showUses(stack);
    }

    /** Adds hidden bucket ingredients so JEI lookups on bucket items find fluid recipes and vice versa. */
    public static void addFluidBucket(IRecipeLayoutBuilder builder, RecipeIngredientRole role, FluidStack stack) {
        ItemStack bucket = RecipeViewerHelper.bucketFor(stack);
        if (!bucket.isEmpty()) {
            builder.addInvisibleIngredients(role).addItemStack(bucket);
        }
    }

    public static void addFluidBuckets(IRecipeLayoutBuilder builder, RecipeIngredientRole role, Collection<FluidStack> stacks) {
        for (FluidStack stack : stacks) {
            addFluidBucket(builder, role, stack);
        }
    }

    public static void addFluidBuckets(IRecipeLayoutBuilder builder, RecipeIngredientRole role, FluidStack[] stacks) {
        for (FluidStack stack : stacks) {
            addFluidBucket(builder, role, stack);
        }
    }

    public static void addFluidBuckets(IRecipeLayoutBuilder builder, RecipeIngredientRole role, SizedFluidIngredient ingredient) {
        addFluidBuckets(builder, role, ingredient.getFluids());
    }
}
