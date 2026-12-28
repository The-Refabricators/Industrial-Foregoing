package dev.xhyrom.graft.capability.transfer;

import com.google.common.collect.MapMaker;

import java.util.Map;
import java.util.function.Function;

/**
 * Caches wrappers by object identity without keeping them alive: both keys and values are weak.
 * An entry disappears once nothing uses the wrapped object or its wrapper.
 */
public final class WeakIdentityCache<K, V> {
    private final Map<K, V> entries = new MapMaker().weakKeys().weakValues().makeMap();

    public V get(K key, Function<? super K, ? extends V> factory) {
        V value = this.entries.get(key);
        if (value != null) return value;
        synchronized (this.entries) {
            value = this.entries.get(key);
            if (value == null) {
                value = factory.apply(key);
                if (value == null) return null;
                this.entries.put(key, value);
            }
            return value;
        }
    }
}
