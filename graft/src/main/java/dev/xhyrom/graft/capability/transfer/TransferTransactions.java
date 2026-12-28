package dev.xhyrom.graft.capability.transfer;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** Runs a transfer inside the current Fabric transaction, or its own transaction when called outside one. */
public final class TransferTransactions {
    @FunctionalInterface
    public interface TransactionAction {
        long run(TransactionContext transaction);
    }

    private TransferTransactions() {}

    public static long run(boolean execute, TransactionAction action) {
        try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
            long result = action.run(transaction);
            if (execute) transaction.commit();
            return result;
        }
    }
}
