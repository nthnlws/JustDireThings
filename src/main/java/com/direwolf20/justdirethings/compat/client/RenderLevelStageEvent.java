package com.direwolf20.justdirethings.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;

public class RenderLevelStageEvent {
    private final PoseStack poseStack;

    public RenderLevelStageEvent(PoseStack poseStack) {
        this.poseStack = poseStack;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public static class AfterTranslucentBlocks extends RenderLevelStageEvent {
        public AfterTranslucentBlocks(PoseStack poseStack) {
            super(poseStack);
        }
    }
}
