package com.direwolf20.justdirethings.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

public class RenderLevelStageEvent {
    private final PoseStack poseStack;

    private final SubmitNodeCollector submitNodeCollector;

    public RenderLevelStageEvent(PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    public static class AfterTranslucentBlocks extends RenderLevelStageEvent {
        public AfterTranslucentBlocks(PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
            super(poseStack, submitNodeCollector);
        }
    }
}
