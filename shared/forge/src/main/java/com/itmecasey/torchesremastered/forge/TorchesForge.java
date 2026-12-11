package com.itmecasey.torchesremastered.forge;

import com.itmecasey.torchesremastered.TorchesConstants;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.PlatformBridge;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod(TorchesConstants.MOD_ID)
public final class TorchesForge implements PlatformBridge {
    private static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, TorchesConstants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, TorchesConstants.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TorchesConstants.MOD_ID);

    public TorchesForge(FMLJavaModLoadingContext context) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(this);
        TorchesConfig.load(FMLPaths.CONFIGDIR.get().resolve("torchesremastered.json"));

        Map<TorchType, RegistryObject<Block>> standingMap = new EnumMap<>(TorchType.class);
        Map<TorchType, RegistryObject<Block>> wallMap = new EnumMap<>(TorchType.class);

        for (TorchType type : TorchType.values()) {
            RegistryObject<Block> standing = BLOCKS.register(type.id(), () -> TorchesRegistry.createStandingBlock(type));
            RegistryObject<Block> wall = BLOCKS.register(type.wallId(), () -> TorchesRegistry.createWallBlock(type, standing.get()));
            RegistryObject<Item> item = ITEMS.register(type.id(), () -> TorchesRegistry.createTorchItem(type, standing.get(), wall.get()));

            standingMap.put(type, standing);
            wallMap.put(type, wall);
            TorchesRegistry.registerStandingBlock(type, standing);
            TorchesRegistry.registerWallBlock(type, wall);
            TorchesRegistry.registerItem(type, item);
        }

        RegistryObject<BlockEntityType<UtilityTorchBlockEntity>> beHolder =
            BLOCK_ENTITIES.register("utility_torch", () -> {
                Block[] valid = new Block[TorchType.values().length * 2];
                int idx = 0;
                for (TorchType type : TorchType.values()) {
                    valid[idx++] = standingMap.get(type).get();
                    valid[idx++] = wallMap.get(type).get();
                }
                return ForgeHooks.createBlockEntityType(valid);
            });
        TorchesRegistry.registerBlockEntityType(beHolder);

        ForgeHooks.registerModBus(context, BLOCKS, ITEMS, BLOCK_ENTITIES);
        ForgeHooks.registerCommon();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeHooks.registerClient(context);
        }
    }

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        ForgeHooks.sendToClient(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ForgeHooks.sendToServer(payload);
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
