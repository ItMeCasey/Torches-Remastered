package com.itmecasey.torchesremastered.block;

import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.core.CubeBounds;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Base BlockEntity for all 4 Torches Remastered blocks.
 * Version-specific subclasses implement NBT / ValueInput-ValueOutput serialization.
 */
public abstract class UtilityTorchBlockEntity extends BlockEntity {
    protected TorchType torchType;
    protected TorchSettings settings;
    private boolean registeredInTracker = false;

    protected UtilityTorchBlockEntity(BlockPos pos, BlockState state, TorchType torchType) {
        super(TorchesRegistry.blockEntityType(), pos, state);
        this.torchType = torchType;
        this.settings = new TorchSettings(torchType);
    }

    public TorchType getTorchType() {
        return torchType;
    }

    public TorchSettings getSettings() {
        return settings;
    }

    public CubeBounds getActiveBounds() {
        return CubeBounds.of(
            worldPosition.getX(),
            worldPosition.getY(),
            worldPosition.getZ(),
            settings.getCubeSize()
        );
    }

    public boolean hasRedstoneSignal() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    public boolean isEffectActive() {
        return settings.isEnabled() && settings.getRedstoneMode().isActive(hasRedstoneSignal());
    }

    public void applySettings(TorchSettings incoming) {
        if (incoming == null) {
            return;
        }
        this.settings.setEnabled(incoming.isEnabled());
        this.settings.setCubeSize(torchType, incoming.getCubeSize());
        this.settings.setTickMultiplier(incoming.getTickMultiplier(), TorchesConfig.get().clampedMaxTickMultiplier());
        this.settings.setRedstoneMode(incoming.getRedstoneMode());
        this.settings.setShowBoundsPreview(incoming.isShowBoundsPreview());
        this.settings.setFilterMode(incoming.getFilterMode());
        this.settings.setEntityFilter(incoming.getEntityFilter());
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
            if (level.isClientSide()) {
                BoundsPreviewTracker.update(worldPosition, torchType, settings.getCubeSize(), settings.isShowBoundsPreview());
            }
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        TorchWorldTracker.unregister(this);
        if (level != null && level.isClientSide()) {
            BoundsPreviewTracker.remove(worldPosition);
        }
        registeredInTracker = false;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, UtilityTorchBlockEntity be) {
        if (level.isClientSide()) {
            BoundsPreviewTracker.update(pos, be.torchType, be.settings.getCubeSize(), be.settings.isShowBoundsPreview());
            return;
        }

        if (!be.registeredInTracker) {
            TorchWorldTracker.register(be);
            be.registeredInTracker = true;
        }

        if (be.torchType.isTickAccelerator() && be.isEffectActive() && level instanceof ServerLevel serverLevel) {
            be.accelerateArea(serverLevel, pos);
        }
    }

    @SuppressWarnings("unchecked")
    private void accelerateArea(ServerLevel level, BlockPos center) {
        int extraTicks = Math.max(0, Math.min(TorchesConfig.get().clampedMaxTickMultiplier(), settings.getTickMultiplier()) - 1);
        if (extraTicks == 0) {
            return;
        }

        TorchesConfig cfg = TorchesConfig.get();
        List<String> blacklist = cfg.tickBlockBlacklist;
        VersionBridge bridge = VersionBridge.Holder.get();
        CubeBounds bounds = getActiveBounds();

        for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
            for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
                for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                    if (x == center.getX() && y == center.getY() && z == center.getZ()) {
                        continue;
                    }
                    BlockPos targetPos = new BlockPos(x, y, z);
                    if (!level.isLoaded(targetPos)) {
                        continue;
                    }
                    if (!TorchWorldTracker.tryClaimTickAcceleration(level, targetPos)) {
                        continue;
                    }

                    BlockState targetState = level.getBlockState(targetPos);
                    if (targetState.isAir()) {
                        continue;
                    }
                    String blockId = bridge.getBlockId(targetState.getBlock());
                    if (blacklist.contains(blockId)) {
                        continue;
                    }

                    if (cfg.accelerateBlockEntities && targetState.hasBlockEntity()) {
                        BlockEntity targetBe = level.getBlockEntity(targetPos);
                        if (targetBe != null && !targetBe.isRemoved()) {
                            BlockEntityTicker<BlockEntity> ticker =
                                (BlockEntityTicker<BlockEntity>) targetState.getTicker(level, targetBe.getType());
                            if (ticker != null) {
                                for (int i = 0; i < extraTicks; i++) {
                                    if (targetBe.isRemoved()) {
                                        break;
                                    }
                                    ticker.tick(level, targetPos, targetState, targetBe);
                                }
                            }
                        }
                    }

                    if (cfg.accelerateRandomTicks && targetState.isRandomlyTicking()) {
                        for (int i = 0; i < extraTicks; i++) {
                            bridge.triggerRandomTick(level.getBlockState(targetPos), level, targetPos);
                        }
                    }
                }
            }
        }
    }
}
