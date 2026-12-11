package com.itmecasey.torchesremastered.client;

import com.itmecasey.torchesremastered.core.FilterMode;
import com.itmecasey.torchesremastered.core.RedstoneMode;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shared UI state model for the Shift+Right-Click modern configuration screen.
 */
public final class TorchConfigScreenModel {
    private final BlockPos pos;
    private final TorchType torchType;
    private final TorchSettings settings;
    private final boolean hasSignal;
    private final List<String> allEntities;
    private String filterSearch = "";

    public TorchConfigScreenModel(BlockPos pos, TorchType torchType, TorchSettings settings, boolean hasSignal) {
        this.pos = pos;
        this.torchType = torchType;
        this.settings = settings.copy();
        this.hasSignal = hasSignal;
        this.allEntities = VersionBridge.Holder.get().getAllEntityTypeIds();
    }

    public BlockPos pos() {
        return pos;
    }

    public TorchType torchType() {
        return torchType;
    }

    public TorchSettings settings() {
        return settings;
    }

    public boolean hasSignal() {
        return hasSignal;
    }

    public void toggleEnabled() {
        settings.setEnabled(!settings.isEnabled());
    }

    public void cycleCubeSize() {
        settings.setCubeSize(torchType, torchType.nextSize(settings.getCubeSize()));
    }

    public void setCubeSize(int size) {
        settings.setCubeSize(torchType, size);
    }

    public void cycleTickMultiplier() {
        int max = TorchesConfig.get().clampedMaxTickMultiplier();
        int cur = settings.getTickMultiplier();
        int next = cur + 2;
        if (next > max) {
            next = 2;
        }
        settings.setTickMultiplier(next, max);
    }

    public void setTickMultiplier(int mult) {
        settings.setTickMultiplier(mult, TorchesConfig.get().clampedMaxTickMultiplier());
    }

    public void cycleRedstoneMode() {
        settings.setRedstoneMode(settings.getRedstoneMode().next());
    }

    public void setRedstoneMode(RedstoneMode mode) {
        settings.setRedstoneMode(mode);
    }

    public void toggleBoundsPreview() {
        settings.setShowBoundsPreview(!settings.isShowBoundsPreview());
    }

    public void cycleFilterMode() {
        settings.setFilterMode(settings.getFilterMode().next());
    }

    public void setFilterSearch(String query) {
        this.filterSearch = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    public List<String> matchingSuggestions() {
        if (filterSearch.isEmpty()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String id : allEntities) {
            if (id.contains(filterSearch) && !settings.getEntityFilter().contains(id)) {
                out.add(id);
                if (out.size() >= 5) {
                    break;
                }
            }
        }
        return out;
    }

    public boolean addFilterEntry(String id) {
        return settings.addFilterEntry(id);
    }

    public boolean removeFilterEntry(String id) {
        return settings.removeFilterEntry(id);
    }

    public void saveAndSync() {
        BoundsPreviewTracker.update(pos, torchType, settings.getCubeSize(), settings.isShowBoundsPreview());
        PlatformBridge.Holder.get().sendConfigUpdateToServer(pos, settings);
    }

    public String sizeLabel() {
        int s = settings.getCubeSize();
        return s + "x" + s + "x" + s;
    }

    public String statusSummary() {
        if (!settings.isEnabled()) {
            return "Disabled";
        }
        if (!settings.getRedstoneMode().isActive(hasSignal)) {
            return "Paused (Redstone)";
        }
        return "Active";
    }

    public FilterMode filterMode() {
        return settings.getFilterMode();
    }

    public RedstoneMode redstoneMode() {
        return settings.getRedstoneMode();
    }
}
