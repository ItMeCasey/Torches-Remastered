package com.itmecasey.torchesremastered.version;

import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.v1_21_1.BoundsRenderer1211;
import com.itmecasey.torchesremastered.v1_21_1.VersionBridge1211;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge1211());
    }

    public static void renderBounds(PoseStack poseStack, Camera camera) {
        BoundsRenderer1211.render(poseStack, camera);
    }
}
