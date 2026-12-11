package com.itmecasey.torchesremastered.client;

import com.itmecasey.torchesremastered.core.CubeBounds;
import com.itmecasey.torchesremastered.core.TorchType;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side tracker of torches with "Show Bounds Preview" enabled.
 */
public final class BoundsPreviewTracker {
    public record PreviewEntry(BlockPos pos, CubeBounds bounds, int rgb) {}

    private static final Map<BlockPos, PreviewEntry> ENTRIES = new ConcurrentHashMap<>();

    private BoundsPreviewTracker() {}

    public static void update(BlockPos pos, TorchType type, int cubeSize, boolean show) {
        if (!show) {
            ENTRIES.remove(pos);
            return;
        }
        CubeBounds bounds = CubeBounds.of(pos.getX(), pos.getY(), pos.getZ(), cubeSize);
        ENTRIES.put(pos.immutable(), new PreviewEntry(pos.immutable(), bounds, type.accentRgb()));
    }

    public static void remove(BlockPos pos) {
        ENTRIES.remove(pos);
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static List<PreviewEntry> snapshot() {
        return new ArrayList<>(ENTRIES.values());
    }
}
