package com.itmecasey.torchesremastered.version;

import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.v26_2.BoundsRenderer262;
import com.itmecasey.torchesremastered.v26_2.VersionBridge262;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge262());
    }

    public static void renderBounds(PoseStack poseStack, Camera camera) {
        BoundsRenderer262.render(poseStack, camera);
    }
}
