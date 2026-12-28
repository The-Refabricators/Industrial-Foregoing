package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.entity.living.LivingDeathEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    /** The method doesn't call the one in LivingEntity. */
    @Inject(method = "die", at = @At("HEAD"))
    private void graft$onDeath(DamageSource source, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new LivingDeathEvent((ServerPlayer) (Object) this, source));
    }
}
