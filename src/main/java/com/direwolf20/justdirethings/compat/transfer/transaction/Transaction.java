package com.direwolf20.justdirethings.compat.transfer.transaction;

/**
 * Wrapper around Fabric Transfer API {@link net.fabricmc.fabric.api.transfer.v1.transaction.Transaction}
 * matching the {@code openRoot()} / {@code open(parent)} / {@code commit()} / {@code close()} pattern.
 */
public final class Transaction implements AutoCloseable, TransactionContext {
    private final net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner;

    private Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner) {
        this.inner = inner;
    }

    public static Transaction openRoot() {
        return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
    }

    public static Transaction open(TransactionContext parent) {
        if (parent == null) {
            return openRoot();
        }
        return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openNested(parent.toFabric()));
    }

    public void commit() {
        inner.commit();
    }

    @Override
    public void close() {
        inner.close();
    }

    @Override
    public net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext toFabric() {
        return inner;
    }
}
