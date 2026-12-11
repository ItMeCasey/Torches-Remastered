package com.itmecasey.torchesremastered.platform;

import com.itmecasey.torchesremastered.core.TorchSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Isolates Fabric, Forge, and NeoForge loader differences.
 */
public interface PlatformBridge {

    final class Holder {
        private static PlatformBridge instance;

        private Holder() {}

        public static void set(PlatformBridge bridge) {
            instance = bridge;
        }

        public static PlatformBridge get() {
            if (instance == null) {
                throw new IllegalStateException("PlatformBridge not initialized!");
            }
            return instance;
        }
    }

    void sendToClient(ServerPlayer player, CustomPacketPayload payload);

    void sendToServer(CustomPacketPayload payload);

    void sendConfigUpdateToServer(BlockPos pos, TorchSettings settings);
}
