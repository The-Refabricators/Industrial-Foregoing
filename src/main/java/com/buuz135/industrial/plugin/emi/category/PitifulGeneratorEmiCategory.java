package com.buuz135.industrial.plugin.emi.category;

import com.buuz135.industrial.module.ModuleGenerator;
import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;

public class PitifulGeneratorEmiCategory extends EmiRecipeCategory {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "pitiful_generator");

    public PitifulGeneratorEmiCategory() {
        super(ID, EmiStack.of(ModuleGenerator.PITIFUL_GENERATOR.getBlock()));
    }
}
