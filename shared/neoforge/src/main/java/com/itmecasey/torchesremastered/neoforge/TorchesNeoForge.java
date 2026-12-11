package com.itmecasey.torchesremastered.neoforge;

import com.itmecasey.torchesremastered.TorchesConstants;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

@Mod(TorchesConstants.MOD_ID)
public final class TorchesNeoForge {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TorchesConstants.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TorchesConstants.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TorchesConstants.MOD_ID);

    public TorchesNeoForge(IEventBus modBus) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new NeoForgePlatformBridge());
        TorchesConfig.load(FMLPaths.CONFIGDIR.get().resolve("torchesremastered.json"));

        Map<TorchType, DeferredBlock<Block>> standingMap = new EnumMap<>(TorchType.class);
        Map<TorchType, DeferredBlock<Block>> wallMap = new EnumMap<>(TorchType.class);

        for (TorchType type : TorchType.values()) {
            DeferredBlock<Block> standing = BLOCKS.register(type.id(), () -> TorchesRegistry.createStandingBlock(type));
            DeferredBlock<Block> wall = BLOCKS.register(type.wallId(), () -> TorchesRegistry.createWallBlock(type, standing.get()));
            DeferredItem<Item> item = ITEMS.register(type.id(), () -> TorchesRegistry.createTorchItem(type, standing.get(), wall.get()));

            standingMap.put(type, standing);
            wallMap.put(type, wall);
            TorchesRegistry.registerStandingBlock(type, standing);
            TorchesRegistry.registerWallBlock(type, wall);
            TorchesRegistry.registerItem(type, item);
        }

        DeferredHolder<BlockEntityType<?>, BlockEntityType<UtilityTorchBlockEntity>> beHolder =
            BLOCK_ENTITIES.register("utility_torch", () -> {
                Block[] valid = new Block[TorchType.values().length * 2];
                int idx = 0;
                for (TorchType type : TorchType.values()) {
                    valid[idx++] = standingMap.get(type).get();
                    valid[idx++] = wallMap.get(type).get();
                }
                return NeoForgeHooks.createBlockEntityType(valid);
            });
        TorchesRegistry.registerBlockEntityType(beHolder);

        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);

        modBus.addListener(this::onRegisterPayloads);
        modBus.addListener(this::onBuildCreativeTab);

        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> TorchWorldTracker.clearAll());
        NeoForgeHooks.registerSpawnHook();
        if (NeoForgeHooks.isClient()) {
            NeoForgeHooks.registerRenderHook();
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
            TorchesPayloads.OpenConfigPayload.TYPE,
            TorchesPayloads.OpenConfigPayload.CODEC,
            (payload, ctx) -> ctx.enqueueWork(() -> TorchesPayloads.handleOpenConfigClient(payload))
        );
        registrar.playToServer(
            TorchesPayloads.UpdateConfigPayload.TYPE,
            TorchesPayloads.UpdateConfigPayload.CODEC,
            (payload, ctx) -> ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp) {
                    TorchesPayloads.handleUpdateConfigServer(sp, payload);
                }
            })
        );
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            for (TorchType type : TorchType.values()) {
                event.accept(TorchesRegistry.item(type));
            }
        }
    }
}
