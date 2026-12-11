package com.itmecasey.torchesremastered.registry;

import com.itmecasey.torchesremastered.block.UtilityTorchBlock;
import com.itmecasey.torchesremastered.block.UtilityTorchBlockEntity;
import com.itmecasey.torchesremastered.block.UtilityWallTorchBlock;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.platform.VersionBridge;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Shared registry holders populated by each loader's native registration mechanism.
 */
public final class TorchesRegistry {
    private static final Map<TorchType, Supplier<Block>> STANDING_BLOCKS = new EnumMap<>(TorchType.class);
    private static final Map<TorchType, Supplier<Block>> WALL_BLOCKS = new EnumMap<>(TorchType.class);
    private static final Map<TorchType, Supplier<Item>> ITEMS = new EnumMap<>(TorchType.class);
    private static Supplier<BlockEntityType<UtilityTorchBlockEntity>> blockEntityType;

    private TorchesRegistry() {}

    public static void registerStandingBlock(TorchType type, Supplier<Block> supplier) {
        STANDING_BLOCKS.put(type, supplier);
    }

    public static void registerWallBlock(TorchType type, Supplier<Block> supplier) {
        WALL_BLOCKS.put(type, supplier);
    }

    public static void registerItem(TorchType type, Supplier<Item> supplier) {
        ITEMS.put(type, supplier);
    }

    public static void registerBlockEntityType(Supplier<BlockEntityType<UtilityTorchBlockEntity>> supplier) {
        blockEntityType = supplier;
    }

    public static Block standingBlock(TorchType type) {
        return STANDING_BLOCKS.get(type).get();
    }

    public static Block wallBlock(TorchType type) {
        return WALL_BLOCKS.get(type).get();
    }

    public static Item item(TorchType type) {
        return ITEMS.get(type).get();
    }

    public static BlockEntityType<UtilityTorchBlockEntity> blockEntityType() {
        return blockEntityType.get();
    }

    public static UtilityTorchBlock createStandingBlock(TorchType type) {
        return new UtilityTorchBlock(type, VersionBridge.Holder.get().createTorchProperties(type.id()));
    }

    public static UtilityWallTorchBlock createWallBlock(TorchType type, Block standing) {
        return new UtilityWallTorchBlock(type, VersionBridge.Holder.get().createTorchProperties(type.wallId()));
    }

    public static Item createTorchItem(TorchType type, Block standing, Block wall) {
        return VersionBridge.Holder.get().createTorchItem(standing, wall, type.id());
    }
}
