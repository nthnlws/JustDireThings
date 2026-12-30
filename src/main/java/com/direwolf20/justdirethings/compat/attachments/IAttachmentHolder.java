package com.direwolf20.justdirethings.compat.attachments;

import java.util.function.Supplier;

public interface IAttachmentHolder {
    default AttachmentStore justdirethings$getAttachments() {
        throw new IllegalStateException("AttachmentStore mixin was not applied to " + getClass().getName());
    }

    default <T> T getData(AttachmentType<T> type) {
        return justdirethings$getAttachments().getData(type);
    }

    default <T> T getData(Supplier<AttachmentType<T>> type) {
        return justdirethings$getAttachments().getData(type);
    }

    default <T> void setData(AttachmentType<T> type, T value) {
        justdirethings$getAttachments().setData(type, value);
    }

    default <T> void setData(Supplier<AttachmentType<T>> type, T value) {
        justdirethings$getAttachments().setData(type, value);
    }

    default <T> boolean hasData(AttachmentType<T> type) {
        return justdirethings$getAttachments().hasData(type);
    }

    default <T> boolean hasData(Supplier<AttachmentType<T>> type) {
        return justdirethings$getAttachments().hasData(type);
    }
}
