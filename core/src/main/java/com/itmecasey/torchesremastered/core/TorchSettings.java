package com.itmecasey.torchesremastered.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Mutable per-torch configuration synced between server BlockEntity and client GUI.
 */
public final class TorchSettings {
    private boolean enabled;
    private int cubeSize;
    private int tickMultiplier;
    private RedstoneMode redstoneMode;
    private boolean showBoundsPreview;
    private FilterMode filterMode;
    private final List<String> entityFilter;

    public TorchSettings(TorchType type) {
        this.enabled = true;
        this.cubeSize = type.defaultSize();
        this.tickMultiplier = 2;
        this.redstoneMode = RedstoneMode.IGNORE;
        this.showBoundsPreview = false;
        this.filterMode = FilterMode.BLOCK_ALL_EXCEPT;
        this.entityFilter = new ArrayList<>();
    }

    public TorchSettings copy() {
        TorchSettings copy = new TorchSettings(TorchType.MOB_TORCH);
        copy.enabled = this.enabled;
        copy.cubeSize = this.cubeSize;
        copy.tickMultiplier = this.tickMultiplier;
        copy.redstoneMode = this.redstoneMode;
        copy.showBoundsPreview = this.showBoundsPreview;
        copy.filterMode = this.filterMode;
        copy.entityFilter.clear();
        copy.entityFilter.addAll(this.entityFilter);
        return copy;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getCubeSize() {
        return cubeSize;
    }

    public void setCubeSize(TorchType type, int cubeSize) {
        this.cubeSize = type.clampSize(cubeSize);
    }

    public int getTickMultiplier() {
        return tickMultiplier;
    }

    public void setTickMultiplier(int tickMultiplier, int maxAllowed) {
        int cap = Math.max(2, Math.min(16, maxAllowed));
        this.tickMultiplier = Math.max(2, Math.min(cap, tickMultiplier));
    }

    public RedstoneMode getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode redstoneMode) {
        this.redstoneMode = redstoneMode != null ? redstoneMode : RedstoneMode.IGNORE;
    }

    public boolean isShowBoundsPreview() {
        return showBoundsPreview;
    }

    public void setShowBoundsPreview(boolean showBoundsPreview) {
        this.showBoundsPreview = showBoundsPreview;
    }

    public FilterMode getFilterMode() {
        return filterMode;
    }

    public void setFilterMode(FilterMode filterMode) {
        this.filterMode = filterMode != null ? filterMode : FilterMode.BLOCK_ALL_EXCEPT;
    }

    public List<String> getEntityFilter() {
        return Collections.unmodifiableList(entityFilter);
    }

    public void setEntityFilter(List<String> entries) {
        entityFilter.clear();
        if (entries == null) {
            return;
        }
        for (String raw : entries) {
            if (raw != null) {
                String norm = raw.trim().toLowerCase(Locale.ROOT);
                if (!norm.isEmpty() && !entityFilter.contains(norm)) {
                    entityFilter.add(norm);
                }
            }
        }
    }

    public boolean addFilterEntry(String entityId) {
        if (entityId == null) {
            return false;
        }
        String norm = entityId.trim().toLowerCase(Locale.ROOT);
        if (norm.isEmpty() || entityFilter.contains(norm)) {
            return false;
        }
        entityFilter.add(norm);
        return true;
    }

    public boolean removeFilterEntry(String entityId) {
        if (entityId == null) {
            return false;
        }
        return entityFilter.remove(entityId.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Evaluates whether a natural spawn of the given entity should be blocked.
     */
    public boolean shouldBlockSpawn(
        TorchType type,
        boolean hasRedstoneSignal,
        boolean isHostile,
        boolean isCreature,
        String entityId
    ) {
        if (!enabled || !type.isSpawnBlocker() || !redstoneMode.isActive(hasRedstoneSignal)) {
            return false;
        }
        boolean categoryMatches = (type.blocksHostile() && isHostile)
            || (type.blocksCreature() && isCreature);
        if (!categoryMatches) {
            return false;
        }
        String normId = entityId == null ? "" : entityId.trim().toLowerCase(Locale.ROOT);
        boolean inList = entityFilter.contains(normId);
        return switch (filterMode) {
            case BLOCK_ALL_EXCEPT -> !inList;
            case BLOCK_ONLY -> inList;
        };
    }
}
