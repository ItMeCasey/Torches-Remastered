package com.itmecasey.torchesremastered.block;

import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Wall-mounted colorized utility torch with Shift+Right-Click configuration GUI.
 */
public class UtilityWallTorchBlock extends WallTorchBlock implements EntityBlock {
    private final TorchType torchType;

    public UtilityWallTorchBlock(TorchType torchType, Properties properties) {
        super(ParticleTypes.FLAME, properties);
        this.torchType = torchType;
    }

    public TorchType getTorchType() {
        return torchType;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VersionBridge.Holder.get().createTorchBlockEntity(pos, state, torchType);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != TorchesRegistry.blockEntityType()) {
            return null;
        }
        return (lvl, p, st, be) -> UtilityTorchBlockEntity.tick(lvl, p, st, (UtilityTorchBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (level.getBlockEntity(pos) instanceof UtilityTorchBlockEntity be) {
                PlatformBridge.Holder.get().sendToClient(sp, new TorchesPayloads.OpenConfigPayload(
                    pos,
                    be.getTorchType(),
                    be.getSettings().copy(),
                    be.hasRedstoneSignal()
                ));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction dir = state.getValue(FACING).getOpposite();
        double x = pos.getX() + 0.5 + 0.27 * dir.getStepX();
        double y = pos.getY() + 0.92;
        double z = pos.getZ() + 0.5 + 0.27 * dir.getStepZ();
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
        VersionBridge.Holder.get().spawnTorchParticle(level, x, y, z, torchType.accentRgb());
    }
}
