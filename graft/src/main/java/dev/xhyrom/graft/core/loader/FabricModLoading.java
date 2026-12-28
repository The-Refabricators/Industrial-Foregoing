package dev.xhyrom.graft.core.loader;

import dev.xhyrom.graft.event.Event;
import dev.xhyrom.graft.event.lifecycle.FMLCommonSetupEvent;
import dev.xhyrom.graft.capability.RegisterCapabilitiesEvent;
import dev.xhyrom.graft.fluid.FluidTypeAttributes;
import dev.xhyrom.graft.registry.DeferredRegister;
import dev.xhyrom.graft.registry.NeoForgeRegistries;
import dev.xhyrom.graft.registry.NewRegistryEvent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Runs the NeoForge mod lifecycle on Fabric. Mods call {@link #construct} from their main entrypoint;
 * the setup phase follows once the main entrypoints of all mods are done.
 */
public final class FabricModLoading {
    private static boolean setupDone;

    private FabricModLoading() {}

    /** Creates the mod and registers its content right away. */
    public static void construct(String modId, Consumer<ModContainer> constructor) {
        ModContainer container = new ModContainer(modId);
        ModList.get().add(container);
        runAs(container, () -> {
            constructor.accept(container);
            container.getEventBus().post(new NewRegistryEvent());
            registerContent(container);
            container.openConfigs();
        });
    }

    /** Same order as on NeoForge: a few registries that others depend on, then the vanilla registries in the order they are created. */
    private static void registerContent(ModContainer container) {
        Map<ResourceLocation, List<DeferredRegister<?>>> registersByRegistry = new HashMap<>();
        for (DeferredRegister<?> register : container.getRegisters()) {
            registersByRegistry.computeIfAbsent(register.getRegistryKey().location(), unused -> new ArrayList<>()).add(register);
        }
        Set<ResourceLocation> order = new LinkedHashSet<>();
        order.add(Registries.ATTRIBUTE.location());
        order.add(Registries.DATA_COMPONENT_TYPE.location());
        order.add(Registries.ARMOR_MATERIAL.location());
        order.add(NeoForgeRegistries.Keys.FLUID_TYPES.location());
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            order.add(registry.key().location());
        }
        for (ResourceLocation id : order) {
            List<DeferredRegister<?>> registers = registersByRegistry.remove(id);
            if (registers == null) continue;
            for (DeferredRegister<?> register : registers) register.registerAll();
        }
        if (!registersByRegistry.isEmpty()) {
            throw new IllegalStateException("Unknown registries: " + registersByRegistry.keySet());
        }
    }

    /** Called once from the client or server entrypoint, which Fabric runs after all main entrypoints. */
    public static void commonSetup() {
        if (setupDone) return;
        setupDone = true;
        FluidTypeAttributes.registerAll();
        postToMods(new RegisterCapabilitiesEvent());
        postToMods(new FMLCommonSetupEvent());
    }

    public static <T extends Event> T postToMods(T event) {
        ModContainer[] containers = ModList.get().getContainers().toArray(ModContainer[]::new);
        for (ModContainer container : containers) {
            runAs(container, () -> container.getEventBus().post(event));
        }
        return event;
    }

    public static void runAs(ModContainer container, Runnable action) {
        ModContainer previous = null;
        try {
            previous = ModLoadingContext.get().getActiveContainer();
        } catch (IllegalStateException ignored) {
            // nothing is active
        }
        ModLoadingContext.get().setActiveContainer(container);
        try {
            action.run();
        } finally {
            ModLoadingContext.get().setActiveContainer(previous);
        }
    }
}
