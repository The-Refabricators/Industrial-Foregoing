package com.buuz135.industrial.plugin.emi.recipe;

import com.buuz135.industrial.config.machine.generator.BiofuelGeneratorConfig;
import com.buuz135.industrial.plugin.RecipeViewerHelper;
import com.buuz135.industrial.plugin.emi.EmiFluids;
import com.buuz135.industrial.plugin.emi.IFEmiPlugin;
import com.buuz135.industrial.plugin.emi.widget.NormalTankEmiWidget;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.text.DecimalFormat;
import java.util.List;

public class BiofuelGeneratorEmiRecipe extends CustomEmiRecipe {

    public BiofuelGeneratorEmiRecipe() {
        super(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "/biofuel_generator"),
                IFEmiPlugin.BIOFUEL_GENERATOR_EMI_CATEGORY,
                appendInputBuckets(List.of(EmiFluids.of(RecipeViewerHelper.biofuelGeneratorFuel())), RecipeViewerHelper.biofuelGeneratorFuel()),
                List.of());
    }

    @Override
    public int getDisplayWidth() {
        return 170;
    }

    @Override
    public int getDisplayHeight() {
        return 68;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.add(new NormalTankEmiWidget(this.getInputs().getFirst(), 1000, 1, 1));
        widgets.addDrawable(0, 0, 0, 0, (draw, mouseX, mouseY, delta) -> {
            int x = 24;
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.time").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(RecipeViewerHelper.biofuelGeneratorBurnTicks() / 20D) + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.sec_short").getString(), x, 4, 0xFFFFFFFF, false);
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.production").getString() + ChatFormatting.DARK_AQUA + BiofuelGeneratorConfig.powerPerTick + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.fe_t").getString(), x, 4 + Minecraft.getInstance().font.lineHeight, 0xFFFFFFFF, false);
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.total").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(RecipeViewerHelper.biofuelGeneratorTotalEnergy()) + ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.display._fe").getString(), x, 4 + Minecraft.getInstance().font.lineHeight * 2, 0xFFFFFFFF, false);
        });
    }
}
