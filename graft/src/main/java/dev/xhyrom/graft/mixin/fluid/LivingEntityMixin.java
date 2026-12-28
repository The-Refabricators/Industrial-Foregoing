package dev.xhyrom.graft.mixin.fluid;

import dev.xhyrom.graft.fluid.ModdedFluidContact;
import dev.xhyrom.graft.fluid.FluidType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    private LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @ModifyExpressionValue(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z", ordinal = 0))
    private boolean graft$travelInFluid(boolean inWater) {
        return inWater || ModdedFluidContact.of(this).graft$getFluid() != null && ModdedFluidContact.typeOf(this.level().getFluidState(this.blockPosition())) != null;
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"), slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=jump"), to = @At(value = "CONSTANT", args = "stringValue=travel")))
    private boolean graft$jumpInFluid(boolean inWater) {
        return inWater || !this.isInLava() && ModdedFluidContact.of(this).graft$getFluid() != null;
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D", ordinal = 1))
    private double graft$jumpFluidHeight(double height) {
        return Math.max(height, ModdedFluidContact.of(this).graft$getFluidHeight());
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean graft$drownInFluid(boolean inWater) {
        return inWater || this.graft$isDrowning();
    }

    /** Only water can be breathed by water mobs, just like on NeoForge. */
    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBreatheUnderwater()Z"))
    private boolean graft$breatheUnderFluid(boolean canBreathe) {
        return canBreathe && !this.graft$isDrowning();
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;dismountsUnderwater()Z"))
    private boolean graft$keepRidingUnderFluid(boolean dismounts) {
        return dismounts && !this.graft$isDrowning();
    }

    @Unique
    private boolean graft$isDrowning() {
        FluidType type = ModdedFluidContact.of(this).graft$getEyeFluid();
        return type != null && type.canDrownIn((LivingEntity) (Object) this);
    }
}
