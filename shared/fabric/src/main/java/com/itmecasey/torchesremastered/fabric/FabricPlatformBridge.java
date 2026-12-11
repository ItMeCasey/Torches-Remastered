package com.itmecasey.torchesremastered.fabric;

import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class FabricPlatformBridge implements PlatformBridge {

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    @Override
    public void sendConfigUpdateToServer(BlockPos pos, TorchSettings settings) {
        TorchType type = TorchType.MOB_TORCH;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity be) {
            type = be.getTorchType();
        }
        sendToServer(new TorchesPayloads.UpdateConfigPayload(pos, type, settings));
    }
}
