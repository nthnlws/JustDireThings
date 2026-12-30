package com.direwolf20.justdirethings.compat.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

public abstract class VertexConsumerWrapper implements VertexConsumer {
    protected final VertexConsumer parent;

    public VertexConsumerWrapper(VertexConsumer parent) {
        this.parent = parent;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        return parent.addVertex(x, y, z);
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return parent.setColor(r, g, b, a);
    }

    @Override
    public VertexConsumer setColor(int color) {
        return parent.setColor(color);
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return parent.setUv(u, v);
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return parent.setUv1(u, v);
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return parent.setUv2(u, v);
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        return parent.setUv3(u, v);
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return parent.setNormal(x, y, z);
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        return parent.setLineWidth(width);
    }
}
