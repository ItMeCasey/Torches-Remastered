package com.itmecasey.torchesremastered.core;

/**
 * Redstone activation mode for a placed torch.
 */
public enum RedstoneMode {
    IGNORE("Ignore Redstone"),
    HIGH("Active With Signal"),
    LOW("Active Without Signal");

    private final String label;

    RedstoneMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean isActive(boolean hasRedstoneSignal) {
        return switch (this) {
            case IGNORE -> true;
            case HIGH -> hasRedstoneSignal;
            case LOW -> !hasRedstoneSignal;
        };
    }

    public RedstoneMode next() {
        RedstoneMode[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static RedstoneMode byName(String name) {
        for (RedstoneMode m : values()) {
            if (m.name().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return IGNORE;
    }
}
