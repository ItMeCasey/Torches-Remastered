package com.itmecasey.torchesremastered.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Prevents overlapping Chrono Torches from double-accelerating the same block position
 * within the same server game tick.
 */
public final class TickDeduplicator {
    private long currentTick = Long.MIN_VALUE;
    private final Map<String, Set<Long>> acceleratedByDimension = new HashMap<>();

    /**
     * Attempts to claim {@code packedPos} for acceleration in {@code dimensionId} on {@code gameTick}.
     *
     * @return {@code true} if this position has not yet been accelerated this tick; {@code false} otherwise.
     */
    public boolean tryClaim(String dimensionId, long gameTick, long packedPos) {
        if (gameTick != currentTick) {
            currentTick = gameTick;
            acceleratedByDimension.clear();
        }
        Set<Long> positions = acceleratedByDimension.computeIfAbsent(dimensionId, k -> new HashSet<>());
        return positions.add(packedPos);
    }

    public void clear() {
        currentTick = Long.MIN_VALUE;
        acceleratedByDimension.clear();
    }
}
