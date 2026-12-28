package dev.xhyrom.graft.core.loader;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ModList {
    private static final ModList INSTANCE = new ModList();
    private final Map<String, ModContainer> containers = new LinkedHashMap<>();

    private ModList() {}

    public static ModList get() {
        return INSTANCE;
    }

    void add(ModContainer container) {
        this.containers.put(container.getModId(), container);
    }

    public boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public Optional<? extends ModContainer> getModContainerById(String modId) {
        return Optional.ofNullable(this.containers.get(modId));
    }

    public Collection<ModContainer> getContainers() {
        return this.containers.values();
    }
}
