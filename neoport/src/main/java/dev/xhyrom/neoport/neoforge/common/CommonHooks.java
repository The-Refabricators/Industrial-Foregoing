package dev.xhyrom.neoport.neoforge.common;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Collection;

public final class CommonHooks {
    private CommonHooks() {}

    public static InteractionResult onPlaceItemIntoWorld(UseOnContext context) {
        return context.getItemInHand().useOn(context);
    }

    public static void onLivingDrops(Entity entity, DamageSource source, Collection<ItemEntity> drops, boolean recentlyHit) {
    }
}
