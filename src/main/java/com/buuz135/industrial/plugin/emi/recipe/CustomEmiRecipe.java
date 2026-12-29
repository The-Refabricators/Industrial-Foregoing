package com.buuz135.industrial.plugin.emi.recipe;

import com.buuz135.industrial.plugin.emi.EmiFluids;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import dev.xhyrom.graft.fluid.FluidStack;
import dev.xhyrom.graft.fluid.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public abstract class CustomEmiRecipe implements EmiRecipe {

    private final ResourceLocation id;
    private final List<EmiIngredient> ingredients;
    private final EmiRecipeCategory category;
    private final List<EmiStack> output;

    protected CustomEmiRecipe(ResourceLocation id, EmiRecipeCategory category, List<EmiIngredient> ingredients, List<EmiStack> output) {
        this.id = id;
        this.ingredients = ingredients;
        this.category = category;
        this.output = output;
    }

    public static List<EmiIngredient> combineIng(List<EmiIngredient>... inputs) {
        return Arrays.stream(inputs).flatMap(Collection::stream).toList();
    }

    public static List<EmiIngredient> combineIng(List<EmiIngredient> inputs, EmiIngredient otherInput) {
        List<EmiIngredient> result = new ArrayList<>(inputs);
        result.add(otherInput);
        return result;
    }

    public static List<EmiStack> combineStack(List<EmiStack>... inputs) {
        return Arrays.stream(inputs).flatMap(Collection::stream).toList();
    }

    public static List<EmiIngredient> fromInput(List<Ingredient> ingredients) {
        return ingredients.stream().map(EmiIngredient::of).toList();
    }

    public static List<EmiIngredient> fromInput(EmiIngredient ingredients) {
        return List.of(ingredients);
    }

    public static List<EmiIngredient> fromInput(FluidStack fluidStack) {
        return fromInput(EmiIngredient.of(Collections.singletonList(EmiFluids.of(fluidStack))));
    }

    public static EmiIngredient fromInput(SizedFluidIngredient fluidStack) {
        return EmiIngredient.of(Arrays.stream(fluidStack.getFluids()).map(EmiFluids::of).toList());
    }

    public static List<EmiStack> fromOutput(ItemStack output, FluidStack fluidStack) {
        var list = new ArrayList<EmiStack>();
        list.add(EmiStack.of(output));
        list.add(EmiFluids.of(fluidStack));
        return list;
    }

    public static List<EmiStack> fromOutput(EmiStack output) {
        return List.of(output);
    }

    public static List<EmiIngredient> appendInputBuckets(List<EmiIngredient> inputs, FluidStack... stacks) {
        List<EmiIngredient> result = new ArrayList<>(inputs);
        for (FluidStack stack : stacks) addBucket(result, stack);
        return result;
    }

    public static List<EmiIngredient> appendInputBuckets(List<EmiIngredient> inputs, Collection<FluidStack> stacks) {
        List<EmiIngredient> result = new ArrayList<>(inputs);
        for (FluidStack stack : stacks) addBucket(result, stack);
        return result;
    }

    public static List<EmiStack> appendOutputBuckets(List<EmiStack> outputs, FluidStack... stacks) {
        List<EmiStack> result = new ArrayList<>(outputs);
        for (FluidStack stack : stacks) {
            ItemStack bucket = com.buuz135.industrial.plugin.RecipeViewerHelper.bucketFor(stack);
            if (!bucket.isEmpty()) result.add(EmiStack.of(bucket));
        }
        return result;
    }

    public static List<EmiStack> appendOutputBuckets(List<EmiStack> outputs, Collection<FluidStack> stacks) {
        List<EmiStack> result = new ArrayList<>(outputs);
        for (FluidStack stack : stacks) {
            ItemStack bucket = com.buuz135.industrial.plugin.RecipeViewerHelper.bucketFor(stack);
            if (!bucket.isEmpty()) result.add(EmiStack.of(bucket));
        }
        return result;
    }

    private static void addBucket(List<EmiIngredient> result, FluidStack stack) {
        ItemStack bucket = com.buuz135.industrial.plugin.RecipeViewerHelper.bucketFor(stack);
        if (!bucket.isEmpty()) result.add(EmiStack.of(bucket));
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return ingredients;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return output;
    }
}
