package com.itmecasey.torchesremastered.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoreTests {

    @Test
    void cubeBoundsMatchesExactCubeDimensions() {
        CubeBounds b3 = CubeBounds.of(10, 64, -5, 3);
        assertEquals(3, b3.sizeX());
        assertEquals(3, b3.sizeY());
        assertEquals(3, b3.sizeZ());
        assertTrue(b3.containsBlock(9, 63, -6));
        assertTrue(b3.containsBlock(11, 65, -4));
        assertFalse(b3.containsBlock(12, 64, -5));

        CubeBounds b8 = CubeBounds.of(0, 64, 0, 8);
        assertEquals(8, b8.sizeX());
        assertEquals(8, b8.sizeY());
        assertEquals(8, b8.sizeZ());
        assertTrue(b8.containsBlock(-4, 60, -4));
        assertTrue(b8.containsBlock(3, 67, 3));
        assertFalse(b8.containsBlock(4, 64, 0));

        CubeBounds b64 = CubeBounds.of(0, 0, 0, 64);
        assertEquals(64, b64.sizeX());
        assertTrue(b64.containsEntity(31.9, 31.9, 31.9));
        assertFalse(b64.containsEntity(32.0, 0.0, 0.0));
    }

    @Test
    void tickDeduplicatorPreventsStackingInSameTick() {
        TickDeduplicator dedup = new TickDeduplicator();
        assertTrue(dedup.tryClaim("minecraft:overworld", 100L, 42L));
        assertFalse(dedup.tryClaim("minecraft:overworld", 100L, 42L));
        assertTrue(dedup.tryClaim("minecraft:the_nether", 100L, 42L));
        assertTrue(dedup.tryClaim("minecraft:overworld", 101L, 42L));
    }

    @Test
    void spawnFilterRespectsBlacklistAndWhitelist() {
        TorchSettings settings = new TorchSettings(TorchType.MOB_TORCH);
        assertTrue(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, true, false, "minecraft:zombie"));
        assertFalse(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, false, true, "minecraft:cow"));

        settings.addFilterEntry("minecraft:zombie");
        assertFalse(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, true, false, "minecraft:zombie"));
        assertTrue(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, true, false, "minecraft:skeleton"));

        settings.setFilterMode(FilterMode.BLOCK_ONLY);
        assertTrue(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, true, false, "minecraft:zombie"));
        assertFalse(settings.shouldBlockSpawn(TorchType.MOB_TORCH, false, true, false, "minecraft:skeleton"));
    }

    @Test
    void redstoneModesEvaluateSignalProperly() {
        assertTrue(RedstoneMode.IGNORE.isActive(false));
        assertTrue(RedstoneMode.IGNORE.isActive(true));
        assertFalse(RedstoneMode.HIGH.isActive(false));
        assertTrue(RedstoneMode.HIGH.isActive(true));
        assertTrue(RedstoneMode.LOW.isActive(false));
        assertFalse(RedstoneMode.LOW.isActive(true));
    }
}
