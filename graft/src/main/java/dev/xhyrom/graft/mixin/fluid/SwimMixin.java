package dev.xhyrom.graft.mixin.fluid;

import dev.xhyrom.graft.fluid.ModdedFluidContact;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.Swim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Swim.class)
public abstract class SwimMixin {
    @ModifyReturnValue(method = "shouldSwim", at = @At("RETURN"))
    private static boolean graft$swimInFluid(boolean shouldSwim, @Local(argsOnly = true) Mob mob) {
        ModdedFluidContact contact = ModdedFluidContact.of(mob);
        return shouldSwim || contact.graft$isInSwimmableFluid() && contact.graft$getFluidHeight() > mob.getFluidJumpThreshold();
    }
}
