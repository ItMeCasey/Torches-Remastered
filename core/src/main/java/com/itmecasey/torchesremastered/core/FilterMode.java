package com.itmecasey.torchesremastered.core;

/**
 * Entity filter mode for spawn-blocking torches.
 */
public enum FilterMode {
    BLOCK_ALL_EXCEPT("Block All Except"),
    BLOCK_ONLY("Block Only Listed");

    private final String label;

    FilterMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public FilterMode next() {
        return this == BLOCK_ALL_EXCEPT ? BLOCK_ONLY : BLOCK_ALL_EXCEPT;
    }

    public static FilterMode byName(String name) {
        for (FilterMode m : values()) {
            if (m.name().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return BLOCK_ALL_EXCEPT;
    }
}
