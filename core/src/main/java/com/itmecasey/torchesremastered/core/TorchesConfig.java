package com.itmecasey.torchesremastered.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Common/server configuration loaded from config/torchesremastered.json.
 */
public final class TorchesConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int maxTickMultiplier = 8;
    public boolean accelerateBlockEntities = true;
    public boolean accelerateRandomTicks = true;
    public List<String> tickBlockBlacklist = new ArrayList<>(List.of(
        "torchesremastered:tick_torch",
        "torchesremastered:wall_tick_torch",
        "minecraft:bedrock",
        "minecraft:command_block",
        "minecraft:repeating_command_block",
        "minecraft:chain_command_block"
    ));

    private static TorchesConfig instance = new TorchesConfig();

    public static TorchesConfig get() {
        return instance;
    }

    public int clampedMaxTickMultiplier() {
        return Math.max(2, Math.min(16, maxTickMultiplier));
    }

    public static void load(Path configFile) {
        if (configFile == null) {
            return;
        }
        try {
            if (Files.exists(configFile)) {
                String json = Files.readString(configFile, StandardCharsets.UTF_8);
                TorchesConfig loaded = GSON.fromJson(json, TorchesConfig.class);
                if (loaded != null) {
                    loaded.maxTickMultiplier = loaded.clampedMaxTickMultiplier();
                    if (loaded.tickBlockBlacklist == null) {
                        loaded.tickBlockBlacklist = new ArrayList<>();
                    }
                    instance = loaded;
                    return;
                }
            }
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Fall back to defaults if config directory is read-only.
        }
    }
}
