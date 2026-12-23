package com.itmecasey.torchesremastered.forge;

import com.itmecasey.torchesremastered.TorchesConstants;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.client.BoundsPreviewTracker;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

@Mod.EventBusSubscriber(modid = TorchesConstants.MOD_ID)
public final class ForgeHooks {
    private static SimpleChannel channel;

    private ForgeHooks() {}

    public static BlockEntityType<UtilityTorchBlockEntity> createBlockEntityType(Block[] validBlocks) {
        return new BlockEntityType<>(
            VersionBridge.Holder.get()::createTorchBlockEntityFromState,
            java.util.Set.of(validBlocks)
        );
    }

    public static void registerModBus(
        FMLJavaModLoadingContext context,
        DeferredRegister<Block> blocks,
        DeferredRegister<Item> items,
        DeferredRegister<BlockEntityType<?>> blockEntities
    ) {
        var modBusGroup = context.getModBusGroup();
        blocks.register(modBusGroup);
        items.register(modBusGroup);
        blockEntities.register(modBusGroup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(CreativeTab::build);
    }

    // Kept off ForgeHooks: it is an event subscriber class, and Forge's strict checks reject any method there
    // that takes an event without @SubscribeEvent.
    private static final class CreativeTab {
        static void build(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                for (TorchType type : TorchType.values()) {
                    event.accept(TorchesRegistry.item(type));
                }
            }
        }
    }

    public static void registerCommon() {
        channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath(TorchesConstants.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

        channel.messageBuilder(TorchesPayloads.OpenConfigPayload.class, 0)
            .encoder((p, buf) -> TorchesPayloads.OpenConfigPayload.CODEC.encode(buf, p))
            .decoder(buf -> TorchesPayloads.OpenConfigPayload.CODEC.decode(buf))
            .consumerMainThread((p, ctx) -> TorchesPayloads.handleOpenConfigClient(p))
            .add();

        channel.messageBuilder(TorchesPayloads.UpdateConfigPayload.class, 1)
            .encoder((p, buf) -> TorchesPayloads.UpdateConfigPayload.CODEC.encode(buf, p))
            .decoder(buf -> TorchesPayloads.UpdateConfigPayload.CODEC.decode(buf))
            .consumerMainThread((p, ctx) -> {
                ServerPlayer sp = ctx.getSender();
                if (sp != null) {
                    TorchesPayloads.handleUpdateConfigServer(sp, p);
                }
            })
            .add();
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
        // Registered via @Mod.EventBusSubscriber on ClientEvents
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        TorchWorldTracker.clearAll();
    }

    @SubscribeEvent
    public static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnReason() != EntitySpawnReason.NATURAL) {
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
                event.setResult(Result.DENY);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = TorchesConstants.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static boolean onRenderHighlight(RenderHighlightEvent.Block event) {
            event.setCustomRenderer((source, stack, translucent, state) -> {
                if (!translucent) {
                    VersionBootstrap.renderBounds(stack, event.getCamera());
                }
            });
            return false;
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            BoundsPreviewTracker.clear();
        }
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.PLAYER.with(player));
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.SERVER.noArg());
        }
    }
}
