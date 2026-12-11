package com.itmecasey.torchesremastered.core;

/**
 * Defines the four utility torch types in Torches Remastered.
 */
public enum TorchType {
    MOB_TORCH(
        "mob_torch",
        "Mob Torch",
        0xFFE03E3E,
        true,
        false,
        new int[]{8, 16, 32, 64},
        16
    ),
    CREATURE_TORCH(
        "creature_torch",
        "Creature Torch",
        0xFF2ECC71,
        false,
        true,
        new int[]{8, 16, 32, 64},
        16
    ),
    COMBINED_TORCH(
        "combined_torch",
        "Sanctuary Torch",
        0xFFF1C40F,
        true,
        true,
        new int[]{8, 16, 32, 64},
        16
    ),
    TICK_TORCH(
        "tick_torch",
        "Chrono Torch",
        0xFF2EC4D6,
        false,
        false,
        new int[]{3, 9},
        3
    );

    private final String id;
    private final String displayName;
    private final int accentArgb;
    private final boolean blocksHostile;
    private final boolean blocksCreature;
    private final int[] allowedSizes;
    private final int defaultSize;

    TorchType(
        String id,
        String displayName,
        int accentArgb,
        boolean blocksHostile,
        boolean blocksCreature,
        int[] allowedSizes,
        int defaultSize
    ) {
        this.id = id;
        this.displayName = displayName;
        this.accentArgb = accentArgb;
        this.blocksHostile = blocksHostile;
        this.blocksCreature = blocksCreature;
        this.allowedSizes = allowedSizes;
        this.defaultSize = defaultSize;
    }

    public String id() {
        return id;
    }

    public String wallId() {
        return "wall_" + id;
    }

    public String displayName() {
        return displayName;
    }

    public int accentArgb() {
        return accentArgb;
    }

    public int accentRgb() {
        return accentArgb & 0x00FFFFFF;
    }

    public boolean blocksHostile() {
        return blocksHostile;
    }

    public boolean blocksCreature() {
        return blocksCreature;
    }

    public boolean isSpawnBlocker() {
        return blocksHostile || blocksCreature;
    }

    public boolean isTickAccelerator() {
        return this == TICK_TORCH;
    }

    public int[] allowedSizes() {
        return allowedSizes.clone();
    }

    public int defaultSize() {
        return defaultSize;
    }

    public int clampSize(int requested) {
        for (int s : allowedSizes) {
            if (s == requested) {
                return s;
            }
        }
        return defaultSize;
    }

    public int nextSize(int current) {
        for (int i = 0; i < allowedSizes.length; i++) {
            if (allowedSizes[i] == current) {
                return allowedSizes[(i + 1) % allowedSizes.length];
            }
        }
        return defaultSize;
    }

    public static TorchType byId(String id) {
        for (TorchType t : values()) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return MOB_TORCH;
    }
}
