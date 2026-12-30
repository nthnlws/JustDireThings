package com.direwolf20.justdirethings.client.renderers.shader;

import com.direwolf20.justdirethings.JustDireThings;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.joml.Math;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class DireRenderTypes {

    public static final RenderPipeline PORTAL_ENTITY_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/portal_entity"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "core/portal_entity"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "core/portal_entity"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    private static final TextureTransform PORTAL_SWIRL_TEXTURING = new TextureTransform(
            "portal_swirl_texturing", DireRenderTypes::buildSwirlMatrix);

    private static final Map<String, ShaderRenderType> RENDER_TYPES = Util.make(() -> {
        Map<String, ShaderRenderType> map = new HashMap<>();
        map.put("portal_entity", new ShaderRenderType("portal_entity", (textures, type) -> {
            RenderSetup.RenderSetupBuilder builder = RenderSetup.nonOitBuilder(PORTAL_ENTITY_PIPELINE)
                    .setTextureTransform(PORTAL_SWIRL_TEXTURING);
            int slot = 0;
            for (ShaderTexture texture : textures) {
                builder.withTexture("Sampler" + slot, texture.location());
                slot++;
            }
            return RenderType.create(type.formattedName(), builder.createRenderSetup());
        }));
        return Map.copyOf(map);
    });

    private static Matrix4f buildSwirlMatrix() {
        long millis = Util.getMillis();
        float horizontal = (float) (millis * 8L) / 110000.0F;
        float vertical = (float) (millis * 8L) / 60000.0F;
        Matrix4f transformation = new Matrix4f().setTranslation(-horizontal, vertical, 0.0F);
        transformation.rotateZ(Math.sin((float) millis / 2000.0f) / 18).scale(1.2f);
        float seconds = (float) ((millis % 600000L) / 1000.0);
        transformation.m32(seconds);
        return transformation;
    }

    public static Map<String, ShaderRenderType> getRenderTypes() {
        return RENDER_TYPES;
    }

    public static ShaderRenderType getRenderType(String name) {
        return RENDER_TYPES.get(name);
    }

    private DireRenderTypes() {
    }

    public static class ShaderRenderType {
        private final String name;
        private final BiFunction<List<ShaderTexture>, ShaderRenderType, RenderType> builder;

        public ShaderRenderType(String name, BiFunction<List<ShaderTexture>, ShaderRenderType, RenderType> builder) {
            this.name = name;
            this.builder = Util.memoize(builder);
        }

        public RenderType using(List<ShaderTexture> textures) {
            return builder.apply(textures, this);
        }

        public String formattedName() {
            return "%s_%s".formatted(JustDireThings.MODID, name);
        }

        public String name() {
            return name;
        }
    }
}
