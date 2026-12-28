package dev.xhyrom.graft.energy;

import dev.xhyrom.graft.capability.Capabilities;
import dev.xhyrom.graft.capability.transfer.PendingChange;
import dev.xhyrom.graft.capability.transfer.StackSlot;
import dev.xhyrom.graft.capability.transfer.TransferTransactions;
import dev.xhyrom.graft.capability.transfer.WeakIdentityCache;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/** Translates between {@link IEnergyStorage} and the Team Reborn energy API; one FE equals one E. */
public final class EnergyBridge {
    private static final WeakIdentityCache<IEnergyStorage, HandlerStorage> HANDLERS = new WeakIdentityCache<>();
    private static final WeakIdentityCache<EnergyStorage, StorageEnergy> STORAGES = new WeakIdentityCache<>();

    private EnergyBridge() {}

    private static int clamp(long amount) {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, amount));
    }

    @Nullable
    public static IEnergyStorage findBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Direction side) {
        EnergyStorage storage = EnergyStorage.SIDED.find(level, pos, null, blockEntity, side);
        if (storage == null) return null;
        return STORAGES.get(storage, StorageEnergy::new);
    }

    @Nullable
    public static IEnergyStorage findItem(ItemStack stack) {
        EnergyStorage storage = ContainerItemContext.ofSingleSlot(new InPlaceSlot(stack)).find(EnergyStorage.ITEM);
        return storage == null ? null : new StorageEnergy(storage);
    }

    public static void exposeBlockEntity(BlockEntityType<?> type) {
        EnergyStorage.SIDED.registerForBlockEntity((blockEntity, side) -> {
            IEnergyStorage energy = Capabilities.EnergyStorage.BLOCK.getOwn(blockEntity, side);
            return energy == null ? null : HANDLERS.get(energy, HandlerStorage::new);
        }, type);
    }

    public static void exposeItem(Item item) {
        EnergyStorage.ITEM.registerForItems((stack, context) -> Capabilities.EnergyStorage.ITEM.getOwn(stack, null) == null ? null : new ItemStorage(context), item);
    }

    private record EnergyChange(@Nullable IEnergyStorage energy, int amount) {}

    private static final class HandlerStorage implements EnergyStorage {
        private final IEnergyStorage energy;
        private final PendingEnergy pending = new PendingEnergy();

        private HandlerStorage(IEnergyStorage energy) {
            this.energy = energy;
        }

        @Override
        public boolean supportsInsertion() {
            return this.energy.canReceive();
        }

        @Override
        public boolean supportsExtraction() {
            return this.energy.canExtract();
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            int already = this.pending.state().amount();
            if (already < 0 || maxAmount <= 0) return 0;
            int accepted = this.energy.receiveEnergy(clamp(already + maxAmount), true) - already;
            if (accepted <= 0) return 0;
            this.pending.changeTo(new EnergyChange(this.energy, already + accepted), transaction);
            return accepted;
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            int already = -this.pending.state().amount();
            if (already < 0 || maxAmount <= 0) return 0;
            int accepted = this.energy.extractEnergy(clamp(already + maxAmount), true) - already;
            if (accepted <= 0) return 0;
            this.pending.changeTo(new EnergyChange(this.energy, -(already + accepted)), transaction);
            return accepted;
        }

        @Override
        public long getAmount() {
            return Math.max(0L, (long) this.energy.getEnergyStored() + this.pending.state().amount());
        }

        @Override
        public long getCapacity() {
            return Math.max(this.getAmount(), this.energy.getMaxEnergyStored());
        }

        /** Changes are simulated in the transaction and executed when it commits. */
        private final class PendingEnergy extends PendingChange<EnergyChange> {
            private PendingEnergy() {
                super(new EnergyChange(null, 0));
            }

            private void changeTo(EnergyChange next, TransactionContext transaction) {
                this.change(next, transaction);
            }

            @Override
            protected void apply(EnergyChange done) {
                if (done.energy() == null) return;
                if (done.amount() > 0) done.energy().receiveEnergy(done.amount(), false);
                if (done.amount() < 0) done.energy().extractEnergy(-done.amount(), false);
            }
        }
    }

    /** Works on a copy of the item and swaps it in, which the item context can undo. */
    private record ItemStorage(ContainerItemContext context) implements EnergyStorage {
        private long move(long maxAmount, boolean insert, TransactionContext transaction) {
            if (this.context.getItemVariant().isBlank() || maxAmount <= 0) return 0;
            ItemStack stack = this.context.getItemVariant().toStack();
            IEnergyStorage energy = Capabilities.EnergyStorage.ITEM.getOwn(stack, null);
            if (energy == null) return 0;
            int moved = insert ? energy.receiveEnergy(clamp(maxAmount), false) : energy.extractEnergy(clamp(maxAmount), false);
            return moved > 0 && this.context.exchange(ItemVariant.of(stack), 1, transaction) == 1 ? moved : 0;
        }

        @Nullable
        private IEnergyStorage open() {
            return this.context.getItemVariant().isBlank() ? null : Capabilities.EnergyStorage.ITEM.getOwn(this.context.getItemVariant().toStack(), null);
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return this.move(maxAmount, true, transaction);
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            return this.move(maxAmount, false, transaction);
        }

        @Override
        public long getAmount() {
            IEnergyStorage energy = this.open();
            return energy == null ? 0 : energy.getEnergyStored();
        }

        @Override
        public long getCapacity() {
            IEnergyStorage energy = this.open();
            return energy == null ? 0 : Math.max(energy.getEnergyStored(), energy.getMaxEnergyStored());
        }
    }

    private record StorageEnergy(EnergyStorage storage) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            return (int) TransferTransactions.run(!simulate, transaction -> this.storage.insert(Math.max(0, toReceive), transaction));
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return (int) TransferTransactions.run(!simulate, transaction -> this.storage.extract(Math.max(0, toExtract), transaction));
        }

        @Override
        public int getEnergyStored() {
            return clamp(this.storage.getAmount());
        }

        @Override
        public int getMaxEnergyStored() {
            return clamp(this.storage.getCapacity());
        }

        @Override
        public boolean canExtract() {
            return this.storage.supportsExtraction();
        }

        @Override
        public boolean canReceive() {
            return this.storage.supportsInsertion();
        }
    }

    /** NeoForge changes the energy of a stack in place, so the result is written back to the original stack. */
    private static final class InPlaceSlot extends StackSlot {
        private final ItemStack original;

        private InPlaceSlot(ItemStack original) {
            super(original.copyWithCount(1));
            this.original = original;
        }

        @Override
        protected boolean canInsert(ItemVariant variant) {
            return variant.isOf(this.original.getItem());
        }

        @Override
        protected void onFinalCommit() {
            this.original.components.restorePatch(this.getStack().getComponentsPatch());
        }
    }
}
