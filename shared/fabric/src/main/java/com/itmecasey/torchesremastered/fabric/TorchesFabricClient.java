package com.itmecasey.torchesremastered.fabric;

import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class TorchesFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricHooks.registerClientRender();

        ClientPlayNetworking.registerGlobalReceiver(
            TorchesPayloads.OpenConfigPayload.TYPE,
            (payload, context) -> TorchesPayloads.handleOpenConfigClient(payload)
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BoundsPreviewTracker.clear());
    }
}
