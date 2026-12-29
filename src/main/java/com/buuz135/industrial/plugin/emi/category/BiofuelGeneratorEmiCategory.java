package com.buuz135.industrial.plugin.emi.category;

import com.buuz135.industrial.module.ModuleGenerator;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;

public class BiofuelGeneratorEmiCategory extends EmiRecipeCategory {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "biofuel_generator");

    public BiofuelGeneratorEmiCategory() {
        super(ID, EmiStack.of(ModuleGenerator.BIOFUEL_GENERATOR.getBlock()));
    }
}
