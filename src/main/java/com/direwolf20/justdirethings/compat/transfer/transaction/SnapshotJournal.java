package com.direwolf20.justdirethings.compat.transfer.transaction;

import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

public abstract class SnapshotJournal<T> {
    private final SnapshotParticipant<T> participant = new SnapshotParticipant<>() {
        @Override
        protected T createSnapshot() {
            return SnapshotJournal.this.createSnapshot();
        }

        @Override
        protected void readSnapshot(T snapshot) {
            SnapshotJournal.this.revertToSnapshot(snapshot);
        }

        @Override
        protected void onFinalCommit() {
            if (rootOriginalState != null || capturedRootState) {
                T state = rootOriginalState;
                rootOriginalState = null;
                capturedRootState = false;
                SnapshotJournal.this.onRootCommit(state);
            }
        }
    };

    private boolean capturedRootState = false;
    private T rootOriginalState = null;

    protected abstract T createSnapshot();

    protected abstract void revertToSnapshot(T snapshot);

    protected void onRootCommit(T originalState) {
    }

    public void updateSnapshots(TransactionContext transaction) {
        if (transaction == null) return;
        net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabricCtx = transaction.toFabric();
        if (!capturedRootState) {
            rootOriginalState = createSnapshot();
            capturedRootState = true;
        }
        participant.updateSnapshots(fabricCtx);
        fabricCtx.addCloseCallback((ctx, result) -> {
            if (result.wasAborted() && ctx.nestingDepth() == 0) {
                rootOriginalState = null;
                capturedRootState = false;
            }
        });
    }
}
