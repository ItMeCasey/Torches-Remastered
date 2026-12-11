package com.itmecasey.torchesremastered.fabric;

import com.itmecasey.torchesremastered.TorchesConstants;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.network.TorchesPayloads;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import com.itmecasey.torchesremastered.version.VersionBootstrap;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;

public final class FabricHooks {

    private FabricHooks() {}

    public static void registerContent() {
        List<Block> validBlocks = new ArrayList<>();
        for (TorchType type : TorchType.values()) {
            Block standing = Registry.register(
                BuiltInRegistries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, type.id()),
                TorchesRegistry.createStandingBlock(type)
            );
            Block wall = Registry.register(
                BuiltInRegistries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, type.wallId()),
                TorchesRegistry.createWallBlock(type, standing)
            );
            Item item = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, type.id()),
                TorchesRegistry.createTorchItem(type, standing, wall)
            );
            TorchesRegistry.registerStandingBlock(type, () -> standing);
            TorchesRegistry.registerWallBlock(type, () -> wall);
            TorchesRegistry.registerItem(type, () -> item);
            validBlocks.add(standing);
            validBlocks.add(wall);
        }

        BlockEntityType<UtilityTorchBlockEntity> beType = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, "utility_torch"),
            FabricBlockEntityTypeBuilder.create(
                VersionBridge.Holder.get()::createTorchBlockEntityFromState,
                validBlocks.toArray(Block[]::new)
            ).build()
        );
        TorchesRegistry.registerBlockEntityType(() -> beType);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            for (TorchType type : TorchType.values()) {
                entries.accept(TorchesRegistry.item(type));
            }
        });
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(
            TorchesPayloads.OpenConfigPayload.TYPE,
            TorchesPayloads.OpenConfigPayload.CODEC
        );
        PayloadTypeRegistry.playC2S().register(
            TorchesPayloads.UpdateConfigPayload.TYPE,
            TorchesPayloads.UpdateConfigPayload.CODEC
        );
    }

    public static void registerClientRender() {
        for (TorchType type : TorchType.values()) {
            BlockRenderLayerMap.INSTANCE.putBlock(TorchesRegistry.standingBlock(type), RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(TorchesRegistry.wallBlock(type), RenderType.cutout());
        }
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
            VersionBootstrap.renderBounds(context.matrixStack(), context.camera()));
    }
}
