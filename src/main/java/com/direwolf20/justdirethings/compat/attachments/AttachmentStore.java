package com.direwolf20.justdirethings.compat.attachments;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AttachmentStore {
    private static final Map<String, AttachmentType<?>> REGISTRY = new HashMap<>();
    private final Map<AttachmentType<?>, Object> values = new HashMap<>();
    private final Object holder;

    public AttachmentStore(Object holder) {
        this.holder = holder;
    }

    public static <T> AttachmentType<T> register(String id, AttachmentType<T> type) {
        REGISTRY.put(id, type);
        return type;
    }

    public static Map<String, AttachmentType<?>> getRegistry() {
        return REGISTRY;
    }

    @SuppressWarnings("unchecked")
    public <T> T getData(AttachmentType<T> type) {
        return (T) values.computeIfAbsent(type, t -> t.createDefault(holder));
    }

    public <T> T getData(Supplier<AttachmentType<T>> type) {
        return getData(type.get());
    }

    public <T> void setData(AttachmentType<T> type, T value) {
        values.put(type, value);
    }

    public <T> void setData(Supplier<AttachmentType<T>> type, T value) {
        setData(type.get(), value);
    }

    public <T> boolean hasData(AttachmentType<T> type) {
        return values.containsKey(type);
    }

    public <T> boolean hasData(Supplier<AttachmentType<T>> type) {
        return hasData(type.get());
    }

    public void copyFrom(AttachmentStore other) {
        this.values.putAll(other.values);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void save(ValueOutput output) {
        if (values.isEmpty()) return;
        ValueOutput attachmentsOut = output.child("jdt_attachments");
        for (var entry : REGISTRY.entrySet()) {
            AttachmentType type = entry.getValue();
            if (values.containsKey(type) && type.getSerializer() != null) {
                Object val = values.get(type);
                ValueOutput child = attachmentsOut.child(entry.getKey());
                type.getSerializer().write(val, child);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void load(ValueInput input) {
        var opt = input.child("jdt_attachments");
        if (opt.isEmpty()) return;
        ValueInput attachmentsIn = opt.get();
        for (var entry : REGISTRY.entrySet()) {
            AttachmentType type = entry.getValue();
            if (type.getSerializer() != null) {
                var childOpt = attachmentsIn.child(entry.getKey());
                if (childOpt.isPresent()) {
                    Object loaded = type.getSerializer().read(holder, childOpt.get());
                    if (loaded != null) {
                        values.put(type, loaded);
                    }
                }
            }
        }
    }
}
