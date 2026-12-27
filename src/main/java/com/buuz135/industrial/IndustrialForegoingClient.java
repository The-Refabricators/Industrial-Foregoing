package com.buuz135.industrial;

import com.buuz135.industrial.proxy.client.IndustrialForegoingModels;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class IndustrialForegoingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(new IndustrialForegoingModels());
        if (Boolean.getBoolean("industrialforegoing.smoke.openGui")) {
            registerSmokeGuiOpener();
        }
    }

    /** Development smoke-test hook: opens the nearest machine menu once the player has joined a world. */
    private static void registerSmokeGuiOpener() {
        int[] state = {0};
        int[] waitTicks = {0};
        int[] optionalCheckTicks = {0};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (state[0] == 3 || client.player == null || client.level == null) return;
            if (state[0] == 2) {
                // Give recipe viewers and Patchouli a moment to finish their reload after joining.
                if (++optionalCheckTicks[0] >= 60) {
                    com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.runBase();
                    com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.run();
                    state[0] = 3;
                }
                return;
            }
            if (state[0] == 1) {
                waitTicks[0]++;
                if (client.screen != null) {
                    IndustrialForegoing.LOGGER.info("Smoke GUI screen opened: {}", client.screen.getClass().getName());
                    state[0] = 2;
                } else if (waitTicks[0] > 60) {
                    IndustrialForegoing.LOGGER.info("Smoke GUI screen did not open");
                    state[0] = 2;
                }
                return;
            }
            if (client.player.tickCount < 40) return;
            BlockPos origin = client.player.blockPosition();
            BlockPos nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -3, -4), origin.offset(4, 3, 4))) {
                if (client.level.getBlockEntity(pos) != null && "industrialforegoing".equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(pos).getBlock()).getNamespace())) {
                    double distance = client.player.position().distanceToSqr(Vec3.atCenterOf(pos));
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = pos.immutable();
                    }
                }
            }
            if (nearest != null && nearestDistance <= 16.0) {
                net.minecraft.world.InteractionResult result = client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(nearest), Direction.UP, nearest, false));
                IndustrialForegoing.LOGGER.info("Smoke GUI request at {} -> {}", nearest, result);
                state[0] = 1;
            }
        });
    }

}
