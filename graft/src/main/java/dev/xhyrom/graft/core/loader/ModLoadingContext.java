package dev.xhyrom.graft.core.loader;

public final class ModLoadingContext {
    private static final ModLoadingContext INSTANCE = new ModLoadingContext();
    private ModContainer activeContainer;

    private ModLoadingContext() {}

    public static ModLoadingContext get() {
        return INSTANCE;
    }

    public ModContainer getActiveContainer() {
        if (this.activeContainer == null) throw new IllegalStateException("No mod is being loaded right now");
        return this.activeContainer;
    }

    void setActiveContainer(ModContainer container) {
        this.activeContainer = container;
    }
}
