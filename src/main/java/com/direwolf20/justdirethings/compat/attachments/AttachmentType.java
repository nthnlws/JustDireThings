package com.direwolf20.justdirethings.compat.attachments;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public class AttachmentType<T> {
    private final Function<Object, T> defaultValue;
    @Nullable
    private final Serializer<T> serializer;

    private AttachmentType(Function<Object, T> defaultValue, @Nullable Serializer<T> serializer) {
        this.defaultValue = defaultValue;
        this.serializer = serializer;
    }

    public T createDefault(Object holder) {
        return defaultValue.apply(holder);
    }

    @Nullable
    public Serializer<T> getSerializer() {
        return serializer;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValue) {
        return new Builder<>(h -> defaultValue.get());
    }

    public static <T> Builder<T> builder(Function<Object, T> defaultValue) {
        return new Builder<>(defaultValue);
    }

    public static <T extends ValueIOSerializable> Builder<T> serializable(Supplier<T> defaultValue) {
        return serializable(h -> defaultValue.get());
    }

    public static <T extends ValueIOSerializable> Builder<T> serializable(Function<Object, T> defaultValue) {
        return new Builder<>(defaultValue).serialize(new Serializer<>() {
            @Override
            public T read(Object holder, ValueInput input) {
                T instance = defaultValue.apply(holder);
                instance.deserialize(input);
                return instance;
            }

            @Override
            public boolean write(T attachment, ValueOutput output) {
                attachment.serialize(output);
                return true;
            }
        });
    }

    public interface Serializer<T> {
        T read(Object holder, ValueInput input);

        boolean write(T attachment, ValueOutput output);
    }

    public interface ValueIOSerializable {
        void serialize(ValueOutput output);

        void deserialize(ValueInput input);
    }

    public static class Builder<T> {
        private final Function<Object, T> defaultValue;
        @Nullable
        private Serializer<T> serializer;

        Builder(Function<Object, T> defaultValue) {
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Serializer<T> serializer) {
            this.serializer = serializer;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(defaultValue, serializer);
        }
    }
}
