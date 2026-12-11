package com.itmecasey.torchesremastered.neoforge;

import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class NeoForgePlatformBridge implements PlatformBridge {

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        NeoForgeHooks.sendToClient(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        NeoForgeHooks.sendToServer(payload);
    }

    @Override
    public void sendConfigUpdateToServer(BlockPos pos, TorchSettings settings) {
        TorchType type = TorchType.MOB_TORCH;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof UtilityTorchBlockEntity be) {
            type = be.getTorchType();
        }
        sendToServer(new TorchesPayloads.UpdateConfigPayload(pos, type, settings));
    }
}
