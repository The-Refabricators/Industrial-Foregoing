package dev.xhyrom.neoport.mixin.client;

import dev.xhyrom.neoport.neoforge.client.extensions.IGuiGraphicsExtension;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin implements IGuiGraphicsExtension {

    @Override
    public int drawString(Font font, @Nullable String text, float x, float y, int color, boolean dropShadow) {
        if (text == null) return 0;
        GuiGraphics self = (GuiGraphics) (Object) this;
        int width = font.drawInBatch(text, x, y, color, dropShadow, self.pose().last().pose(), self.bufferSource(), Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT, font.isBidirectional());
        self.flush();
        return width;
    }
}
