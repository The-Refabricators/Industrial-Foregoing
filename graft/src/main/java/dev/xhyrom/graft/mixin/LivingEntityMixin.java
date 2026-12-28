package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.entity.living.LivingDeathEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
    private void graft$onSwing(InteractionHand hand, boolean updateSelf, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack stack = self.getItemInHand(hand);
        if (!stack.isEmpty() && stack.getItem().onEntitySwing(stack, self)) ci.cancel();
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void graft$onDeath(DamageSource source, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new LivingDeathEvent((LivingEntity) (Object) this, source));
    }
}
