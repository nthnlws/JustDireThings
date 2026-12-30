package com.direwolf20.justdirethings.compat.transfer;

@FunctionalInterface
public interface IndexModifier<T> {
    void set(int index, T resource, int amount);
}
