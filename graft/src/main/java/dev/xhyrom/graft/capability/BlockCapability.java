package dev.xhyrom.graft.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/** Something a block entity can offer to its neighbours. Blocks of other mods are looked up through Fabric's transfer API. */
public final class BlockCapability<T, C> {
    @FunctionalInterface
    public interface FabricLookup<T, C> {
        @Nullable
        T find(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, C context);
    }

    private static final class Providers<C, T> {
        private @Nullable ICapabilityProvider<BlockEntity, C, T>[] array;
        private int size;

        @SuppressWarnings("unchecked")
        private void add(ICapabilityProvider<?, C, T> provider) {
            if (this.array == null) {
                this.array = (ICapabilityProvider<BlockEntity, C, T>[]) new ICapabilityProvider[4];
            } else if (this.size == this.array.length) {
                ICapabilityProvider<BlockEntity, C, T>[] grown = java.util.Arrays.copyOf(this.array, this.size * 2);
                this.array = grown;
            }
            this.array[this.size++] = (ICapabilityProvider<BlockEntity, C, T>) (ICapabilityProvider<?, C, T>) provider;
        }

        @Nullable
        private T find(BlockEntity blockEntity, C context) {
            if (this.array == null) return null;
            for (int i = 0; i < this.size; i++) {
                T found = this.array[i].getCapability(blockEntity, context);
                if (found != null) return found;
            }
            return null;
        }
    }

    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Map<BlockEntityType<?>, Providers<C, T>> providers = new IdentityHashMap<>();
    @Nullable
    private final FabricLookup<T, C> fabricLookup;

    private BlockCapability(ResourceLocation name, Class<T> typeClass, @Nullable FabricLookup<T, C> fabricLookup) {
        this.name = name;
        this.typeClass = typeClass;
        this.fabricLookup = fabricLookup;
    }

    public static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return new BlockCapability<>(name, typeClass, null);
    }

    static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass, FabricLookup<T, Direction> fabricLookup) {
        return new BlockCapability<>(name, typeClass, fabricLookup);
    }

    public ResourceLocation name() {
        return this.name;
    }

    public Class<T> typeClass() {
        return this.typeClass;
    }

    <BE extends BlockEntity> void addProvider(BlockEntityType<BE> type, ICapabilityProvider<? super BE, C, T> provider) {
        this.providers.computeIfAbsent(type, key -> new Providers<>()).add(provider);
    }

    /** Asks only the providers that were registered through {@link RegisterCapabilitiesEvent}. */
    @Nullable
    public T getOwn(BlockEntity blockEntity, C context) {
        Providers<C, T> providers = this.providers.get(blockEntity.getType());
        return providers == null ? null : providers.find(blockEntity, context);
    }

    @Nullable
    public T getCapability(Level level, BlockPos pos, C context) {
        if (level.isOutsideBuildHeight(pos)) return null;
        LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk == null) return null;
        BlockEntity blockEntity = chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
        if (blockEntity != null) {
            Providers<C, T> providers = this.providers.get(blockEntity.getType());
            if (providers != null) return providers.find(blockEntity, context);
        }
        return this.fabricLookup == null ? null : this.fabricLookup.find(level, pos, blockEntity, context);
    }
}
