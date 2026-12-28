package dev.xhyrom.neoport.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;

public final class ClientHooks {
    private ClientHooks() {}

    public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext displayContext, boolean leftHand) {
        model.getTransforms().getTransform(displayContext).apply(leftHand, poseStack);
        return model;
    }
}
