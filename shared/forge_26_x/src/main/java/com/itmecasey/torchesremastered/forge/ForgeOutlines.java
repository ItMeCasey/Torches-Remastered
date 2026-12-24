package com.itmecasey.torchesremastered.forge;

import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.client.BoundsRendererCommon;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The outlines on Forge 26.1.2, drawn with vanilla {@link Gizmos}. */
public final class ForgeOutlines {

    private ForgeOutlines() {}

    public static void render(Camera camera) {
        List<BoundsPreviewTracker.PreviewEntry> entries = BoundsPreviewTracker.snapshot();
        if (entries.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        for (BoundsPreviewTracker.PreviewEntry entry : entries) {
            int argb = 0xD9000000 | (entry.rgb() & 0x00FFFFFF);
            BoundsRendererCommon.emitBox(entry.bounds(), entry.rgb(), 0.85f,
                (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) ->
                    Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), argb, 2.0f));
        }
    }
}
