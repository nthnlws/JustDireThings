package com.direwolf20.justdirethings.compat.transfer.transaction;

/**
 * Transaction context bridging JustDireThings transfer handlers to Fabric Transfer API transactions.
 */
public interface TransactionContext {
    net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext toFabric();

    static TransactionContext wrap(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext ctx) {
        if (ctx == null) return null;
        return () -> ctx;
    }
}
