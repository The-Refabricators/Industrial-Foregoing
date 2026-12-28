/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package dev.xhyrom.graft.fluid;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.xhyrom.graft.util.DataComponentUtil;
import dev.xhyrom.graft.util.MutableDataComponentHolder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link ItemStack} equivalent for fluids.
 * A fluid stack always has an amount, while an item stack defaults to 1. Its component prototype is empty,
 * whereas an item stack takes its prototype from the item.
 */
public final class FluidStack implements MutableDataComponentHolder {
    public static final Codec<Holder<Fluid>> FLUID_NON_EMPTY_CODEC = BuiltInRegistries.FLUID.holderByNameCodec().validate(holder ->
            holder.is(Fluids.EMPTY.builtInRegistryHolder())
                    ? DataResult.error(() -> "Fluid must not be minecraft:empty")
                    : DataResult.success(holder));

    /** A standard codec for fluid stacks that does not accept empty stacks. */
    public static final Codec<FluidStack> CODEC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
            FLUID_NON_EMPTY_CODEC.fieldOf("id").forGetter(FluidStack::getFluidHolder),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
    ).apply(instance, FluidStack::new)));

    /** A standard codec for fluid stacks that deserializes with a fixed amount and does not accept empty stacks. */
    public static Codec<FluidStack> fixedAmountCodec(int amount) {
        return Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                FLUID_NON_EMPTY_CODEC.fieldOf("id").forGetter(FluidStack::getFluidHolder),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
        ).apply(instance, (holder, patch) -> new FluidStack(holder, amount, patch))));
    }

    /** A standard codec for fluid stacks that accepts empty stacks, serializing them as {@code {}}. */
    public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
            .xmap(optional -> optional.orElse(FluidStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));

    /** A stream codec for fluid stacks that accepts empty stacks. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
        private static final StreamCodec<RegistryFriendlyByteBuf, Holder<Fluid>> FLUID_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.FLUID);

        @Override
        public FluidStack decode(RegistryFriendlyByteBuf buf) {
            int amount = buf.readVarInt();
            if (amount <= 0) return EMPTY;
            Holder<Fluid> holder = FLUID_STREAM_CODEC.decode(buf);
            DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buf);
            return new FluidStack(holder, amount, patch);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
            if (stack.isEmpty()) {
                buf.writeVarInt(0);
                return;
            }
            buf.writeVarInt(stack.getAmount());
            FLUID_STREAM_CODEC.encode(buf, stack.getFluidHolder());
            DataComponentPatch.STREAM_CODEC.encode(buf, stack.components.asPatch());
        }
    };

    /** A stream codec for fluid stacks that does not accept empty stacks. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FluidStack decode(RegistryFriendlyByteBuf buf) {
            FluidStack stack = OPTIONAL_STREAM_CODEC.decode(buf);
            if (stack.isEmpty()) throw new DecoderException("Empty FluidStack not allowed");
            return stack;
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
            if (stack.isEmpty()) throw new EncoderException("Empty FluidStack not allowed");
            OPTIONAL_STREAM_CODEC.encode(buf, stack);
        }
    };

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final FluidStack EMPTY = new FluidStack((Void) null);

    private int amount;
    private final Fluid fluid;
    private final PatchedDataComponentMap components;

    public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
        this(fluid.value(), amount, PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch));
    }

    public FluidStack(Holder<Fluid> fluid, int amount) {
        this(fluid.value(), amount);
    }

    public FluidStack(Fluid fluid, int amount) {
        this(fluid, amount, new PatchedDataComponentMap(DataComponentMap.EMPTY));
    }

    private FluidStack(Fluid fluid, int amount, PatchedDataComponentMap components) {
        this.fluid = fluid;
        this.amount = amount;
        this.components = components;
    }

    private FluidStack(@Nullable Void unused) {
        this.fluid = null;
        this.amount = 0;
        this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
    }

    /** Tries to parse a fluid stack. Empty stacks cannot be parsed with this method. */
    public static Optional<FluidStack> parse(HolderLookup.Provider lookupProvider, Tag tag) {
        return CODEC.parse(lookupProvider.createSerializationContext(NbtOps.INSTANCE), tag)
                .resultOrPartial(error -> LOGGER.error("Tried to load invalid fluid: '{}'", error));
    }

    /** Tries to parse a fluid stack, defaulting to {@link #EMPTY} on parsing failure. */
    public static FluidStack parseOptional(HolderLookup.Provider lookupProvider, CompoundTag tag) {
        return tag.isEmpty() ? EMPTY : parse(lookupProvider, tag).orElse(EMPTY);
    }

    @Override
    public PatchedDataComponentMap getComponents() {
        return this.components;
    }

    public DataComponentPatch getComponentsPatch() {
        return this.isEmpty() ? DataComponentPatch.EMPTY : this.components.asPatch();
    }

    public boolean isComponentsPatchEmpty() {
        return this.isEmpty() || this.components.asPatch().isEmpty();
    }

    public boolean isEmpty() {
        return this == EMPTY || this.fluid == null || this.fluid == Fluids.EMPTY || this.amount <= 0;
    }

    /** Splits off a stack of the given amount and reduces this stack by it. */
    public FluidStack split(int amount) {
        int splitAmount = Math.min(amount, this.amount);
        FluidStack split = this.copyWithAmount(splitAmount);
        this.shrink(splitAmount);
        return split;
    }

    /** Creates a copy of this stack and sets this one to zero. */
    public FluidStack copyAndClear() {
        if (this.isEmpty()) return EMPTY;
        FluidStack copy = this.copy();
        this.setAmount(0);
        return copy;
    }

    public Fluid getFluid() {
        return this.isEmpty() ? Fluids.EMPTY : this.fluid;
    }

    public Holder<Fluid> getFluidHolder() {
        return this.getFluid().builtInRegistryHolder();
    }

    public boolean is(TagKey<Fluid> tag) {
        return this.getFluidHolder().is(tag);
    }

    public boolean is(Fluid fluid) {
        return this.getFluid() == fluid;
    }

    public boolean is(Predicate<Holder<Fluid>> holderPredicate) {
        return holderPredicate.test(this.getFluidHolder());
    }

    public boolean is(Holder<Fluid> holder) {
        return this.is(holder.value());
    }

    public boolean is(HolderSet<Fluid> holderSet) {
        return holderSet.contains(this.getFluidHolder());
    }

    public Stream<TagKey<Fluid>> getTags() {
        return this.getFluidHolder().tags();
    }

    /** Saves this stack into the passed tag. */
    public Tag save(HolderLookup.Provider lookupProvider, Tag prefix) {
        if (this.isEmpty()) throw new IllegalStateException("Cannot encode empty FluidStack");
        return DataComponentUtil.wrapEncodingExceptions(this, CODEC, lookupProvider, prefix);
    }

    /** Saves this stack to a new tag. */
    public Tag save(HolderLookup.Provider lookupProvider) {
        if (this.isEmpty()) throw new IllegalStateException("Cannot encode empty FluidStack");
        return DataComponentUtil.wrapEncodingExceptions(this, CODEC, lookupProvider);
    }

    /** Saves this stack to a new tag; empty stacks become an empty tag. */
    public Tag saveOptional(HolderLookup.Provider lookupProvider) {
        return this.isEmpty() ? new CompoundTag() : this.save(lookupProvider, new CompoundTag());
    }

    public FluidStack copy() {
        return this.isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount, this.components.copy());
    }

    public FluidStack copyWithAmount(int amount) {
        if (this.isEmpty()) return EMPTY;
        FluidStack copy = this.copy();
        copy.setAmount(amount);
        return copy;
    }

    /** Checks fluid, amount and components. */
    public static boolean matches(FluidStack first, FluidStack second) {
        if (first == second) return true;
        return first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
    }

    /** Checks the fluid, ignoring amount and components. */
    public static boolean isSameFluid(FluidStack first, FluidStack second) {
        return first.is(second.getFluid());
    }

    /** Checks fluid and components, ignoring amount. */
    public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
        if (!first.is(second.getFluid())) return false;
        return first.isEmpty() && second.isEmpty() || Objects.equals(first.components, second.components);
    }

    public static MapCodec<FluidStack> lenientOtionalFieldOf(String fieldName) {
        return CODEC.lenientOptionalFieldOf(fieldName)
                .xmap(optional -> optional.orElse(FluidStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
    }

    /** Hashes fluid and components, ignoring amount. */
    public static int hashFluidAndComponents(@Nullable FluidStack stack) {
        if (stack == null) return 0;
        return 31 * (31 + stack.getFluid().hashCode()) + stack.getComponents().hashCode();
    }

    public String getDescriptionId() {
        return this.getFluidType().getDescriptionId(this);
    }

    public Component getHoverName() {
        return this.getFluidType().getDescription(this);
    }

    public int getAmount() {
        return this.isEmpty() ? 0 : this.amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void limitSize(int amount) {
        if (!this.isEmpty() && this.getAmount() > amount) this.setAmount(amount);
    }

    public void grow(int addedAmount) {
        this.setAmount(this.getAmount() + addedAmount);
    }

    public void shrink(int removedAmount) {
        this.grow(-removedAmount);
    }

    public FluidType getFluidType() {
        return this.getFluid().getFluidType();
    }

    public boolean is(FluidType fluidType) {
        return this.getFluidType() == fluidType;
    }

    @Override
    public <T> T set(DataComponentType<? super T> type, @Nullable T component) {
        return this.components.set(type, component);
    }

    @Override
    public <T> T remove(DataComponentType<? extends T> type) {
        return this.components.remove(type);
    }

    @Override
    public void applyComponents(DataComponentPatch patch) {
        this.components.applyPatch(patch);
    }

    @Override
    public void applyComponents(DataComponentMap components) {
        this.components.setAll(components);
    }

    @Override
    public String toString() {
        return this.getAmount() + " " + this.getFluid();
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public Component getDisplayName() {
        return this.getHoverName();
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public String getTranslationKey() {
        return this.getFluidType().getDescriptionId(this);
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidEqual(FluidStack other) {
        return isSameFluidSameComponents(this, other);
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public static boolean areFluidStackTagsEqual(FluidStack first, FluidStack second) {
        return Objects.equals(first.components, second.components);
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean containsFluid(FluidStack other) {
        return isFluidEqual(other) && this.amount >= other.amount;
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidStackIdentical(FluidStack other) {
        return matches(this, other);
    }

    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidEqual(ItemStack other) {
        return FluidUtil.getFluidContained(other).map(this::isFluidEqual).orElse(false);
    }
}
