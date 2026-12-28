package dev.xhyrom.graft.mixin;

import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.entity.player.PlayerInteractEvent;
import dev.xhyrom.graft.event.tick.PlayerTickEvent;
import dev.xhyrom.graft.extension.IMenuTypeExtension;
import dev.xhyrom.graft.extension.IPlayerExtension;
import dev.xhyrom.graft.item.EffectCures;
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
    private Player graft$self() {
        return (Player) (Object) this;
    }

    @Override
    public void openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (this.graft$self() instanceof ServerPlayer player) IMenuTypeExtension.openMenu(player, menuProvider, extraDataWriter);
    }

    @Override
    public void removeEffectsCuredBy(EffectCures.EffectCure cure) {
        if (this.graft$self() instanceof LivingEntity living && cure == EffectCures.MILK) living.removeAllEffects();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void graft$onTick(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(this.graft$self()));
    }

    @Inject(method = "interactOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void graft$onInteract(Entity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        PlayerInteractEvent.EntityInteract event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(this.graft$self(), hand, target));
        if (event.isCanceled()) cir.setReturnValue(event.getCancellationResult());
    }
}
