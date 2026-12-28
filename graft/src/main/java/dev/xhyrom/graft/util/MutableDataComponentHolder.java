/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.util;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface MutableDataComponentHolder extends DataComponentHolder {
    @Nullable
    default <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.get(type.get());
    }

    default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return this.getOrDefault(type.get(), defaultValue);
    }

    default boolean has(Supplier<? extends DataComponentType<?>> type) {
        return this.has(type.get());
    }

    @Nullable
    <T> T set(DataComponentType<? super T> type, @Nullable T value);

    @Nullable
    default <T> T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) {
        return this.set(type.get(), value);
    }

    @Nullable
    default <T, U> T update(DataComponentType<T> type, T value, U context, BiFunction<T, U, T> updater) {
        return this.set(type, updater.apply(this.getOrDefault(type, value), context));
    }

    @Nullable
    default <T, U> T update(Supplier<? extends DataComponentType<T>> type, T value, U context, BiFunction<T, U, T> updater) {
        return this.update(type.get(), value, context, updater);
    }

    @Nullable
    default <T> T update(DataComponentType<T> type, T value, UnaryOperator<T> updater) {
        return this.set(type, updater.apply(this.getOrDefault(type, value)));
    }

    @Nullable
    default <T> T update(Supplier<? extends DataComponentType<T>> type, T value, UnaryOperator<T> updater) {
        return this.update(type.get(), value, updater);
    }

    @Nullable
    <T> T remove(DataComponentType<? extends T> type);

    @Nullable
    default <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.remove(type.get());
    }

    default void copyFrom(DataComponentHolder source, DataComponentType<?>... types) {
        for (DataComponentType<?> type : types) this.copyFrom(type, source);
    }

    default void copyFrom(DataComponentHolder source, Supplier<? extends DataComponentType<?>>... types) {
        for (Supplier<? extends DataComponentType<?>> type : types) this.copyFrom(type.get(), source);
    }

    void applyComponents(DataComponentPatch patch);

    void applyComponents(DataComponentMap components);

    @SuppressWarnings("unchecked")
    private <T> void copyFrom(DataComponentType<T> type, DataComponentHolder source) {
        this.set((DataComponentType<? super T>) type, source.get(type));
    }
}
