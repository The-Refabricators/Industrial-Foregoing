package dev.xhyrom.graft.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.tick.EntityTickEvent;
import dev.xhyrom.graft.util.DropCapture;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @WrapWithCondition(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private boolean graft$onEntityTick(Entity entity) {
        return !NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled();
    }

    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void graft$captureDrop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        List<ItemEntity> captured = DropCapture.current();
        if (captured == null || !(entity instanceof ItemEntity item)) return;
        captured.add(item);
        cir.setReturnValue(true);
    }
}
