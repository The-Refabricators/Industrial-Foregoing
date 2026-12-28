package dev.xhyrom.neoport.neoforge.common.extensions;

import dev.xhyrom.neoport.neoforge.common.EffectCures;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

public interface IPlayerExtension {
    /** Opens a menu whose type was made with {@link IMenuTypeExtension#create}. */
    default void openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (this instanceof ServerPlayer player) IMenuTypeExtension.openMenu(player, menuProvider, extraDataWriter);
    }

    default void removeEffectsCuredBy(EffectCures.EffectCure cure) {
        if (this instanceof LivingEntity living && cure == EffectCures.MILK) {
            living.removeAllEffects();
        }
    }
}
