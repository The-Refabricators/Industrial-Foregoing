package dev.xhyrom.graft.mixin.fluid;

import dev.xhyrom.graft.fluid.FluidContact;
import dev.xhyrom.graft.fluid.ModdedFluidContact;
import dev.xhyrom.graft.fluid.FluidType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements ModdedFluidContact {
    @Shadow
    public float fallDistance;
    @Shadow
    private BlockPos blockPosition;

    @Unique
    private FluidType graft$fluid;
    @Unique
    private double graft$fluidHeight;
    @Unique
    private FluidType graft$eyeFluid;
    @Unique
    private BlockPos.MutableBlockPos graft$position;

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract AABB getBoundingBox();

    @Shadow
    public abstract boolean touchingUnloadedChunk();

    @Shadow
    public abstract boolean isPushedByFluid();

    @Shadow
    public abstract Vec3 getDeltaMovement();

    @Shadow
    public abstract void setDeltaMovement(Vec3 movement);

    @Shadow
    public abstract Entity getVehicle();

    @Shadow
    public abstract void clearFire();

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getZ();

    @Shadow
    public abstract double getEyeY();

    @Override
    public FluidType graft$getFluid() {
        return this.graft$fluid;
    }

    @Override
    public double graft$getFluidHeight() {
        return this.graft$fluidHeight;
    }

    @Override
    public FluidType graft$getEyeFluid() {
        return this.graft$eyeFluid;
    }

    @ModifyReturnValue(method = "updateInWaterStateAndDoFluidPushing", at = @At("RETURN"))
    private boolean graft$updateFluid(boolean inFluid) {
        this.graft$fluid = null;
        this.graft$fluidHeight = 0;
        if (this.touchingUnloadedChunk()) return inFluid;

        Map<FluidType, FluidContact> contacts = this.graft$findFluids();
        if (contacts == null) return inFluid;

        Entity self = (Entity) (Object) this;
        float fallDistanceModifier = 1;
        boolean extinguished = false;
        for (Map.Entry<FluidType, FluidContact> entry : contacts.entrySet()) {
            FluidType type = entry.getKey();
            FluidContact contact = entry.getValue();
            this.graft$push(type, contact);
            fallDistanceModifier = Math.min(fallDistanceModifier, type.getFallDistanceModifier(self));
            extinguished |= type.canExtinguish(self);
            if (this.graft$fluid == null || contact.height > this.graft$fluidHeight) {
                this.graft$fluid = type;
                this.graft$fluidHeight = contact.height;
            }
        }
        if (!(this.getVehicle() instanceof Boat)) {
            this.fallDistance *= fallDistanceModifier;
            if (extinguished) this.clearFire();
        }
        return true;
    }

    @Unique
    private Map<FluidType, FluidContact> graft$findFluids() {
        AABB box = this.getBoundingBox().deflate(0.001);
        int maxX = Mth.ceil(box.maxX);
        int maxY = Mth.ceil(box.maxY);
        int maxZ = Mth.ceil(box.maxZ);
        Map<FluidType, FluidContact> contacts = null;
        BlockPos.MutableBlockPos pos = this.graft$position;
        if (pos == null) pos = this.graft$position = new BlockPos.MutableBlockPos();
        Level level = this.level();
        Entity self = (Entity) (Object) this;
        boolean pushed = this.isPushedByFluid();
        for (int x = Mth.floor(box.minX); x < maxX; x++) {
            for (int y = Mth.floor(box.minY); y < maxY; y++) {
                for (int z = Mth.floor(box.minZ); z < maxZ; z++) {
                    FluidState state = level.getFluidState(pos.set(x, y, z));
                    FluidType type = ModdedFluidContact.typeOf(state);
                    if (type == null) continue;
                    double surface = y + state.getHeight(level, pos);
                    if (surface < box.minY) continue;

                    if (contacts == null) contacts = new Object2ObjectArrayMap<>();
                    FluidContact contact = contacts.computeIfAbsent(type, unused -> new FluidContact());
                    contact.height = Math.max(surface - box.minY, contact.height);
                    if (pushed && type.canPushEntity(self)) {
                        Vec3 flow = state.getFlow(level, pos);
                        contact.flow = contact.flow.add(contact.height < 0.4 ? flow.scale(contact.height) : flow);
                        contact.blocks++;
                    }
                }
            }
        }
        return contacts;
    }

    @Unique
    private void graft$push(FluidType type, FluidContact contact) {
        Vec3 flow = contact.flow;
        if (flow.length() <= 0) return;
        flow = flow.scale(1.0 / contact.blocks);
        if (!((Object) this instanceof Player)) flow = flow.normalize();
        flow = flow.scale(type.motionScale((Entity) (Object) this));
        Vec3 movement = this.getDeltaMovement();
        if (Math.abs(movement.x) < 0.003 && Math.abs(movement.z) < 0.003 && flow.length() < 0.0045) {
            flow = flow.normalize().scale(0.0045);
        }
        this.setDeltaMovement(movement.add(flow));
    }

    @Inject(method = "updateFluidOnEyes", at = @At("TAIL"))
    private void graft$updateEyeFluid(CallbackInfo ci) {
        this.graft$eyeFluid = null;
        double eyeY = this.getEyeY();
        if (this.getVehicle() instanceof Boat boat && !boat.isUnderWater() && boat.getBoundingBox().maxY >= eyeY && boat.getBoundingBox().minY <= eyeY) return;
        BlockPos.MutableBlockPos pos = this.graft$position;
        if (pos == null) pos = this.graft$position = new BlockPos.MutableBlockPos();
        pos.set(Mth.floor(this.getX()), Mth.floor(eyeY), Mth.floor(this.getZ()));
        Level level = this.level();
        FluidState state = level.getFluidState(pos);
        FluidType type = ModdedFluidContact.typeOf(state);
        if (type != null && pos.getY() + state.getHeight(level, pos) > eyeY) this.graft$eyeFluid = type;
    }

    @ModifyExpressionValue(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInWater()Z"))
    private boolean graft$keepSwimming(boolean inWater) {
        return inWater || this.graft$isInSwimmableFluid();
    }

    @ModifyExpressionValue(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isUnderWater()Z"))
    private boolean graft$startSwimming(boolean underWater) {
        return underWater || this.graft$areEyesInSwimmableFluid();
    }

    @ModifyExpressionValue(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean graft$swimInFluid(boolean isWater) {
        if (isWater) return true;
        FluidType type = ModdedFluidContact.typeOf(this.level().getFluidState(this.blockPosition));
        return type != null && type.canSwim((Entity) (Object) this);
    }

    @ModifyExpressionValue(method = "canSpawnSprintParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInWater()Z"))
    private boolean graft$noSprintParticles(boolean inWater) {
        return inWater || this.graft$fluid != null;
    }

    @ModifyExpressionValue(method = "isVisuallyCrawling", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInWater()Z"))
    private boolean graft$swimInsteadOfCrawl(boolean inWater) {
        return inWater || this.graft$isInSwimmableFluid();
    }
}
