package dev.xhyrom.graft.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.xhyrom.graft.capability.EntityCapability;
import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.entity.EntityMountEvent;
import dev.xhyrom.graft.event.tick.EntityTickEvent;
import dev.xhyrom.graft.extension.IEntityExtension;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
    private static final String graft$DATA_KEY = "NeoForgeData";

    @Unique
    private CompoundTag graft$persistentData;

    private Entity graft$self() {
        return (Entity) (Object) this;
    }

    @Override
    public @Nullable <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
        return capability.getCapability(this.graft$self(), context);
    }

    @Override
    public @Nullable <T> T getCapability(EntityCapability<T, Void> capability) {
        return capability.getCapability(this.graft$self(), null);
    }

    @Override
    public CompoundTag getPersistentData() {
        if (this.graft$persistentData == null) this.graft$persistentData = new CompoundTag();
        return this.graft$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void graft$saveData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (this.graft$persistentData != null && !this.graft$persistentData.isEmpty()) {
            tag.put(graft$DATA_KEY, this.graft$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void graft$loadData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(graft$DATA_KEY, Tag.TAG_COMPOUND)) this.graft$persistentData = tag.getCompound(graft$DATA_KEY);
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;vehicle:Lnet/minecraft/world/entity/Entity;", ordinal = 0), cancellable = true)
    private void graft$onMount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (NeoForge.EVENT_BUS.post(new EntityMountEvent(this.graft$self(), vehicle)).isCanceled()) cir.setReturnValue(false);
    }

    @WrapWithCondition(method = "rideTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private boolean graft$onPassengerTick(Entity entity) {
        return !NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled();
    }
}
