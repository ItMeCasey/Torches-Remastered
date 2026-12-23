package com.itmecasey.torchesremastered.v26_x;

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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class VersionBridge26x implements VersionBridge {

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().identifier().toString();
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
        for (Identifier key : BuiltInRegistries.ENTITY_TYPE.keySet()) {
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
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TorchesConstants.MOD_ID, path));
    }

    @Override
    public UtilityTorchBlockEntity createTorchBlockEntity(BlockPos pos, BlockState state, TorchType type) {
        return new UtilityTorchBlockEntity26x(pos, state, type);
    }

    @Override
    public BlockBehaviour.Properties createTorchProperties(String path) {
        return BlockBehaviour.Properties.of()
            .noCollision()
            .instabreak()
            .lightLevel(state -> 14)
            .sound(SoundType.WOOD)
            .pushReaction(PushReaction.DESTROY)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TorchesConstants.MOD_ID, path)));
    }

    @Override
    public Item createTorchItem(Block standing, Block wall, String path) {
        return new StandingAndWallBlockItem(
            standing,
            wall,
            Direction.DOWN,
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TorchesConstants.MOD_ID, path)))
        );
    }

    @Override
    public void spawnTorchParticle(Level level, double x, double y, double z, int rgb) {
        level.addParticle(new DustParticleOptions(rgb, 0.75f), x, y, z, 0.0, 0.01, 0.0);
    }

    @Override
    public void triggerRandomTick(BlockState state, ServerLevel level, BlockPos pos) {
        state.randomTick(level, pos, level.getRandom());
    }

    @Override
    public Screen createTorchConfigScreen(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        return ClientScreens26x.torchConfig(pos, type, settings, hasSignal);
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
