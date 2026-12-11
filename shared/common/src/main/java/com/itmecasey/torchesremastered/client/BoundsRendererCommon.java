package com.itmecasey.torchesremastered.client;

import com.itmecasey.torchesremastered.core.CubeBounds;

/**
 * Emits 12 wireframe box edges for a {@link CubeBounds} region.
 */
public final class BoundsRendererCommon {

    @FunctionalInterface
    public interface LineConsumer {
        void line(float x1, float y1, float z1, float x2, float y2, float z2,
                  float nx, float ny, float nz, float r, float g, float b, float a);
    }

    private BoundsRendererCommon() {}

    public static void emitBox(CubeBounds b, int rgb, float alpha, LineConsumer out) {
        float x0 = b.minX() - 0.01f;
        float y0 = b.minY() - 0.01f;
        float z0 = b.minZ() - 0.01f;
        float x1 = b.maxX() + 1.01f;
        float y1 = b.maxY() + 1.01f;
        float z1 = b.maxZ() + 1.01f;

        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float bl = (rgb & 0xFF) / 255.0f;

        // Bottom rectangle
        out.line(x0, y0, z0, x1, y0, z0, 1, 0, 0, r, g, bl, alpha);
        out.line(x1, y0, z0, x1, y0, z1, 0, 0, 1, r, g, bl, alpha);
        out.line(x1, y0, z1, x0, y0, z1, -1, 0, 0, r, g, bl, alpha);
        out.line(x0, y0, z1, x0, y0, z0, 0, 0, -1, r, g, bl, alpha);

        // Top rectangle
        out.line(x0, y1, z0, x1, y1, z0, 1, 0, 0, r, g, bl, alpha);
        out.line(x1, y1, z0, x1, y1, z1, 0, 0, 1, r, g, bl, alpha);
        out.line(x1, y1, z1, x0, y1, z1, -1, 0, 0, r, g, bl, alpha);
        out.line(x0, y1, z1, x0, y1, z0, 0, 0, -1, r, g, bl, alpha);

        // Vertical pillars
        out.line(x0, y0, z0, x0, y1, z0, 0, 1, 0, r, g, bl, alpha);
        out.line(x1, y0, z0, x1, y1, z0, 0, 1, 0, r, g, bl, alpha);
        out.line(x1, y0, z1, x1, y1, z1, 0, 1, 0, r, g, bl, alpha);
        out.line(x0, y0, z1, x0, y1, z1, 0, 1, 0, r, g, bl, alpha);
    }
}
