/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.util;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** Computes a value on first access and supports invalidation. */
public final class Lazy<T> implements Supplier<T> {
    private final Supplier<T> delegate;
    @Nullable
    private volatile T cached;

    private Lazy(Supplier<T> delegate) {
        this.delegate = delegate;
    }

    public static <T> Lazy<T> of(Supplier<T> supplier) {
        return new Lazy<>(supplier);
    }

    public synchronized void invalidate() {
        this.cached = null;
    }

    @Override
    public T get() {
        T value = this.cached;
        if (value != null) return value;
        synchronized (this) {
            value = this.cached;
            if (value != null) return value;
            value = this.delegate.get();
            if (value == null) throw new IllegalStateException("Lazy value cannot be null, but supplier returned null: " + this.delegate);
            this.cached = value;
            return value;
        }
    }
}
