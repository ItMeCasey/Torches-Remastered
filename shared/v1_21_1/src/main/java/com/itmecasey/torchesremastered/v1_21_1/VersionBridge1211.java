package com.itmecasey.torchesremastered.v1_21_1;

import com.itmecasey.torchesremastered.TorchesConstants;
import com.itmecasey.torchesremastered.block.UtilityTorchBlock;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.block.UtilityWallTorchBlock;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class VersionBridge1211 implements VersionBridge {

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().location().toString();
    }

    @Override
    public String getBlockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    @Override
    public String getEntityTypeId(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    @Override
    public List<String> getAllEntityTypeIds() {
        List<String> ids = new ArrayList<>();
        for (ResourceLocation key : BuiltInRegistries.ENTITY_TYPE.keySet()) {
            ids.add(key.toString());
        }
        return ids;
    }

    @Override
    public boolean isHostileCategory(MobCategory category) {
        return category == MobCategory.MONSTER;
    }

    @Override
    public boolean isCreatureCategory(MobCategory category) {
        return category == MobCategory.CREATURE
            || category == MobCategory.AMBIENT
            || category == MobCategory.AXOLOTLS
            || category == MobCategory.WATER_CREATURE
            || category == MobCategory.WATER_AMBIENT
            || category == MobCategory.UNDERGROUND_WATER_CREATURE;
    }

    @Override
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> createPayloadType(String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TorchesConstants.MOD_ID, path));
    }

    @Override
    public UtilityTorchBlockEntity createTorchBlockEntity(BlockPos pos, BlockState state, TorchType type) {
        return new UtilityTorchBlockEntity1211(pos, state, type);
    }

    @Override
    public BlockBehaviour.Properties createTorchProperties(String path) {
        return BlockBehaviour.Properties.of()
            .noCollission()
            .instabreak()
            .lightLevel(state -> 14)
            .sound(SoundType.WOOD)
            .pushReaction(PushReaction.DESTROY);
    }

    @Override
    public Item createTorchItem(Block standing, Block wall, String path) {
        return new StandingAndWallBlockItem(standing, wall, new Item.Properties(), Direction.DOWN);
    }

    @Override
    public void spawnTorchParticle(Level level, double x, double y, double z, int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        level.addParticle(new DustParticleOptions(new Vector3f(r, g, b), 0.75f), x, y, z, 0.0, 0.01, 0.0);
    }

    @Override
    public void triggerRandomTick(BlockState state, ServerLevel level, BlockPos pos) {
        state.randomTick(level, pos, level.getRandom());
    }

    @Override
    public Screen createTorchConfigScreen(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        return ClientScreens1211.torchConfig(pos, type, settings, hasSignal);
    }

    @Override
    public void openTorchConfigScreen(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(createTorchConfigScreen(pos, type, settings, hasSignal)));
    }

    @Override
    public Camera getMainCamera(Minecraft mc) {
        return mc.gameRenderer.getMainCamera();
    }
}
