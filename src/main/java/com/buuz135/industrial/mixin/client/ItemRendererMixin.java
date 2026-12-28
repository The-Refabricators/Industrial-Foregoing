package com.buuz135.industrial.mixin.client;

import com.buuz135.industrial.proxy.client.render.InfinityToolPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"))
    private void industrialforegoing$pushItemContext(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                                      PoseStack poseStack, MultiBufferSource buffers, Level level, int light,
                                                      int overlay, int seed, CallbackInfo ci) {
        InfinityToolPose.pushItemContext(entity, stack, context, leftHand);
    }

    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("RETURN"))
    private void industrialforegoing$popItemContext(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                                     PoseStack poseStack, MultiBufferSource buffers, Level level, int light,
                                                     int overlay, int seed, CallbackInfo ci) {
        InfinityToolPose.popItemContext();
    }

    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0, shift = At.Shift.AFTER))
    private void industrialforegoing$animateHeldTool(ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                                      PoseStack poseStack, MultiBufferSource buffers, int light,
                                                      int overlay, BakedModel model, CallbackInfo ci) {
        InfinityToolPose.animateItem(poseStack);
    }
}
