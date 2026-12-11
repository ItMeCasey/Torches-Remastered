package com.itmecasey.torchesremastered.neoforge;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class NeoForgeHooks {

    private NeoForgeHooks() {}

    public static boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static void registerRenderHook() {
        NeoForge.EVENT_BUS.addListener(NeoForgeHooks::onRenderLevel);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> BoundsPreviewTracker.clear());
    }

    private static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        VersionBootstrap.renderBounds(
            event.getPoseStack(),
            VersionBridge.Holder.get().getMainCamera(Minecraft.getInstance())
        );
    }

    public static void registerSpawnHook() {
        NeoForge.EVENT_BUS.addListener(NeoForgeHooks::onSpawnCheck);
    }

    private static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() != EntitySpawnReason.NATURAL) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            var entity = event.getEntity();
            String entityId = VersionBridge.Holder.get().getEntityTypeId(entity.getType());
            if (TorchWorldTracker.shouldBlockNaturalSpawn(
                serverLevel,
                entity.getType().getCategory(),
                entityId,
                event.getX(),
                event.getY(),
                event.getZ()
            )) {
                event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
            }
        }
    }

    public static BlockEntityType<UtilityTorchBlockEntity> createBlockEntityType(Block[] validBlocks) {
        return new BlockEntityType<>(
            VersionBridge.Holder.get()::createTorchBlockEntityFromState,
            java.util.Set.of(validBlocks)
        );
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }
}
