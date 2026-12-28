package dev.xhyrom.neoport.neoforge.common;

public final class EffectCures {
    public record EffectCure(String name) {}

    public static final EffectCure MILK = new EffectCure("milk");

    private EffectCures() {}
}
