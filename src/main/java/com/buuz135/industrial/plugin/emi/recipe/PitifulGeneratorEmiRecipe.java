package com.buuz135.industrial.plugin.emi.recipe;

import com.buuz135.industrial.config.machine.generator.PitifulGeneratorConfig;
import com.buuz135.industrial.plugin.emi.IFEmiPlugin;
import com.buuz135.industrial.plugin.jei.generator.PitifulGeneratorFuel;
import com.buuz135.industrial.utils.Reference;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.text.DecimalFormat;
import java.util.List;

public class PitifulGeneratorEmiRecipe extends CustomEmiRecipe {

    private final PitifulGeneratorFuel fuel;

    public PitifulGeneratorEmiRecipe(PitifulGeneratorFuel fuel) {
        super(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "/pitiful_generator/" + BuiltInRegistries.ITEM.getKey(fuel.fuel().getItem()).getPath()),
                IFEmiPlugin.PITIFUL_GENERATOR_EMI_CATEGORY,
                List.of(EmiStack.of(fuel.fuel())),
                List.of());
        this.fuel = fuel;
    }

    @Override
    public int getDisplayWidth() {
        return 150;
    }

    @Override
    public int getDisplayHeight() {
        return Minecraft.getInstance().font.lineHeight * 3 + 8;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.getInputs().getFirst(), 1, 16);
        widgets.addDrawable(0, 0, 0, 0, (draw, mouseX, mouseY, delta) -> {
            int x = 24;
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.time").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(fuel.burnTicks() / 20D) + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.sec_short").getString(), x, 0, 0xFFFFFFFF, false);
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.production").getString() + ChatFormatting.DARK_AQUA + PitifulGeneratorConfig.powerPerTick + ChatFormatting.DARK_GRAY + Component.translatable("tooltip.industrialforegoing.fe_t").getString(), x, Minecraft.getInstance().font.lineHeight, 0xFFFFFFFF, false);
            draw.drawString(Minecraft.getInstance().font, ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.jei.recipe.total").getString() + ChatFormatting.DARK_AQUA + new DecimalFormat().format(fuel.totalEnergy()) + ChatFormatting.DARK_GRAY + Component.translatable("text.industrialforegoing.display._fe").getString(), x, Minecraft.getInstance().font.lineHeight * 2, 0xFFFFFFFF, false);
        });
    }
}
