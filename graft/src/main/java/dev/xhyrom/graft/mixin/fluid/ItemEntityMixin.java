package dev.xhyrom.graft.mixin.fluid;

import dev.xhyrom.graft.fluid.ModdedFluidContact;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;isInWater()Z", ordinal = 0))
    private boolean graft$floatInFluid(boolean inWater) {
        return inWater || ModdedFluidContact.of((ItemEntity) (Object) this).graft$getFluid() != null;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D", ordinal = 0))
    private double graft$fluidHeight(double height) {
        return Math.max(height, ModdedFluidContact.of((ItemEntity) (Object) this).graft$getFluidHeight());
    }
}
