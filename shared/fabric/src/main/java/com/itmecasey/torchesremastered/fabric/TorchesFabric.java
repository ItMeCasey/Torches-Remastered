package com.itmecasey.torchesremastered.fabric;

import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public final class TorchesFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new FabricPlatformBridge());
        TorchesConfig.load(FabricLoader.getInstance().getConfigDir().resolve("torchesremastered.json"));

        FabricHooks.registerContent();
        FabricHooks.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(
            TorchesPayloads.UpdateConfigPayload.TYPE,
            (payload, context) -> context.server().execute(() ->
                TorchesPayloads.handleUpdateConfigServer(context.player(), payload))
        );

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> TorchWorldTracker.clearAll());
    }
}
