package com.itmecasey.torchesremastered.world;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.CubeBounds;
import com.itmecasey.torchesremastered.core.TickDeduplicator;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-dimension spatial registry of active utility torches and non-stacking tick deduplicator.
 */
public final class TorchWorldTracker {
    private static final Map<String, Map<BlockPos, UtilityTorchBlockEntity>> BY_DIMENSION = new ConcurrentHashMap<>();
    private static final TickDeduplicator TICK_DEDUPLICATOR = new TickDeduplicator();

    private TorchWorldTracker() {}

    public static void register(UtilityTorchBlockEntity be) {
        if (be.getLevel() == null || be.getLevel().isClientSide()) {
            return;
        }
        String dim = VersionBridge.Holder.get().getDimensionId(be.getLevel());
        BY_DIMENSION.computeIfAbsent(dim, k -> new ConcurrentHashMap<>())
            .put(be.getBlockPos().immutable(), be);
    }

    public static void unregister(UtilityTorchBlockEntity be) {
        if (be.getLevel() == null) {
            return;
        }
        String dim = VersionBridge.Holder.get().getDimensionId(be.getLevel());
        Map<BlockPos, UtilityTorchBlockEntity> map = BY_DIMENSION.get(dim);
        if (map != null) {
            map.remove(be.getBlockPos(), be);
        }
    }

    public static void clearAll() {
        BY_DIMENSION.clear();
        TICK_DEDUPLICATOR.clear();
    }

    public static boolean tryClaimTickAcceleration(ServerLevel level, BlockPos pos) {
        String dim = VersionBridge.Holder.get().getDimensionId(level);
        return TICK_DEDUPLICATOR.tryClaim(dim, level.getGameTime(), pos.asLong());
    }

    /**
     * Checks whether a natural spawn at (x, y, z) in {@code level} should be blocked by any active torch.
     */
    public static boolean shouldBlockNaturalSpawn(
        ServerLevel level,
        MobCategory category,
        String entityId,
        double x,
        double y,
        double z
    ) {
        String dim = VersionBridge.Holder.get().getDimensionId(level);
        Map<BlockPos, UtilityTorchBlockEntity> torches = BY_DIMENSION.get(dim);
        if (torches == null || torches.isEmpty()) {
            return false;
        }

        VersionBridge bridge = VersionBridge.Holder.get();
        boolean isHostile = bridge.isHostileCategory(category);
        boolean isCreature = bridge.isCreatureCategory(category);
        if (!isHostile && !isCreature) {
            return false;
        }

        for (UtilityTorchBlockEntity be : torches.values()) {
            if (be.isRemoved() || !be.getTorchType().isSpawnBlocker()) {
                continue;
            }
            CubeBounds bounds = be.getActiveBounds();
            if (!bounds.containsEntity(x, y, z)) {
                continue;
            }
            if (be.getSettings().shouldBlockSpawn(
                be.getTorchType(),
                be.hasRedstoneSignal(),
                isHostile,
                isCreature,
                entityId
            )) {
                return true;
            }
        }
        return false;
    }
}
