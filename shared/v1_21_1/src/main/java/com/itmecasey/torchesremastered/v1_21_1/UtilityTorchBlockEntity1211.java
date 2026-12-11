package com.itmecasey.torchesremastered.v1_21_1;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.FilterMode;
import com.itmecasey.torchesremastered.core.RedstoneMode;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class UtilityTorchBlockEntity1211 extends UtilityTorchBlockEntity {

    public UtilityTorchBlockEntity1211(BlockPos pos, BlockState state, TorchType torchType) {
        super(pos, state, torchType);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("TorchType", torchType.id());
        tag.putBoolean("Enabled", settings.isEnabled());
        tag.putInt("CubeSize", settings.getCubeSize());
        tag.putInt("TickMultiplier", settings.getTickMultiplier());
        tag.putString("RedstoneMode", settings.getRedstoneMode().name());
        tag.putBoolean("ShowBounds", settings.isShowBoundsPreview());
        tag.putString("FilterMode", settings.getFilterMode().name());

        ListTag list = new ListTag();
        for (String entry : settings.getEntityFilter()) {
            list.add(StringTag.valueOf(entry));
        }
        tag.put("EntityFilter", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("TorchType")) {
            this.torchType = TorchType.byId(tag.getString("TorchType"));
        }
        if (tag.contains("Enabled")) {
            settings.setEnabled(tag.getBoolean("Enabled"));
        }
        if (tag.contains("CubeSize")) {
            settings.setCubeSize(torchType, tag.getInt("CubeSize"));
        }
        if (tag.contains("TickMultiplier")) {
            settings.setTickMultiplier(tag.getInt("TickMultiplier"), TorchesConfig.get().clampedMaxTickMultiplier());
        }
        if (tag.contains("RedstoneMode")) {
            settings.setRedstoneMode(RedstoneMode.byName(tag.getString("RedstoneMode")));
        }
        if (tag.contains("ShowBounds")) {
            settings.setShowBoundsPreview(tag.getBoolean("ShowBounds"));
        }
        if (tag.contains("FilterMode")) {
            settings.setFilterMode(FilterMode.byName(tag.getString("FilterMode")));
        }
        if (tag.contains("EntityFilter", Tag.TAG_LIST)) {
            ListTag list = tag.getList("EntityFilter", Tag.TAG_STRING);
            List<String> entries = new ArrayList<>(list.size());
            for (int i = 0; i < list.size(); i++) {
                entries.add(list.getString(i));
            }
            settings.setEntityFilter(entries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
