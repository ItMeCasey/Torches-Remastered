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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

public final class ForgeHooks {
    private static SimpleChannel channel;

    private ForgeHooks() {}

    public static BlockEntityType<UtilityTorchBlockEntity> createBlockEntityType(Block[] validBlocks) {
        return BlockEntityType.Builder.of(
            VersionBridge.Holder.get()::createTorchBlockEntityFromState,
            validBlocks
        ).build(null);
    }

    public static void registerModBus(
        FMLJavaModLoadingContext context,
        DeferredRegister<Block> blocks,
        DeferredRegister<Item> items,
        DeferredRegister<BlockEntityType<?>> blockEntities
    ) {
        IEventBus modBus = context.getModEventBus();
        blocks.register(modBus);
        items.register(modBus);
        blockEntities.register(modBus);
        modBus.addListener(ForgeHooks::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            for (TorchType type : TorchType.values()) {
                event.accept(TorchesRegistry.item(type));
            }
        }
    }

    public static void registerCommon() {
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, "main"))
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

        MinecraftForge.EVENT_BUS.register(ForgeHooks.class);
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        TorchWorldTracker.clearAll();
    }

    @SubscribeEvent
    public static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) {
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
                event.setResult(Event.Result.DENY);
            }
        }
    }

    public static final class ClientEvents {
        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                Object raw = event.getPoseStack();
                PoseStack ps;
                if (raw instanceof PoseStack stack) {
                    ps = stack;
                } else if (raw instanceof Matrix4f mat) {
                    ps = new PoseStack();
                    ps.mulPose(mat);
                } else {
                    ps = new PoseStack();
                }
                VersionBootstrap.renderBounds(ps, event.getCamera());
            }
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
