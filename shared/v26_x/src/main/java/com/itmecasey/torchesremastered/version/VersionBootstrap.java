package com.itmecasey.torchesremastered.version;

import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.v26_x.BoundsRenderer26x;
import com.itmecasey.torchesremastered.v26_x.VersionBridge26x;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge26x());
    }

    public static void renderBounds(PoseStack poseStack, Camera camera) {
        BoundsRenderer26x.render(poseStack, camera);
    }
}
