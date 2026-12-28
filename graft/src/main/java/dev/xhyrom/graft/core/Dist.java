package dev.xhyrom.graft.core;

public enum Dist {
    CLIENT, DEDICATED_SERVER;

    public boolean isClient() {
        return this == CLIENT;
    }

    public boolean isDedicatedServer() {
        return !this.isClient();
    }
}
