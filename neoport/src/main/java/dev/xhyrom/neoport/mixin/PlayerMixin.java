package dev.xhyrom.neoport.mixin;

import dev.xhyrom.neoport.neoforge.common.NeoForge;
import dev.xhyrom.neoport.neoforge.common.EffectCures;
import dev.xhyrom.neoport.neoforge.common.extensions.IMenuTypeExtension;
import dev.xhyrom.neoport.neoforge.common.extensions.IPlayerExtension;
import dev.xhyrom.neoport.neoforge.event.entity.player.PlayerInteractEvent;
import dev.xhyrom.neoport.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(Player.class)
public abstract class PlayerMixin implements IPlayerExtension {
    @Override
    public void openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if ((Object) this instanceof ServerPlayer player) IMenuTypeExtension.openMenu(player, menuProvider, extraDataWriter);
    }

    @Override
    public void removeEffectsCuredBy(EffectCures.EffectCure cure) {
        if ((Object) this instanceof LivingEntity living && cure == EffectCures.MILK) {
            living.removeAllEffects();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void neoport$onTick(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post((Player) (Object) this));
    }

    @Inject(method = "interactOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void neoport$onInteract(Entity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        PlayerInteractEvent.EntityInteract event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract((Player) (Object) this, hand, target));
        if (event.isCanceled()) cir.setReturnValue(event.getCancellationResult());
    }
}
