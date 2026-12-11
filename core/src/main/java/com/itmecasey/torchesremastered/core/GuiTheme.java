package com.itmecasey.torchesremastered.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * The three looks of the Torches Remastered configuration screen (Dark, Medium, Light),
 * persisted in {@code config/torchesremastered-gui.txt}.
 */
public enum GuiTheme {
    DARK("dark", 0xFF191C22, 0xFF080A0C, 0xFF20242B, 0xFFE0E4EB, 0xFF868E9C, 0xFFE0E4EB, 0xFF343E50, 0xFFFFFFFF, 0x30FFFFFF, 0xFF868E9C, 0xFFE0A860, 0xFF9FD6A8, 0xFF2C323C),
    MEDIUM("medium", 0xFF444A55, 0xFF181B21, 0xFF505763, 0xFFEEF1F6, 0xFFB0B8C5, 0xFFEEF1F6, 0xFF68768A, 0xFFFFFFFF, 0x30FFFFFF, 0xFFB0B8C5, 0xFFF0B060, 0xFFA8E0B0, 0xFF5E6877),
    LIGHT("light", 0xFFCFD4DB, 0xFF58606B, 0xFFE0E4EA, 0xFF1C2028, 0xFF626A77, 0xFF1C2028, 0xFFB0C4E2, 0xFF10141A, 0x20000000, 0xFF626A77, 0xFF8A5A10, 0xFF2E7A3E, 0xFFB8BEC8);

    public final String id;
    public final int window;
    public final int edge;
    public final int panel;
    public final int text;
    public final int muted;
    public final int title;
    public final int selected;
    public final int selectedText;
    public final int hover;
    public final int thumb;
    public final int heading;
    public final int good;
    public final int button;

    GuiTheme(
        String id,
        int window,
        int edge,
        int panel,
        int text,
        int muted,
        int title,
        int selected,
        int selectedText,
        int hover,
        int thumb,
        int heading,
        int good,
        int button
    ) {
        this.id = id;
        this.window = window;
        this.edge = edge;
        this.panel = panel;
        this.text = text;
        this.muted = muted;
        this.title = title;
        this.selected = selected;
        this.selectedText = selectedText;
        this.hover = hover;
        this.thumb = thumb;
        this.heading = heading;
        this.good = good;
        this.button = button;
    }

    public String label() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }

    public GuiTheme next() {
        GuiTheme[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    private static GuiTheme current;

    private static Path file(Path gameDir) {
        return gameDir.resolve("config").resolve("torchesremastered-gui.txt");
    }

    public static synchronized GuiTheme get(Path gameDir) {
        if (current == null) {
            current = DARK;
            try {
                Path f = file(gameDir);
                if (Files.isRegularFile(f)) {
                    String saved = Files.readString(f, StandardCharsets.UTF_8).trim();
                    for (GuiTheme theme : values()) {
                        if (theme.id.equalsIgnoreCase(saved)) {
                            current = theme;
                        }
                    }
                }
            } catch (IOException | RuntimeException ignored) {
                // Default to DARK
            }
        }
        return current;
    }

    public static synchronized GuiTheme cycle(Path gameDir) {
        current = get(gameDir).next();
        try {
            Path f = file(gameDir);
            Files.createDirectories(f.getParent());
            Files.writeString(f, current.id + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignored) {
            // Session-only fallback
        }
        return current;
    }
}
