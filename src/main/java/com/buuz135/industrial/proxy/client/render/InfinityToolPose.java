/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.buuz135.industrial.proxy.client.render;

import com.buuz135.industrial.proxy.client.InfinityDrillClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;

public final class InfinityToolPose {

    public record PoseConfig(float spinDegrees, float vibration, float spinHz, float vibrationHz) {
    }

    private record ItemRenderContext(LivingEntity entity, ItemStack stack, boolean leftHand) {
    }

    private static final Map<Item, PoseConfig> CONFIGS = new IdentityHashMap<>();
    private static final ThreadLocal<ItemRenderContext> CURRENT_ITEM = new ThreadLocal<>();
    private static long poseApplications;
    private static long itemAnimations;

    private InfinityToolPose() {
    }

    public static void register(Item item, PoseConfig config) {
        CONFIGS.put(item, config);
    }

    public static boolean isAnimatedTool(ItemStack stack) {
        return !stack.isEmpty() && CONFIGS.containsKey(stack.getItem());
    }

    public static boolean isThirdPerson(ItemDisplayContext context) {
        return context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    public static float posePitch(float headPitch) {
        return headPitch - Mth.HALF_PI;
    }

    public static float poseYaw(float headYaw, HumanoidArm arm) {
        return headYaw + (arm == HumanoidArm.RIGHT ? -0.1F : 0.1F);
    }

    public static float spinDegrees(float seconds, PoseConfig config) {
        return Mth.sin(seconds * (float) (Math.PI * 2) * config.spinHz()) * config.spinDegrees();
    }

    public static float vibrationOffset(float seconds, PoseConfig config) {
        return Mth.sin(seconds * (float) (Math.PI * 2) * config.vibrationHz()) * config.vibration();
    }

    public static InteractionHand getHeldToolHand(LivingEntity entity) {
        if (isAnimatedTool(entity.getMainHandItem())) return InteractionHand.MAIN_HAND;
        if (isAnimatedTool(entity.getOffhandItem())) return InteractionHand.OFF_HAND;
        return null;
    }

    public static void applyArmPose(HumanoidModel<?> model, LivingEntity entity, float partialTick) {
        if (!(entity instanceof Player player)) return;
        InteractionHand hand = getHeldToolHand(entity);
        if (hand == null) return;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        ModelPart armPart = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        armPart.xRot = posePitch(model.head.xRot);
        armPart.yRot = poseYaw(model.head.yRot, arm);
        armPart.zRot = 0.0F;
        poseApplications++;
    }

    public static void pushItemContext(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand) {
        if (!(entity instanceof Player) || !isThirdPerson(context) || !isAnimatedTool(stack)) {
            CURRENT_ITEM.remove();
            return;
        }
        CURRENT_ITEM.set(new ItemRenderContext(entity, stack, leftHand));
    }

    public static void popItemContext() {
        CURRENT_ITEM.remove();
    }

    public static boolean animateItem(PoseStack poseStack) {
        ItemRenderContext context = CURRENT_ITEM.get();
        if (context == null || !InfinityDrillClientState.isDrilling(context.entity())) return false;
        PoseConfig config = CONFIGS.get(context.stack().getItem());
        if (config == null) return false;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float seconds = (context.entity().tickCount + partialTick) / 20.0F;
        poseStack.translate(0.0F, -0.09375F, -0.0625F);
        poseStack.mulPose(Axis.XP.rotationDegrees(spinDegrees(seconds, config)));
        poseStack.translate(0.0F, 0.09375F, 0.0625F);
        poseStack.translate(vibrationOffset(seconds, config), 0.0F, 0.0F);
        itemAnimations++;
        return true;
    }

    public static long poseApplicationCount() {
        return poseApplications;
    }

    public static long itemAnimationCount() {
        return itemAnimations;
    }
}
