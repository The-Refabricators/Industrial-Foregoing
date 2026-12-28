/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.util;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.util.ExtraCodecs;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

/** Codec helpers that NeoForge adds on top of {@link ExtraCodecs}. */
public final class NeoForgeExtraCodecs {
    private NeoForgeExtraCodecs() {}

    public static <T> MapCodec<T> aliasedFieldOf(Codec<T> codec, String... names) {
        if (names.length == 0) throw new IllegalArgumentException("Must have at least one name!");
        MapCodec<T> result = codec.fieldOf(names[0]);
        for (int i = 1; i < names.length; i++) result = mapWithAlternative(result, codec.fieldOf(names[i]));
        return result;
    }

    /** Like {@link Codec#optionalFieldOf(String, Object)}, but always writes the default value. */
    public static <T> MapCodec<T> optionalFieldAlwaysWrite(Codec<T> codec, String name, T defaultValue) {
        return codec.optionalFieldOf(name).xmap(value -> value.orElse(defaultValue), Optional::of);
    }

    public static <T> MapCodec<T> mapWithAlternative(MapCodec<T> codec, MapCodec<? extends T> alternative) {
        return Codec.mapEither(codec, alternative).xmap(either -> either.map(Function.identity(), Function.identity()), Either::left);
    }

    public static <T> MapCodec<Set<T>> singularOrPluralCodec(Codec<T> codec, String singularName) {
        return singularOrPluralCodec(codec, singularName, singularName + "s");
    }

    public static <T> MapCodec<Set<T>> singularOrPluralCodec(Codec<T> codec, String singularName, String pluralName) {
        return Codec.mapEither(codec.fieldOf(singularName), setOf(codec).fieldOf(pluralName)).xmap(
                either -> either.map(ImmutableSet::of, ImmutableSet::copyOf),
                set -> set.size() == 1 ? Either.left(set.iterator().next()) : Either.right(set));
    }

    public static <T> MapCodec<Set<T>> singularOrPluralCodecNotEmpty(Codec<T> codec, String singularName) {
        return singularOrPluralCodecNotEmpty(codec, singularName, singularName + "s");
    }

    public static <T> MapCodec<Set<T>> singularOrPluralCodecNotEmpty(Codec<T> codec, String singularName, String pluralName) {
        return Codec.mapEither(codec.fieldOf(singularName), setOf(codec).fieldOf(pluralName)).xmap(
                        either -> either.map(ImmutableSet::of, ImmutableSet::copyOf),
                        set -> set.size() == 1 ? Either.left(set.iterator().next()) : Either.right(set))
                .flatXmap(ts -> ts.isEmpty()
                                ? DataResult.error(() -> "The set for: %s can not be empty!".formatted(singularName))
                                : DataResult.success(ts),
                        ts -> ts.isEmpty()
                                ? DataResult.error(() -> "The set for: %s can not be empty!".formatted(singularName))
                                : DataResult.success(ImmutableSet.copyOf(ts)));
    }

    public static <T> Codec<Set<T>> setOf(Codec<T> codec) {
        return Codec.list(codec).xmap(ImmutableSet::copyOf, List::copyOf);
    }

    /** Creates a decode-only codec that throws when asked to encode. */
    public static <A> Codec<A> decodeOnly(Decoder<A> decoder) {
        return Codec.of(Codec.unit(() -> {
            throw new UnsupportedOperationException("Cannot encode with decode-only codec! Decoder:" + decoder);
        }), decoder, "DecodeOnly[" + decoder + "]");
    }

    public static <A> Codec<List<A>> listWithOptionalElements(Codec<Optional<A>> elementCodec) {
        return listWithoutEmpty(elementCodec.listOf());
    }

    public static <A> Codec<List<A>> listWithoutEmpty(Codec<List<Optional<A>>> codec) {
        return codec.xmap(list -> list.stream().filter(Optional::isPresent).map(Optional::get).toList(),
                list -> list.stream().map(Optional::of).toList());
    }

    /** Alternative codec that also tries the second codec when encoding with the first fails. */
    public static <T> Codec<T> withAlternative(Codec<T> codec, Codec<T> alternative) {
        return new AlternativeCodec<>(codec, alternative);
    }

    public static <T> MapCodec<T> withAlternative(MapCodec<T> codec, MapCodec<T> alternative) {
        return new AlternativeMapCodec<>(codec, alternative);
    }

    private record AlternativeCodec<T>(Codec<T> codec, Codec<T> alternative) implements Codec<T> {
        @Override
        public <T1> DataResult<Pair<T, T1>> decode(DynamicOps<T1> ops, T1 input) {
            DataResult<Pair<T, T1>> result = this.codec.decode(ops, input);
            return result.error().isEmpty() ? result : this.alternative.decode(ops, input);
        }

