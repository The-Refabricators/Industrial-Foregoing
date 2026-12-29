package com.buuz135.industrial;

import com.buuz135.industrial.item.infinity.InfinityToolAction;
import com.buuz135.industrial.module.ModuleTool;
import com.buuz135.industrial.proxy.client.InfinityToolClientState;
import com.buuz135.industrial.proxy.client.IndustrialForegoingModels;
import com.buuz135.industrial.proxy.client.LaserLensTooltip;
import com.buuz135.industrial.proxy.client.render.InfinityToolPose;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class IndustrialForegoingClient implements ClientModInitializer {

    private static final Item[] SMOKE_TOOLS = {
            ModuleTool.INFINITY_DRILL.get(),
            ModuleTool.INFINITY_SAW.get(),
            ModuleTool.INFINITY_HAMMER.get(),
            ModuleTool.INFINITY_LAUNCHER.get()
    };
    private static final String[] SMOKE_TOOL_NAMES = {"drill", "saw", "hammer", "launcher"};
    private static final InfinityToolAction[] SMOKE_TOOL_ACTIONS = {
            InfinityToolAction.DRILL,
            InfinityToolAction.SAW,
            InfinityToolAction.HAMMER,
            InfinityToolAction.NONE
    };

    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(new IndustrialForegoingModels());
        LaserLensTooltip.register();
        if (Boolean.getBoolean("industrialforegoing.smoke.openGui")) {
            registerSmokeGuiOpener();
        } else if (System.getProperty("industrialforegoing.smoke.toolHold") != null) {
            registerToolHoldSmoke(System.getProperty("industrialforegoing.smoke.toolHold"));
        }
    }

    /** Development smoke-test hook: opens the nearest machine menu once the player has joined a world. */
    private static void registerSmokeGuiOpener() {
        boolean toolPoseSmoke = Boolean.getBoolean("industrialforegoing.smoke.toolPose");
        int[] state = {0};
        int[] waitTicks = {0};
        int[] optionalCheckTicks = {0};
        int[] phaseStart = {0};
        int[] toolIndex = {0};
        long[] poseBase = {0};
        long[] animBase = {0};
        boolean[] idleResults = new boolean[SMOKE_TOOLS.length];
        boolean[] activeResults = new boolean[SMOKE_TOOLS.length];
        ItemStack[] savedItem = {ItemStack.EMPTY};
        String[] jadeFirstSample = {""};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (state[0] == 3 || client.player == null || client.level == null) return;
            if (state[0] == 10) {
                if (client.player.tickCount - phaseStart[0] < 10) return;
                long poses = InfinityToolPose.poseApplicationCount();
                long animations = InfinityToolPose.itemAnimationCount();
                int index = toolIndex[0];
                boolean usingOnly = index == 3;
                boolean idlePoseOk = usingOnly ? poses == poseBase[0] : poses > poseBase[0];
                boolean idleStable = animations == animBase[0];
                idleResults[index] = idlePoseOk && idleStable;
                poseBase[0] = poses;
                animBase[0] = animations;
                if (usingOnly) {
                    client.player.startUsingItem(InteractionHand.MAIN_HAND);
                } else {
                    InfinityToolClientState.setSmokeForceAction(SMOKE_TOOL_ACTIONS[index]);
                }
                phaseStart[0] = client.player.tickCount;
                state[0] = 11;
                return;
            }
            if (state[0] == 11) {
                if (client.player.tickCount - phaseStart[0] < 10) return;
                int index = toolIndex[0];
                boolean poseActive = InfinityToolPose.poseApplicationCount() > poseBase[0];
                boolean animated = InfinityToolPose.itemAnimationCount() > animBase[0];
                activeResults[index] = poseActive && animated;
                if (index == 3) {
                    client.player.stopUsingItem();
                } else {
                    InfinityToolClientState.setSmokeForceAction(InfinityToolAction.NONE);
                }
                if (index + 1 < SMOKE_TOOLS.length) {
                    toolIndex[0] = index + 1;
                    client.player.getInventory().setItem(client.player.getInventory().selected, new ItemStack(SMOKE_TOOLS[index + 1]));
                    poseBase[0] = InfinityToolPose.poseApplicationCount();
                    animBase[0] = InfinityToolPose.itemAnimationCount();
                    phaseStart[0] = client.player.tickCount;
                    state[0] = 10;
                    return;
                }
                boolean idleStable = true;
                boolean poseOk = true;
                boolean animationOk = true;
                for (int i = 0; i < SMOKE_TOOLS.length; i++) {
                    idleStable &= idleResults[i];
                    poseOk &= activeResults[i] && (i == 3 || idleResults[i]);
                    animationOk &= activeResults[i];
                }
                boolean thirdPerson = client.options.getCameraType() == CameraType.THIRD_PERSON_BACK;
                StringBuilder tools = new StringBuilder();
                for (int i = 0; i < SMOKE_TOOLS.length; i++) {
                    if (i > 0) tools.append(',');
                    tools.append(SMOKE_TOOL_NAMES[i]).append('=').append(activeResults[i] && idleResults[i]);
                }
                IndustrialForegoing.LOGGER.info("Smoke tool render check: pose={} animation={} idleStable={} thirdPerson={} tools={}",
                        poseOk, animationOk, idleStable, thirdPerson, tools);
                InfinityToolClientState.setSmokeForceAction(InfinityToolAction.NONE);
                client.options.setCameraType(CameraType.FIRST_PERSON);
                client.player.getInventory().setItem(client.player.getInventory().selected, savedItem[0]);
                phaseStart[0] = client.player.tickCount;
                state[0] = 13;
                return;
            }
            if (state[0] == 13 || state[0] == 14) {
                BlockPos target = findNearestMachine(client);
                if (target == null || !net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jade")) {
                    state[0] = 12;
                    return;
                }
                client.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(target));
                int elapsed = client.player.tickCount - phaseStart[0];
                if (state[0] == 13 && elapsed >= 15) {
                    jadeFirstSample[0] = com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.liveJadeTooltip();
                    phaseStart[0] = client.player.tickCount;
                    state[0] = 14;
                } else if (state[0] == 14 && elapsed >= 15) {
                    String second = com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.liveJadeTooltip();
                    boolean updated = !jadeFirstSample[0].isEmpty() && !second.isEmpty() && !jadeFirstSample[0].equals(second);
                    boolean hasProgress = second.contains("Progress:");
                    boolean noDuplicateEnergy = !second.contains("Energy:");
                    IndustrialForegoing.LOGGER.info("Smoke Jade live check: updated={} hasProgress={} noDuplicateEnergy={} first=[{}] second=[{}]",
                            updated, hasProgress, noDuplicateEnergy, jadeFirstSample[0], second);
                    net.minecraft.client.Screenshot.grab(client.gameDirectory, "client-smoke-jade.png", client.getMainRenderTarget(),
                            message -> IndustrialForegoing.LOGGER.info("Smoke jade screenshot: {}", message.getString()));
                    state[0] = 12;
                }
                return;
            }
            if (state[0] == 2) {
                // Give recipe viewers and Patchouli a moment to finish their reload after joining.
                if (++optionalCheckTicks[0] >= 60) {
                    com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.runBase();
                    com.buuz135.industrial.proxy.client.smoke.SmokeOptionalChecks.run();
                    if (toolPoseSmoke) {
                        com.buuz135.industrial.proxy.client.smoke.SmokeRecipeChecks.hoverWorkBar();
                        phaseStart[0] = client.player.tickCount;
                        state[0] = 4;
                    } else {
                        state[0] = 3;
                    }
                }
                return;
            }
            if (state[0] == 4 || state[0] == 5) {
                // Wait for the tooltip to render before each screenshot.
                if (client.player.tickCount - phaseStart[0] < 10) return;
                boolean lens = state[0] == 5;
                net.minecraft.client.Screenshot.grab(client.gameDirectory, lens ? "client-smoke-lens.png" : "client-smoke.png", client.getMainRenderTarget(),
                        message -> IndustrialForegoing.LOGGER.info("Smoke {}screenshot: {}", lens ? "lens " : "", message.getString()));
                if (!lens) com.buuz135.industrial.proxy.client.smoke.SmokeRecipeChecks.hoverLens();
                phaseStart[0] = client.player.tickCount;
                state[0] = lens ? 3 : 5;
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
            if (state[0] == 0 && client.player.tickCount >= 40 && toolPoseSmoke) {
                savedItem[0] = client.player.getMainHandItem().copy();
                client.player.getInventory().setItem(client.player.getInventory().selected, new ItemStack(SMOKE_TOOLS[0]));
                client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                poseBase[0] = InfinityToolPose.poseApplicationCount();
                animBase[0] = InfinityToolPose.itemAnimationCount();
                phaseStart[0] = client.player.tickCount;
                toolIndex[0] = 0;
                state[0] = 10;
                return;
            }
            if (state[0] != 0 && state[0] != 12) return;
            if (client.player.tickCount < 40) return;
            BlockPos nearest = findNearestMachine(client);
            if (nearest != null) {
                net.minecraft.world.InteractionResult result = client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(nearest), Direction.UP, nearest, false));
                IndustrialForegoing.LOGGER.info("Smoke GUI request at {} -> {}", nearest, result);
                state[0] = 1;
            }
        });
    }

    private static BlockPos findNearestMachine(net.minecraft.client.Minecraft client) {
        BlockPos origin = client.player.blockPosition();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -3, -4), origin.offset(4, 3, 4))) {
            if (client.level.getBlockEntity(pos) != null && "industrialforegoing".equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(pos).getBlock()).getNamespace())) {
                double distance = client.player.position().distanceToSqr(Vec3.atCenterOf(pos));
                if (distance <= 16.0 && distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = pos.immutable();
                }
            }
        }
        return nearest;
    }

    private static void registerToolHoldSmoke(String spec) {
        String[] parts = spec.split(":", 2);
        String toolName = parts[0];
        boolean active = parts.length > 1 && "active".equals(parts[1]);
        int index = -1;
        for (int i = 0; i < SMOKE_TOOL_NAMES.length; i++) {
            if (SMOKE_TOOL_NAMES[i].equals(toolName)) index = i;
        }
        if (index < 0) return;
        int selected = index;
        int[] phase = {0};
        int[] phaseStart = {0};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null || client.player.tickCount < 40) return;
            if (phase[0] == 0) {
                phase[0] = 1;
                phaseStart[0] = client.player.tickCount;
                client.player.getInventory().setItem(client.player.getInventory().selected, new ItemStack(SMOKE_TOOLS[selected]));
                client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                return;
            }
            if (phase[0] == 1 && client.player.tickCount - phaseStart[0] >= 5) {
                phase[0] = 2;
                if (selected != 3) {
                    InfinityToolClientState.setSmokeForceAction(active ? SMOKE_TOOL_ACTIONS[selected] : InfinityToolAction.NONE);
                }
            }
            if (phase[0] == 2 && selected == 3 && active && !client.player.isUsingItem()) {
                client.player.startUsingItem(InteractionHand.MAIN_HAND);
            }
        });
    }
}
