package dev.xhyrom.graft.capability.transfer;

/** Handlers that share transaction state can provide the key it is stored under. */
public interface TransactionKeyed {
    Object transactionKey();
}
