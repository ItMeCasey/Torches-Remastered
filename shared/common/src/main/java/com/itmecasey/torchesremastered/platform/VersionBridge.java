package com.itmecasey.torchesremastered.platform;

import com.itmecasey.torchesremastered.block.UtilityTorchBlock;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.block.UtilityWallTorchBlock;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Isolates Minecraft 1.21.1 vs 26.x API differences.
 */
public interface VersionBridge {

    final class Holder {
        private static VersionBridge instance;

        private Holder() {}

        public static void set(VersionBridge bridge) {
            instance = bridge;
        }

        public static VersionBridge get() {
            if (instance == null) {
                throw new IllegalStateException("VersionBridge not initialized!");
            }
            return instance;
        }
    }

    String getDimensionId(Level level);

    String getBlockId(Block block);

    String getEntityTypeId(EntityType<?> type);

    List<String> getAllEntityTypeIds();

    boolean isHostileCategory(MobCategory category);

    boolean isCreatureCategory(MobCategory category);

    <T extends CustomPacketPayload> CustomPacketPayload.Type<T> createPayloadType(String path);

    UtilityTorchBlockEntity createTorchBlockEntity(BlockPos pos, BlockState state, TorchType type);

    default UtilityTorchBlockEntity createTorchBlockEntityFromState(BlockPos pos, BlockState state) {
        TorchType type = TorchType.MOB_TORCH;
        if (state.getBlock() instanceof UtilityTorchBlock utb) {
            type = utb.getTorchType();
        } else if (state.getBlock() instanceof UtilityWallTorchBlock uwtb) {
            type = uwtb.getTorchType();
        }
        return createTorchBlockEntity(pos, state, type);
    }

    BlockBehaviour.Properties createTorchProperties(String path);

    Item createTorchItem(Block standing, Block wall, String path);

    void spawnTorchParticle(Level level, double x, double y, double z, int rgb);

    void triggerRandomTick(BlockState state, ServerLevel level, BlockPos pos);

    Screen createTorchConfigScreen(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal);

    void openTorchConfigScreen(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal);

    Camera getMainCamera(Minecraft mc);
}
