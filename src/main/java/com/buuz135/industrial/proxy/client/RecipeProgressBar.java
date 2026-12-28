package com.buuz135.industrial.proxy.client;

import com.hrznstudio.titanium.client.screen.addon.ProgressBarScreenAddon;
import com.hrznstudio.titanium.client.screen.container.BasicContainerScreen;
import com.hrznstudio.titanium.component.IComponentHarness;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ItemLike;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** A machine's work bar. Left-clicking it opens the machine's recipes when a recipe viewer has any. */
public abstract class RecipeProgressBar<T extends IComponentHarness> extends ProgressBarScreenAddon<T> {

    private final ItemLike machine;

    protected RecipeProgressBar(int posX, int posY, ProgressBarComponent<T> progressBar, ItemLike machine) {
        super(posX, posY, progressBar);
        this.machine = machine;
    }

    protected abstract List<Component> getProgressLines();

    @Override
    public List<Component> getTooltipLines() {
        List<Component> tooltip = new ArrayList<>(getProgressLines());
        if (MachineRecipes.find(machine) != null) {
            tooltip.add(Component.translatable("tooltip.industrialforegoing.show_recipes").withStyle(ChatFormatting.AQUA));
        }
        return tooltip;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT
                || !(Minecraft.getInstance().screen instanceof BasicContainerScreen<?> screen)
                || !isMouseOver(mouseX - screen.getX(), mouseY - screen.getY())) return false;
        Runnable recipes = MachineRecipes.find(machine);
        if (recipes == null) return false;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        recipes.run();
        return true;
    }
}
