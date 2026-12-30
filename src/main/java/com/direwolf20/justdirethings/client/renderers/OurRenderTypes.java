package com.direwolf20.justdirethings.client.renderers;

import com.direwolf20.justdirethings.JustDireThings;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public final class OurRenderTypes {

    // Custom pipelines are not precompiled; the pipeline cache compiles them on first use.
    private static RenderPipeline.Builder blockBuilder() {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                .withVertexBinding(0, DefaultVertexFormat.BLOCK)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexShader("core/block")
                .withFragmentShader("core/block")
                .withColorTargetState(ColorTargetState.DEFAULT);
    }

    public static final RenderPipeline ORE_XRAY_PIPELINE = blockBuilder()
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/ore_xray"))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN, false))
            .build();

    public static final RenderPipeline RENDER_BLOCK_BACKFACE_PIPELINE = blockBuilder()
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/render_block_backface"))
            .withCull(false)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, true))
            .build();

    public static final RenderPipeline GOO_PATTERN_PIPELINE = blockBuilder()
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/goo_pattern"))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
            .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
            .build();

    public static final RenderPipeline TRIANGLE_STRIP_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/triangle_strip"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/gui")
            .withFragmentShader("core/gui")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
            .build();

    public static final GuiPipeline TRIANGLE_STRIP_GUI = GuiPipeline.of(() -> TRIANGLE_STRIP_PIPELINE);

    public static final RenderPipeline PORTAL_FRAME_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/portal_frame"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
            .build();

    public static final RenderPipeline ALWAYS_VISIBLE_PARTICLE_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "pipeline/always_visible_particle"))
            .withVertexShader("core/particle")
            .withFragmentShader("core/particle")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build();

    public static final RenderType OreXRAY = RenderType.create("OreXRAY",
            RenderSetup.nonOitBuilder(ORE_XRAY_PIPELINE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()
                    .createRenderSetup());

    public static final RenderType RenderBlockBackface = RenderType.create("GadgetRenderBlockBackface",
            RenderSetup.nonOitBuilder(RENDER_BLOCK_BACKFACE_PIPELINE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                    .useLightmap()
                    .useOverlay()
                    .createRenderSetup());

    public static final RenderType GooPattern = RenderType.create("GooPattern",
            RenderSetup.nonOitBuilder(GOO_PATTERN_PIPELINE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                    .useLightmap()
                    .createRenderSetup());

    public static final RenderType SolidBoxArea = RenderType.create("SolidBoxArea",
            RenderSetup.builder(OurRenderTypes::debugQuads)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    public static final RenderType SolidBoxAreaOpaque = RenderType.create("SolidBoxAreaOpaque",
            RenderSetup.builder(OurRenderTypes::debugQuads)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    public static final RenderType TRANSPARENT_BOX = RenderType.create("transparent_box",
            RenderSetup.builder(OurRenderTypes::debugQuads)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .sortOnUpload()
                    .createRenderSetup());

    public static final RenderType PORTAL_FRAME = RenderType.create("portal_frame",
            RenderSetup.nonOitBuilder(PORTAL_FRAME_PIPELINE)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    public static final RenderType TRIANGLE_STRIP = RenderType.create("triangle_strip",
            RenderSetup.nonOitBuilder(TRIANGLE_STRIP_PIPELINE)
                    .createRenderSetup());

    public static final RenderType RenderBlockFade = RenderType.create("RenderBlockFade",
            RenderSetup.builder(stage -> RenderPipelines.block(
                            new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.TRANSLUCENT, stage)))
                    .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                    .useLightmap()
                    .useOverlay()
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    public static final RenderType RenderBlockFadeNoCull = RenderType.create("GadgetRenderBlockFadeNoCull",
            RenderSetup.nonOitBuilder(RENDER_BLOCK_BACKFACE_PIPELINE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                    .useLightmap()
                    .useOverlay()
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    private static RenderPipeline debugQuads(OitStage stage) {
        return RenderPipelines.debugPrimitive(
                new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, stage));
    }

    public static RenderType lines() {
        return RenderTypes.lines();
    }

    public static final RenderType LINES = RenderTypes.lines();

    private OurRenderTypes() {
    }
}
