package com.buuz135.industrial.proxy.client.render;

import com.buuz135.industrial.item.infinity.InfinityToolAction;
import com.buuz135.industrial.proxy.client.InfinityToolClientState;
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
import org.joml.Quaternionf;

import java.util.IdentityHashMap;
import java.util.Map;

public final class InfinityToolPose {

    public enum LocalAxis {
        X, Y, Z
    }

    public record ArmPose(float pitch, float yaw, float roll) {
    }

    public record Motion(
            LocalAxis rotationAxis, float rotationDegrees, float rotationHz,
            LocalAxis translationAxis, float translation, float translationHz,
            float chargePullback, float pivotY, float pivotZ
    ) {
        public static Motion none() {
            return new Motion(LocalAxis.X, 0.0F, 0.0F, LocalAxis.X, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    public record PoseConfig(
            InfinityToolAction action,
            ArmPose mainArm,
            ArmPose offhandArm,
            boolean usingOnly,
            boolean attackSwing,
            Motion motion
    ) {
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

    public static PoseConfig getConfig(ItemStack stack) {
        return stack.isEmpty() ? null : CONFIGS.get(stack.getItem());
    }

    public static boolean isAnimatedTool(ItemStack stack) {
        return getConfig(stack) != null;
    }

    public static boolean isThirdPerson(ItemDisplayContext context) {
        return context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    public static float armPitch(float headPitch, ArmPose pose) {
        return headPitch + pose.pitch();
    }

    public static float armYaw(float headYaw, HumanoidArm arm, ArmPose pose) {
        return headYaw + (arm == HumanoidArm.RIGHT ? pose.yaw() : -pose.yaw());
    }

    public static float armRoll(HumanoidArm arm, ArmPose pose) {
        return arm == HumanoidArm.RIGHT ? pose.roll() : -pose.roll();
    }

    public static float rotationDegrees(float seconds, PoseConfig config) {
        Motion motion = config.motion();
        if (motion.rotationDegrees() == 0.0F || motion.rotationHz() == 0.0F) return 0.0F;
        return Mth.sin(seconds * (float) (Math.PI * 2) * motion.rotationHz()) * motion.rotationDegrees();
    }

    public static float translationOffset(float seconds, PoseConfig config) {
        Motion motion = config.motion();
        if (motion.translation() == 0.0F || motion.translationHz() == 0.0F) return 0.0F;
        return Mth.sin(seconds * (float) (Math.PI * 2) * motion.translationHz()) * motion.translation();
    }

    public static float chargePullback(float chargeFraction, PoseConfig config) {
        return Mth.clamp(chargeFraction, 0.0F, 1.0F) * config.motion().chargePullback();
    }

    public static InteractionHand getHeldToolHand(LivingEntity entity) {
        if (isAnimatedTool(entity.getMainHandItem())) return InteractionHand.MAIN_HAND;
        if (isAnimatedTool(entity.getOffhandItem())) return InteractionHand.OFF_HAND;
        return null;
    }

    public static boolean applyArmPose(HumanoidModel<?> model, LivingEntity entity, float partialTick) {
        if (!(entity instanceof Player player)) return false;
        InteractionHand hand = getHeldToolHand(entity);
        if (hand == null) return false;
        ItemStack stack = entity.getItemInHand(hand);
        PoseConfig config = CONFIGS.get(stack.getItem());
        if (config == null) return false;
        if (config.usingOnly() && !(entity.isUsingItem() && entity.getUsedItemHand() == hand)) return false;

        HumanoidArm mainArm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        applyArm(model, mainArm, model.head.xRot, model.head.yRot, config.mainArm(), entity, partialTick, config.attackSwing());
        if (config.offhandArm() != null) {
            applyArm(model, mainArm.getOpposite(), model.head.xRot, model.head.yRot, config.offhandArm(), entity, partialTick, false);
        }
        poseApplications++;
        return true;
    }

    private static void applyArm(HumanoidModel<?> model, HumanoidArm arm, float headPitch, float headYaw,
                                 ArmPose pose, LivingEntity entity, float partialTick, boolean attackSwing) {
        ModelPart armPart = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        armPart.xRot = armPitch(headPitch, pose);
        armPart.yRot = armYaw(headYaw, arm, pose);
        armPart.zRot = armRoll(arm, pose);
        if (attackSwing) {
            float swing = entity.getAttackAnim(partialTick);
            if (swing > 0.0F) {
                float f = Mth.sin(swing * (float) Math.PI);
                armPart.xRot -= f * 1.2F;
                armPart.zRot += -0.4F * f;
            }
        }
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
        if (context == null) return false;
        PoseConfig config = CONFIGS.get(context.stack().getItem());
        if (config == null || !shouldAnimate(context.entity(), context.stack(), config)) return false;

        Motion motion = config.motion();
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float seconds = (context.entity().tickCount + partialTick) / 20.0F;
        if (motion.rotationDegrees() != 0.0F && motion.rotationHz() != 0.0F) {
            poseStack.translate(0.0F, motion.pivotY(), motion.pivotZ());
            poseStack.mulPose(rotation(motion.rotationAxis(), rotationDegrees(seconds, config)));
            poseStack.translate(0.0F, -motion.pivotY(), -motion.pivotZ());
        }
        if (motion.translation() != 0.0F && motion.translationHz() != 0.0F) {
            applyTranslation(poseStack, motion.translationAxis(), translationOffset(seconds, config));
        }
        if (motion.chargePullback() != 0.0F && context.entity().isUsingItem()) {
            float charge = Mth.clamp(context.entity().getTicksUsingItem() / 20.0F, 0.0F, 1.0F);
            applyTranslation(poseStack, LocalAxis.X, -chargePullback(charge, config));
        }
        itemAnimations++;
        return true;
    }

    private static boolean shouldAnimate(LivingEntity entity, ItemStack stack, PoseConfig config) {
        if (config.usingOnly()) {
            return entity.isUsingItem() && entity.getUseItem().getItem() == stack.getItem();
        }
        return InfinityToolClientState.isActive(entity, config.action());
    }

    private static Quaternionf rotation(LocalAxis axis, float degrees) {
        return switch (axis) {
            case X -> Axis.XP.rotationDegrees(degrees);
            case Y -> Axis.YP.rotationDegrees(degrees);
            case Z -> Axis.ZP.rotationDegrees(degrees);
        };
    }

    private static void applyTranslation(PoseStack poseStack, LocalAxis axis, float amount) {
        switch (axis) {
            case X -> poseStack.translate(amount, 0.0F, 0.0F);
            case Y -> poseStack.translate(0.0F, amount, 0.0F);
            case Z -> poseStack.translate(0.0F, 0.0F, amount);
        }
    }

    public static long poseApplicationCount() {
        return poseApplications;
    }

    public static long itemAnimationCount() {
        return itemAnimations;
    }
}
