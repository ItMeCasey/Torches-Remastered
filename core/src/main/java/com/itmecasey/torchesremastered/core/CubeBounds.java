package com.itmecasey.torchesremastered.core;

/**
 * Exact integer cube bounds centered on a torch block position.
 * <p>
 * Odd sizes (e.g. 3x3x3, 9x9x9) are symmetric: [pos - size/2 .. pos + size/2].
 * Even sizes (e.g. 8x8x8, 16x16x16, 32x32x32, 64x64x64) span exactly {@code size^3} blocks:
 * [pos - size/2 .. pos + size/2 - 1].
 */
public record CubeBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

    public static CubeBounds of(int centerX, int centerY, int centerZ, int cubeSize) {
        int clamped = Math.max(1, cubeSize);
        int neg = clamped / 2;
        int pos = (clamped - 1) / 2;
        return new CubeBounds(
            centerX - neg,
            centerY - neg,
            centerZ - neg,
            centerX + pos,
            centerY + pos,
            centerZ + pos
        );
    }

    public boolean containsBlock(int x, int y, int z) {
        return x >= minX && x <= maxX
            && y >= minY && y <= maxY
            && z >= minZ && z <= maxZ;
    }

    public boolean containsEntity(double x, double y, double z) {
        return x >= minX && x < (maxX + 1.0)
            && y >= minY && y < (maxY + 1.0)
            && z >= minZ && z < (maxZ + 1.0);
    }

    public int sizeX() {
        return maxX - minX + 1;
    }

    public int sizeY() {
        return maxY - minY + 1;
    }

    public int sizeZ() {
        return maxZ - minZ + 1;
    }
}