        @Override
        public <T1> DataResult<T1> encode(T input, DynamicOps<T1> ops, T1 prefix) {
            DataResult<T1> result = this.codec.encode(input, ops, prefix);
            return result.error().isEmpty() ? result : this.alternative.encode(input, ops, prefix);
        }

        @Override
        public String toString() {
            return "Alternative[" + this.codec + ", " + this.alternative + "]";
        }
    }

    private static final class AlternativeMapCodec<T> extends MapCodec<T> {
        private final MapCodec<T> codec;
        private final MapCodec<T> alternative;

        private AlternativeMapCodec(MapCodec<T> codec, MapCodec<T> alternative) {
            this.codec = codec;
            this.alternative = alternative;
        }

        @Override
        public <T1> Stream<T1> keys(DynamicOps<T1> ops) {
            return Stream.concat(this.codec.keys(ops), this.alternative.keys(ops)).distinct();
        }

        @Override
        public <T1> DataResult<T> decode(DynamicOps<T1> ops, MapLike<T1> input) {
            DataResult<T> result = this.codec.decode(ops, input);
            return result.error().isEmpty() ? result : this.alternative.decode(ops, input);
        }

        @Override
        public <T1> RecordBuilder<T1> encode(T input, DynamicOps<T1> ops, RecordBuilder<T1> prefix) {
            DataResult<T1> check = this.codec.encode(input, ops, prefix).build(ops.empty());
            return check.error().isEmpty() ? this.codec.encode(input, ops, prefix) : this.alternative.encode(input, ops, prefix);
        }

        @Override
        public String toString() {
            return "AlternativeMapCodec[" + this.codec + ", " + this.alternative + "]";
        }
    }

    /** Dispatch codec by {@code type}, falling back to {@code fallbackCodec} when the key is absent. */
    public static <A, E, B> MapCodec<Either<E, B>> dispatchMapOrElse(Codec<A> typeCodec, Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec, MapCodec<B> fallbackCodec) {
        MapCodec<E> dispatchCodec = typeCodec.dispatchMap(type, codec);
        return new MapCodec<>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.concat(dispatchCodec.keys(ops), fallbackCodec.keys(ops)).distinct();
            }

            @Override
            public <T> DataResult<Either<E, B>> decode(DynamicOps<T> ops, MapLike<T> input) {
                return input.get("type") != null
                        ? dispatchCodec.decode(ops, input).map(Either::left)
                        : fallbackCodec.decode(ops, input).map(Either::right);
            }

            @Override
            public <T> RecordBuilder<T> encode(Either<E, B> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return input.map(value -> dispatchCodec.encode(value, ops, prefix), value -> fallbackCodec.encode(value, ops, prefix));
            }

            @Override
            public String toString() {
                return "DispatchOrElse[" + dispatchCodec + ", " + fallbackCodec + "]";
            }
        };
    }

    /** Matches exactly one of two map codecs. */
    public static <F, S> MapCodec<Either<F, S>> xor(MapCodec<F> first, MapCodec<S> second) {
        return new XorMapCodec<>(first, second);
    }

    private static final class XorMapCodec<F, S> extends MapCodec<Either<F, S>> {
        private final MapCodec<F> first;
        private final MapCodec<S> second;

        private XorMapCodec(MapCodec<F> first, MapCodec<S> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(this.first.keys(ops), this.second.keys(ops)).distinct();
        }

        @Override
        public <T> DataResult<Either<F, S>> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<Either<F, S>> firstResult = this.first.decode(ops, input).map(Either::left);
            DataResult<Either<F, S>> secondResult = this.second.decode(ops, input).map(Either::right);
            var firstValue = firstResult.result();
            var secondValue = secondResult.result();
            if (firstValue.isPresent() && secondValue.isPresent()) {
                return DataResult.error(() -> "Both alternatives read successfully, cannot pick the correct one; first: "
                        + firstValue.get() + " second: " + secondValue.get(), firstValue.get());
            }
            if (firstValue.isPresent()) return firstResult;
            if (secondValue.isPresent()) return secondResult;
            return firstResult.apply2((x, y) -> y, secondResult);
        }

        @Override
        public <T> RecordBuilder<T> encode(Either<F, S> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(value -> this.first.encode(value, ops, prefix), value -> this.second.encode(value, ops, prefix));
        }

        @Override
        public String toString() {
            return "XorMapCodec[" + this.first + ", " + this.second + "]";
        }
    }
}
