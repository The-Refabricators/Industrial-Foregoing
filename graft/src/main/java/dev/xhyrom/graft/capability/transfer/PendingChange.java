package dev.xhyrom.graft.capability.transfer;

import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

/**
 * Coalesces changes made inside one Fabric transaction and applies them once the outermost
 * transaction commits; an aborted transaction restores the previous state instead.
 */
public abstract class PendingChange<S> extends SnapshotParticipant<S> {
    private final S empty;
    private S state;

    protected PendingChange(S empty) {
        this.empty = empty;
        this.state = empty;
    }

    public S state() {
        return this.state;
    }

    protected void change(S next, TransactionContext transaction) {
        this.updateSnapshots(transaction);
        this.state = next;
    }

    @Override
    protected S createSnapshot() {
        return this.state;
    }

    @Override
    protected void readSnapshot(S snapshot) {
        this.state = snapshot;
    }

    @Override
    protected void onFinalCommit() {
        S done = this.state;
        this.state = this.empty;
        this.apply(done);
    }

    protected abstract void apply(S done);
}
