package dev.xhyrom.graft.client;

import dev.xhyrom.graft.client.event.ClientTickEvent;
import dev.xhyrom.graft.client.event.EntityRenderersEvent;
import dev.xhyrom.graft.client.event.RegisterKeyMappingsEvent;
import dev.xhyrom.graft.client.event.RegisterMenuScreensEvent;
import dev.xhyrom.graft.client.event.RenderHighlightEvent;
import dev.xhyrom.graft.client.extension.ClientExtensionsManager;
import dev.xhyrom.graft.client.extension.IClientFluidTypeExtensions;
import dev.xhyrom.graft.client.extension.RegisterClientExtensionsEvent;
import dev.xhyrom.graft.core.ServerLifecycleHooks;
import dev.xhyrom.graft.core.loader.FabricModLoading;
import dev.xhyrom.graft.event.NeoForge;
import dev.xhyrom.graft.event.entity.player.ItemTooltipEvent;
import dev.xhyrom.graft.event.lifecycle.FMLClientSetupEvent;
import dev.xhyrom.graft.event.tick.LevelTickEvent;
import dev.xhyrom.graft.registry.NeoForgeMod;
import dev.xhyrom.graft.registry.NeoForgeRegistries;
import dev.xhyrom.graft.util.LogicalSidedProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import dev.xhyrom.graft.event.BlockEntityLoadQueue;

public class GraftClient implements ClientModInitializer {
    private static final BlockEntityLoadQueue LOADED_BLOCK_ENTITIES = new BlockEntityLoadQueue();

    @Override
    public void onInitializeClient() {
        GraftModels.register();
        LogicalSidedProvider.setClient(Minecraft::getInstance);
        LogicalSidedProvider.setServer(ServerLifecycleHooks::getCurrentServer);
        FabricModLoading.commonSetup();

        FabricModLoading.postToMods(new FMLClientSetupEvent());
        FabricModLoading.postToMods(new RegisterMenuScreensEvent());
        FabricModLoading.postToMods(new EntityRenderersEvent.RegisterLayerDefinitions());
        FabricModLoading.postToMods(new EntityRenderersEvent.RegisterRenderers());
        FabricModLoading.postToMods(new RegisterKeyMappingsEvent());

        NeoForgeRegistries.FLUID_TYPES.forEach(type -> type.initializeClient(extensions -> ClientExtensionsManager.register(type, extensions)));
        if (NeoForgeMod.MILK_TYPE.isBound()) ClientExtensionsManager.register(NeoForgeMod.MILK_TYPE.value(), new MilkExtensions());
        FabricModLoading.postToMods(new RegisterClientExtensionsEvent());
        ClientExtensionsManager.registerFluidRendering();

        registerEvents(LOADED_BLOCK_ENTITIES);
    }

    private static void registerEvents(BlockEntityLoadQueue loadedBlockEntities) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));
        ClientTickEvents.END_WORLD_TICK.register(level -> NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(level)));

        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> loadedBlockEntities.add(blockEntity, level));
        ClientTickEvents.START_WORLD_TICK.register(loadedBlockEntities::load);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(loadedBlockEntities::clear));

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(stack, lines)));

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hitResult) -> {
            if (!(hitResult instanceof BlockHitResult target) || target.getType() != HitResult.Type.BLOCK || context.consumers() == null) return true;
            return !NeoForge.EVENT_BUS.post(new RenderHighlightEvent.Block(context.camera(), target, context.tickCounter(), context.consumers())).isCanceled();
        });
    }

    private static final class MilkExtensions implements IClientFluidTypeExtensions {
        private static final ResourceLocation STILL = ResourceLocation.fromNamespaceAndPath("graft", "block/milk_still");
        private static final ResourceLocation FLOWING = ResourceLocation.fromNamespaceAndPath("graft", "block/milk_flowing");

        @Override
        public ResourceLocation getStillTexture() {
            return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
            return FLOWING;
        }
    }
}
