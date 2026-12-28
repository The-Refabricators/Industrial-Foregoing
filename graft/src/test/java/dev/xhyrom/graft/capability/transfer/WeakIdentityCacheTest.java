package dev.xhyrom.graft.capability.transfer;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class WeakIdentityCacheTest {
    @Test
    void sameKeyReturnsSameInstanceAndRunsFactoryOnce() {
        WeakIdentityCache<Object, Object> cache = new WeakIdentityCache<>();
        Object key = new Object();
        AtomicInteger calls = new AtomicInteger();

        Object first = cache.get(key, unused -> {
            calls.incrementAndGet();
            return new Object();
        });
        Object second = cache.get(key, unused -> {
            calls.incrementAndGet();
            return new Object();
        });

        assertSame(first, second);
        assertEquals(1, calls.get());
    }

    @Test
    void equalButDistinctKeysAreDifferent() {
        WeakIdentityCache<String, Object> cache = new WeakIdentityCache<>();
        AtomicInteger calls = new AtomicInteger();
        String firstKey = new String("a");
        String secondKey = new String("a");

        Object first = cache.get(firstKey, unused -> {
            calls.incrementAndGet();
            return new Object();
        });
        Object second = cache.get(secondKey, unused -> {
            calls.incrementAndGet();
            return new Object();
        });

        assertEquals(firstKey, secondKey);
        assertNotSame(firstKey, secondKey);
        assertNotSame(first, second);
        assertEquals(2, calls.get());
    }
}
