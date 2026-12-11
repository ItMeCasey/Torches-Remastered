package com.itmecasey.torchesremastered.v26_x;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.FilterMode;
import com.itmecasey.torchesremastered.core.RedstoneMode;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Arrays;

public final class UtilityTorchBlockEntity26x extends UtilityTorchBlockEntity {

    public UtilityTorchBlockEntity26x(BlockPos pos, BlockState state, TorchType torchType) {
        super(pos, state, torchType);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putString("TorchType", torchType.id());
        out.putBoolean("Enabled", settings.isEnabled());
        out.putInt("CubeSize", settings.getCubeSize());
        out.putInt("TickMultiplier", settings.getTickMultiplier());
        out.putString("RedstoneMode", settings.getRedstoneMode().name());
        out.putBoolean("ShowBounds", settings.isShowBoundsPreview());
        out.putString("FilterMode", settings.getFilterMode().name());
        out.putString("EntityFilterCsv", String.join(",", settings.getEntityFilter()));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        this.torchType = TorchType.byId(in.getStringOr("TorchType", torchType.id()));
        settings.setEnabled(in.getBooleanOr("Enabled", true));
        settings.setCubeSize(torchType, in.getIntOr("CubeSize", torchType.defaultSize()));
        settings.setTickMultiplier(in.getIntOr("TickMultiplier", 2), TorchesConfig.get().clampedMaxTickMultiplier());
        settings.setRedstoneMode(RedstoneMode.byName(in.getStringOr("RedstoneMode", RedstoneMode.IGNORE.name())));
        settings.setShowBoundsPreview(in.getBooleanOr("ShowBounds", false));
        settings.setFilterMode(FilterMode.byName(in.getStringOr("FilterMode", FilterMode.BLOCK_ALL_EXCEPT.name())));
        String csv = in.getStringOr("EntityFilterCsv", "");
        if (csv.isEmpty()) {
            settings.setEntityFilter(java.util.List.of());
        } else {
            settings.setEntityFilter(Arrays.asList(csv.split(",")));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
