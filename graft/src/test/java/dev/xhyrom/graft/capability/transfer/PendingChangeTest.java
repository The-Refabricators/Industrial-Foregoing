package dev.xhyrom.graft.capability.transfer;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PendingChangeTest {
    static final class Counter extends PendingChange<Integer> {
        int committed;

        Counter() {
            super(0);
        }

        @Override
        protected void apply(Integer done) {
            this.committed += done;
        }

        void add(int delta, TransactionContext transaction) {
            this.change(this.state() + delta, transaction);
        }
    }

    @Test
    void finalCommitAppliesOnceAndResets() {
        Counter counter = new Counter();
        try (Transaction transaction = Transaction.openOuter()) {
            counter.add(5, transaction);
            counter.add(7, transaction);
            assertEquals(12, counter.state());
            transaction.commit();
        }
        assertEquals(12, counter.committed);
        assertEquals(0, counter.state());
    }

    @Test
    void abortRestoresState() {
        Counter counter = new Counter();
        try (Transaction transaction = Transaction.openOuter()) {
            counter.add(5, transaction);
            assertEquals(5, counter.state());
        }
        assertEquals(0, counter.committed);
        assertEquals(0, counter.state());
    }

    @Test
    void nestedCommitInsideAbortedOuterRestores() {
        Counter counter = new Counter();
        try (Transaction outer = Transaction.openOuter()) {
            try (Transaction nested = Transaction.openNested(outer)) {
                counter.add(4, nested);
                nested.commit();
            }
            assertEquals(4, counter.state());
        }
        assertEquals(0, counter.committed);
        assertEquals(0, counter.state());
    }

    @Test
    void multipleChangesCoalesceBeforeCommit() {
        Counter counter = new Counter();
        try (Transaction transaction = Transaction.openOuter()) {
            counter.add(2, transaction);
            counter.add(3, transaction);
            counter.add(4, transaction);
            assertEquals(9, counter.state());
            transaction.commit();
        }
        assertEquals(9, counter.committed);
    }
}
