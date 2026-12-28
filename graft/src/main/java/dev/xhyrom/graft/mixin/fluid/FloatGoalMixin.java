package dev.xhyrom.graft.mixin.fluid;

import dev.xhyrom.graft.fluid.ModdedFluidContact;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FloatGoal.class)
public abstract class FloatGoalMixin {
    @Shadow
    @Final
    private Mob mob;

    @ModifyReturnValue(method = "canUse", at = @At("RETURN"))
    private boolean graft$floatInFluid(boolean canUse) {
        ModdedFluidContact contact = ModdedFluidContact.of(this.mob);
        return canUse || contact.graft$isInSwimmableFluid() && contact.graft$getFluidHeight() > this.mob.getFluidJumpThreshold();
    }
}
