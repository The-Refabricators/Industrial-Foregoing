package com.buuz135.industrial;

import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.proxy.client.InfinityDrillClientState;
import com.buuz135.industrial.proxy.client.IndustrialForegoingModels;
import com.buuz135.industrial.proxy.client.render.InfinityToolPose;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class IndustrialForegoingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(new IndustrialForegoingModels());
        if (Boolean.getBoolean("industrialforegoing.smoke.openGui")) {
            registerSmokeGuiOpener();
        } else if (System.getProperty("industrialforegoing.smoke.drillHold") != null) {
            registerDrillHoldSmoke(System.getProperty("industrialforegoing.smoke.drillHold"));
        }
    }

    /** Development smoke-test hook: opens the nearest machine menu once the player has joined a world. */
    private static void registerSmokeGuiOpener() {
        boolean drillSmoke = Boolean.getBoolean("industrialforegoing.smoke.drill");
        int[] state = {0};
        int[] waitTicks = {0};
        int[] optionalCheckTicks = {0};
        int[] drillPhaseStart = {0};
        long[] poseBase = {0};
        long[] animBase = {0};
        boolean[] poseIdle = {false};
        boolean[] idleStable = {false};
        ItemStack[] savedItem = {ItemStack.EMPTY};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (state[0] == 3 || client.player == null || client.level == null) return;
            if (state[0] == 10) {
                if (client.player.tickCount - drillPhaseStart[0] < 10) return;
                long poses = InfinityToolPose.poseApplicationCount();
                long animations = InfinityToolPose.itemAnimationCount();
                poseIdle[0] = poses > poseBase[0];
                idleStable[0] = animations == animBase[0];
                poseBase[0] = poses;
                animBase[0] = animations;
                InfinityDrillClientState.setSmokeForceDrilling(true);
                drillPhaseStart[0] = client.player.tickCount;
                state[0] = 11;
                return;
            }
            if (state[0] == 11) {
                if (client.player.tickCount - drillPhaseStart[0] < 10) return;
                boolean poseActive = InfinityToolPose.poseApplicationCount() > poseBase[0];
                boolean animated = InfinityToolPose.itemAnimationCount() > animBase[0];
                boolean thirdPerson = client.options.getCameraType() == CameraType.THIRD_PERSON_BACK;
                IndustrialForegoing.LOGGER.info("Smoke drill render check: pose={} animation={} idleStable={} thirdPerson={}",
                        poseIdle[0] && poseActive, animated, idleStable[0], thirdPerson);
                InfinityDrillClientState.setSmokeForceDrilling(false);
                client.options.setCameraType(CameraType.FIRST_PERSON);
                client.player.getInventory().setItem(client.player.getInventory().selected, savedItem[0]);
                state[0] = 12;
                return;
            }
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
            if (state[0] == 0 && client.player.tickCount >= 40 && drillSmoke) {
                savedItem[0] = client.player.getMainHandItem().copy();
                client.player.getInventory().setItem(client.player.getInventory().selected, new ItemStack(ModuleTool.INFINITY_DRILL.get()));
                client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                poseBase[0] = InfinityToolPose.poseApplicationCount();
                animBase[0] = InfinityToolPose.itemAnimationCount();
                drillPhaseStart[0] = client.player.tickCount;
                state[0] = 10;
                return;
            }
            if (state[0] != 0 && state[0] != 12) return;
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

    private static void registerDrillHoldSmoke(String mode) {
        boolean active = "active".equals(mode);
        boolean[] started = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (started[0] || client.player == null || client.level == null || client.player.tickCount < 40) return;
            started[0] = true;
            client.player.getInventory().setItem(client.player.getInventory().selected, new ItemStack(ModuleTool.INFINITY_DRILL.get()));
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            InfinityDrillClientState.setSmokeForceDrilling(active);
        });
    }

}
