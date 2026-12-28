package dev.xhyrom.graft.capability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;

/** Something an item stack can offer. Items of other mods are looked up through Fabric's transfer API. */
public final class ItemCapability<T, C> {
    private static final class Providers<C, T> {
        private @Nullable ICapabilityProvider<ItemStack, C, T>[] array;
        private int size;

        @SuppressWarnings("unchecked")
        private void add(ICapabilityProvider<ItemStack, C, T> provider) {
            if (this.array == null) {
                this.array = (ICapabilityProvider<ItemStack, C, T>[]) new ICapabilityProvider[2];
            } else if (this.size == this.array.length) {
                this.array = java.util.Arrays.copyOf(this.array, this.size * 2);
            }
            this.array[this.size++] = provider;
        }

        @Nullable
        private T find(ItemStack stack, C context) {
            if (this.array == null) return null;
            for (int i = 0; i < this.size; i++) {
                T found = this.array[i].getCapability(stack, context);
                if (found != null) return found;
            }
            return null;
        }
    }

    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Map<Item, Providers<C, T>> providers = new IdentityHashMap<>();
    @Nullable
    private final Function<ItemStack, T> fabricLookup;

    private ItemCapability(ResourceLocation name, Class<T> typeClass, @Nullable Function<ItemStack, T> fabricLookup) {
        this.name = name;
        this.typeClass = typeClass;
        this.fabricLookup = fabricLookup;
    }

    public static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return new ItemCapability<>(name, typeClass, null);
    }

    static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass, Function<ItemStack, T> fabricLookup) {
        return new ItemCapability<>(name, typeClass, fabricLookup);
    }

    public ResourceLocation name() {
        return this.name;
    }

    public Class<T> typeClass() {
        return this.typeClass;
    }

    void addProvider(Item item, ICapabilityProvider<ItemStack, C, T> provider) {
        this.providers.computeIfAbsent(item, key -> new Providers<>()).add(provider);
    }

    /** Asks only the providers that were registered through {@link RegisterCapabilitiesEvent}. */
    @Nullable
    public T getOwn(ItemStack stack, C context) {
        Providers<C, T> providers = this.providers.get(stack.getItem());
        return providers == null ? null : providers.find(stack, context);
    }

    @Nullable
    public T getCapability(ItemStack stack, C context) {
        if (stack.isEmpty()) return null;
        Providers<C, T> providers = this.providers.get(stack.getItem());
        if (providers != null) return providers.find(stack, context);
        return this.fabricLookup == null ? null : this.fabricLookup.apply(stack);
    }
}
