package com.buuz135.industrial.proxy.client.event;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import dev.xhyrom.graft.event.SubscribeEvent;
import dev.xhyrom.graft.client.event.ClientTickEvent;
import com.buuz135.industrial.item.infinity.OneThreeFiveHandler;
import com.buuz135.industrial.proxy.client.particle.ParticleVex;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

import static com.buuz135.industrial.item.infinity.OneThreeFiveHandler.SPECIAL;
import static com.buuz135.industrial.item.infinity.OneThreeFiveHandler.SPECIAL_ENTITIES;

public class OneThreeFiveClientHandler {
    private static final Map<java.util.UUID, Boolean> SPECIAL_UUID_CACHE = new WeakHashMap<>();

    @Environment(EnvType.CLIENT)
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.level() != null && !Minecraft.getInstance().isPaused() && Minecraft.getInstance().player.level().getGameTime() % 5 == 0) {
            BlockPos pos = new BlockPos(Minecraft.getInstance().player.blockPosition().getX(), Minecraft.getInstance().player.blockPosition().getY(), Minecraft.getInstance().player.blockPosition().getZ());
            AABB area = new AABB(pos.offset(32, 32, 32).getCenter(), pos.offset(-32, -32, -32).getCenter());
            Minecraft.getInstance().player.level().getEntitiesOfClass(LivingEntity.class, area,
                            entity -> isSpecialEntity(entity) || (entity instanceof Player && SPECIAL_ENTITIES.containsKey(entity.getUUID()))).
                    forEach(living -> Minecraft.getInstance().particleEngine.add(new ParticleVex(living)));
        }
        SPECIAL_ENTITIES.entrySet().removeIf(entry -> System.currentTimeMillis() >= entry.getValue() + 1000);
    }

    private static boolean isSpecialEntity(LivingEntity entity) {
        return SPECIAL_UUID_CACHE.computeIfAbsent(entity.getUUID(), uuid -> uuid.toString().contains(SPECIAL));
    }

}
