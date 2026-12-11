package com.itmecasey.torchesremastered.v26_x;

import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.client.BoundsRendererCommon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

public final class BoundsRenderer26x {

    private BoundsRenderer26x() {}

    public static void render(PoseStack poseStack, Camera camera) {
        List<BoundsPreviewTracker.PreviewEntry> entries = BoundsPreviewTracker.snapshot();
        if (entries.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        Vec3 camPos = camera.position();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineBuffer = bufferSource.getBuffer(RenderTypes.lines());

        for (BoundsPreviewTracker.PreviewEntry entry : entries) {
            BoundsRendererCommon.emitBox(entry.bounds(), entry.rgb(), 0.85f,
                (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) -> {
                    lineBuffer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(2.0f);
                    lineBuffer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(2.0f);
                });
        }

        bufferSource.endBatch(RenderTypes.lines());
        poseStack.popPose();
    }
}
