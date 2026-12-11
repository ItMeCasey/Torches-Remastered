package com.itmecasey.torchesremastered.client;

import com.itmecasey.torchesremastered.core.FilterMode;
import com.itmecasey.torchesremastered.core.GuiTheme;
import com.itmecasey.torchesremastered.core.RedstoneMode;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.core.TorchesConfig;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Version independent layout, drawing and input of the Shift+Right-Click configuration screen.
 * Compact design: one row per setting, a glyph and name at the left and a small cycle button at the right
 * (left click = next option, right click = previous option). Each Minecraft version only supplies a {@link Painter}.
 */
public final class TorchConfigUi {

    /** The few drawing calls that differ between Minecraft versions. */
    public interface Painter {
        void fill(int x1, int y1, int x2, int y2, int argb);

        void text(String s, int x, int y, int argb);

        int textWidth(String s);

        void item(ItemStack stack, int x, int y);

        void tooltip(String s, int mouseX, int mouseY);
    }

    private record Region(int x, int y, int w, int h, Runnable next, Runnable prev) {
        boolean hit(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    // ---- pixel glyphs ('#' = lit pixel) ----
    static final String[] POWER = {"...#...", ".#.#.#.", "#..#..#", "#.....#", "#.....#", ".#...#.", "..###.."};
    static final String[] EYE = {"...###...", ".##...##.", "#..###..#", ".##...##.", "...###..."};
    static final String[] CUBE = {"..#####", ".#....#", "#####.#", "#...#.#", "#...###", "#...#..", "#####.."};
    static final String[] DUST = {"...#...", "..###..", ".#####.", "#######", ".#####.", "..###..", "...#..."};
    static final String[] IGNORE = {"..###..", ".#...#.", "#...#.#", "#..#..#", "#.#...#", ".#...#.", "..###.."};
    static final String[] SIGNAL_ON = {"...#...", "..###..", ".#####.", "...#...", "...#...", "...#...", "...#..."};
    static final String[] SIGNAL_OFF = {"...#...", "...#...", "...#...", "...#...", ".#####.", "..###..", "...#..."};
    static final String[] CHECK = {".......", "......#", ".....#.", "#...#..", ".#.#...", "..#....", "......."};
    static final String[] CROSS = {"#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#"};
    static final String[] PLUS = {"...#...", "...#...", "...#...", "#######", "...#...", "...#...", "...#..."};
    static final String[] MINUS = {".......", ".......", ".......", "#######", ".......", ".......", "......."};
    static final String[] FUNNEL = {"#######", ".#####.", "..###..", "...#...", "...#...", "...#...", "...#..."};
    static final String[] CHEVRON = {"#....", ".#...", "..#..", "...#.", "..#..", ".#...", "#...."};
    private static final String[] ARROW_L = {"..#", ".#.", "#..", ".#.", "..#"};
    private static final String[] ARROW_R = {"#..", ".#.", "..#", ".#.", "#.."};

    private static final int W = 196;
    private static final int HEADER = 30;
    private static final int PAD = 10;
    private static final int ROW_H = 18;
    private static final int PITCH = 21;
    private static final int BTN_W = 98;
    private static final int LIST_ROWS = 3;
    private static final int LIST_H = 13;
    private static final int[][] BAYER = {{0, 2}, {3, 1}};

    private final TorchConfigScreenModel model;
    private final ItemStack icon;
    private final Supplier<Path> gameDir;
    private final Supplier<String> inputText;
    private final Consumer<String> setInput;
    private final Runnable close;
    private final List<Region> regions = new ArrayList<>();

    private int screenW;
    private int screenH;
    private int left;
    private int top;
    private int panelH;
    private int listScroll;
    private int mx;
    private int my;
    private String tipText;

    public TorchConfigUi(TorchConfigScreenModel model, ItemStack icon, Supplier<Path> gameDir,
                         Supplier<String> inputText, Consumer<String> setInput, Runnable close) {
        this.model = model;
        this.icon = icon;
        this.gameDir = gameDir;
        this.inputText = inputText;
        this.setInput = setInput;
        this.close = close;
    }

    public TorchConfigScreenModel model() {
        return model;
    }

    public GuiTheme theme() {
        return GuiTheme.get(gameDir.get());
    }

    private boolean blocker() {
        return model.torchType().isSpawnBlocker();
    }

    private int rowsEnd() {
        return HEADER + 8 + 5 * PITCH;
    }

    public void layout(int screenWidth, int screenHeight) {
        screenW = screenWidth;
        screenH = screenHeight;
        panelH = blocker() ? rowsEnd() + 22 + LIST_ROWS * LIST_H + 8 + ROW_H + PAD : rowsEnd() + 4 + ROW_H + PAD;
        left = (screenWidth - W) / 2;
        top = Math.max(4, (screenHeight - panelH) / 2);
    }

    private int inputBoxY() {
        return top + rowsEnd() + 2;
    }

    /** Position of the text field the screen places over the drawn input box. */
    public int inputX() {
        return left + PAD + 5;
    }

    public int inputY() {
        return inputBoxY() + 4;
    }

    public int inputW() {
        return W - 2 * PAD - 30 - 10;
    }

    private int themeX() {
        return left + W - 20;
    }

    private int themeY() {
        return top + 8;
    }

    // ------------------------------------------------------------------ input

    /** Left click cycles forward (button 0), right click cycles backward (button 1). */
    public boolean click(double x, double y, int button) {
        if (button != 0 && button != 1) {
            return false;
        }
        if (button == 0 && x >= themeX() && x < themeX() + 10 && y >= themeY() && y < themeY() + 10) {
            GuiTheme.cycle(gameDir.get());
            return true;
        }
        for (Region r : regions) {
            if (r.hit(x, y)) {
                Runnable action = button == 0 ? r.next() : r.prev();
                if (action != null) {
                    action.run();
                }
                return true;
            }
        }
        return false;
    }

    public boolean scroll(double dy) {
        if (!blocker()) {
            return false;
        }
        int max = Math.max(0, shownEntries().size() - LIST_ROWS);
        listScroll = Math.max(0, Math.min(max, listScroll - (int) Math.signum(dy)));
        return true;
    }

    /** The filter entries, narrowed by whatever is typed in the field. */
    private List<String> shownEntries() {
        String q = inputText.get() == null ? "" : inputText.get().trim().toLowerCase(java.util.Locale.ROOT);
        List<String> all = model.settings().getEntityFilter();
        if (q.isEmpty()) {
            return all;
        }
        List<String> out = new ArrayList<>();
        for (String e : all) {
            if (e.contains(q)) {
                out.add(e);
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- drawing

    private void glyph(Painter p, String[] g, int x, int y, int color) {
        for (int r = 0; r < g.length; r++) {
            String row = g[r];
            int c = 0;
            while (c < row.length()) {
                if (row.charAt(c) == '#') {
                    int start = c;
                    while (c < row.length() && row.charAt(c) == '#') {
                        c++;
                    }
                    p.fill(x + start, y + r, x + c, y + r + 1, color);
                } else {
                    c++;
                }
            }
        }
    }

    private static String[] chevrons(int n) {
        String[] out = new String[CHEVRON.length];
        for (int r = 0; r < out.length; r++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                sb.append(CHEVRON[r]);
            }
            out[r] = sb.substring(0, sb.length() - 1);
        }
        return out;
    }

    /** A box with centered glyph and/or label, no action of its own. */
    private void box(Painter p, GuiTheme t, int x, int y, int w, int h, String[] g, String label,
                     boolean selected, int color, boolean hover) {
        p.fill(x, y, x + w, y + h, t.edge);
        p.fill(x + 1, y + 1, x + w - 1, y + h - 1, selected ? t.selected : t.button);
        p.fill(x + 1, y + 1, x + w - 1, y + 2, 0x18FFFFFF);
        if (hover) {
            p.fill(x + 1, y + 1, x + w - 1, y + h - 1, t.hover);
        }
        int gw = g == null ? 0 : g[0].length();
        int tw = label == null ? 0 : p.textWidth(label);
        int gap = g != null && label != null ? 4 : 0;
        int sx = x + (w - (gw + gap + tw)) / 2;
        if (g != null) {
            glyph(p, g, sx, y + (h - g.length) / 2, color);
        }
        if (label != null) {
            p.text(label, sx + gw + gap, y + (h - 7) / 2, color);
        }
    }

    private boolean over(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** A plain action button (Save, Cancel, Add). */
    private void action(Painter p, GuiTheme t, int x, int y, int w, int h, String[] g, String label,
                        boolean selected, int color, String tip, Runnable run) {
        boolean hov = over(x, y, w, h);
        box(p, t, x, y, w, h, g, label, selected, color, hov);
        if (hov && tip != null) {
            tipText = tip;
        }
        regions.add(new Region(x, y, w, h, run, null));
    }

    /** One setting: glyph and name at the left, a small cycle button with arrows at the right. */
    private void row(Painter p, GuiTheme t, int y, String[] g, String name, String[] valueGlyph, String value,
                     boolean highlight, int valueColor, String tip, Runnable next, Runnable prev) {
        glyph(p, g, left + PAD, y + (ROW_H - g.length) / 2, t.muted);
        p.text(name, left + PAD + 14, y + (ROW_H - 7) / 2, t.text);

        int bx = left + W - PAD - BTN_W;
        boolean hov = over(bx, y, BTN_W, ROW_H);
        box(p, t, bx, y, BTN_W, ROW_H, null, null, highlight, valueColor, hov);
        glyph(p, ARROW_L, bx + 4, y + (ROW_H - 5) / 2, t.muted);
        glyph(p, ARROW_R, bx + BTN_W - 7, y + (ROW_H - 5) / 2, t.muted);
        int cw = BTN_W - 20;
        int gw = valueGlyph == null ? 0 : valueGlyph[0].length();
        int tw = p.textWidth(value);
        int gap = valueGlyph != null ? 4 : 0;
        int sx = bx + 10 + (cw - (gw + gap + tw)) / 2;
        if (valueGlyph != null) {
            glyph(p, valueGlyph, sx, y + (ROW_H - valueGlyph.length) / 2, valueColor);
        }
        p.text(value, sx + gw + gap, y + (ROW_H - 7) / 2, valueColor);
        if (hov) {
            tipText = tip + "  (right-click: back)";
        }
        regions.add(new Region(bx, y, BTN_W, ROW_H, next, prev));
    }

    private String description() {
        return switch (model.torchType()) {
            case MOB_TORCH -> "Hostile spawns";
            case CREATURE_TORCH -> "Passive spawns";
            case COMBINED_TORCH -> "All spawns";
            case TICK_TORCH -> "Nearby ticks";
        };
    }

    private void cycleSize(int dir) {
        int[] sizes = model.torchType().allowedSizes();
        int i = 0;
        for (int k = 0; k < sizes.length; k++) {
            if (sizes[k] == model.settings().getCubeSize()) {
                i = k;
            }
        }
        model.setCubeSize(sizes[(i + dir + sizes.length) % sizes.length]);
    }

    private void cycleRedstone(int dir) {
        RedstoneMode[] modes = RedstoneMode.values();
        model.setRedstoneMode(modes[(model.redstoneMode().ordinal() + dir + modes.length) % modes.length]);
    }

    private void cycleSpeed(int dir) {
        int steps = Math.max(1, TorchesConfig.get().clampedMaxTickMultiplier() / 2);
        int i = model.settings().getTickMultiplier() / 2 - 1;
        i = ((i + dir) % steps + steps) % steps;
        model.setTickMultiplier((i + 1) * 2);
    }

    public void render(Painter p, int mouseX, int mouseY) {
        mx = mouseX;
        my = mouseY;
        regions.clear();
        tipText = null;
        GuiTheme t = theme();
        TorchType type = model.torchType();
        int accent = type.accentArgb();

        p.fill(0, 0, screenW, screenH, 0x90000000);
        p.fill(left - 1, top - 1, left + W + 1, top + panelH + 1, t.edge);
        p.fill(left, top, left + W, top + panelH, t.window);
        p.fill(left, top, left + W, top + HEADER, t.panel);
        p.fill(left, top + HEADER, left + W, top + HEADER + 1, t.edge);
        p.fill(left, top, left + W, top + 2, accent);

        p.item(icon, left + 8, top + 8);
        p.text(type.displayName(), left + 30, top + 7, t.title);
        p.text(description(), left + 30, top + 18, t.muted);
        String coords = model.pos().getX() + ", " + model.pos().getY() + ", " + model.pos().getZ();
        p.text(coords, left + W - PAD - p.textWidth(coords), top + 18, t.muted);
        drawThemeButton(p, t);

        int y = top + HEADER + 8;

        boolean on = model.settings().isEnabled();
        boolean paused = on && !model.settings().getRedstoneMode().isActive(model.hasSignal());
        row(p, t, y, POWER, "Power", null, !on ? "Off" : paused ? "Paused" : "Active", on && !paused,
            !on ? t.muted : paused ? t.heading : t.good, "Turn this torch on or off",
            model::toggleEnabled, model::toggleEnabled);
        y += PITCH;

        boolean preview = model.settings().isShowBoundsPreview();
        row(p, t, y, EYE, "Preview", null, preview ? "Shown" : "Hidden", preview,
            preview ? t.selectedText : t.text, "Show the affected area in the world",
            model::toggleBoundsPreview, model::toggleBoundsPreview);
        y += PITCH;

        int s = model.settings().getCubeSize();
        row(p, t, y, CUBE, "Area", null, s + "x" + s + "x" + s, false, t.text,
            s + " x " + s + " x " + s + " blocks around the torch", () -> cycleSize(1), () -> cycleSize(-1));
        y += PITCH;

        RedstoneMode rm = model.redstoneMode();
        String[][] rsGlyphs = {IGNORE, SIGNAL_ON, SIGNAL_OFF};
        String[] rsLabels = {"Ignore", "On signal", "No signal"};
        String[] rsTips = {"Always active", "Active while powered", "Active while not powered"};
        row(p, t, y, DUST, "Redstone", rsGlyphs[rm.ordinal()], rsLabels[rm.ordinal()], false, t.text,
            rsTips[rm.ordinal()], () -> cycleRedstone(1), () -> cycleRedstone(-1));
        y += PITCH;

        if (type.isTickAccelerator()) {
            int mult = model.settings().getTickMultiplier();
            row(p, t, y, CHEVRON, "Speed", chevrons(Math.min(mult / 2, 4)), mult + "x", false, t.text,
                "Extra ticks per game tick", () -> cycleSpeed(1), () -> cycleSpeed(-1));
            y += PITCH;
        } else {
            boolean allExcept = model.filterMode() == FilterMode.BLOCK_ALL_EXCEPT;
            row(p, t, y, FUNNEL, "Filter", null, allExcept ? "All except" : "Only listed", false, t.heading,
                allExcept ? "Blocks everything except the mobs listed below" : "Blocks only the mobs listed below",
                model::cycleFilterMode, model::cycleFilterMode);
            y += PITCH;
            drawFilter(p, t, y);
            y += 22 + LIST_ROWS * LIST_H + 4;
        }

        int footY = top + panelH - PAD - ROW_H;
        int half = (W - 2 * PAD - 6) / 2;
        action(p, t, left + PAD, footY, half, ROW_H, CHECK, "Save", true, t.selectedText, "Apply these settings", () -> {
            model.saveAndSync();
            close.run();
        });
        action(p, t, left + PAD + half + 6, footY, half, ROW_H, CROSS, "Cancel", false, t.text,
            "Close without saving", close);

        if (tipText != null) {
            p.tooltip(tipText, mx, my);
        }
    }

    private void drawFilter(Painter p, GuiTheme t, int y) {
        int boxW = W - 2 * PAD - 30;
        p.fill(left + PAD, y + 2, left + PAD + boxW, y + 18, t.edge);
        p.fill(left + PAD + 1, y + 3, left + PAD + boxW - 1, y + 17, t.panel);
        action(p, t, left + W - PAD - 26, y + 2, 26, 16, PLUS, null, false, t.good, "Add the typed entity id", () -> {
            if (model.addFilterEntry(inputText.get())) {
                setInput.accept("");
                model.setFilterSearch("");
            }
        });

        int listY = y + 22;
        int listW = W - 2 * PAD - 6;
        List<String> entries = shownEntries();
        int max = Math.max(0, entries.size() - LIST_ROWS);
        listScroll = Math.max(0, Math.min(max, listScroll));
        if (entries.isEmpty()) {
            String none = "No entities listed";
            p.text(none, left + (W - p.textWidth(none)) / 2, listY + 16, t.muted);
        }
        for (int row = 0; row < LIST_ROWS; row++) {
            int idx = listScroll + row;
            if (idx >= entries.size()) {
                break;
            }
            String entry = entries.get(idx);
            int ry = listY + row * LIST_H;
            boolean hov = over(left + PAD, ry, listW, LIST_H);
            if (hov) {
                p.fill(left + PAD, ry, left + PAD + listW, ry + LIST_H, t.hover);
            }
            String shown = entry;
            int avail = listW - 4 - 7 - 8;
            while (shown.length() > 3 && p.textWidth(shown) > avail) {
                shown = shown.substring(0, shown.length() - 1);
            }
            p.text(shown, left + PAD + 4, ry + (LIST_H - 7) / 2, t.text);
            glyph(p, MINUS, left + PAD + listW - 11, ry + (LIST_H - 7) / 2, t.muted);
            Runnable act = () -> model.removeFilterEntry(entry);
            regions.add(new Region(left + PAD, ry, listW, LIST_H, act, null));
            if (hov) {
                tipText = "Remove " + entry;
            }
        }
        if (entries.size() > LIST_ROWS) {
            int track = LIST_ROWS * LIST_H;
            int thumb = Math.max(8, track * LIST_ROWS / entries.size());
            int ty = listY + (track - thumb) * listScroll / max;
            p.fill(left + W - PAD - 4, ty, left + W - PAD, ty + thumb, t.thumb);
        }
    }

    private void drawThemeButton(Painter p, GuiTheme t) {
        int x = themeX();
        int y = themeY();
        boolean hov = over(x, y, 10, 10);
        p.fill(x, y, x + 10, y + 10, t.edge);
        p.fill(x + 1, y + 1, x + 9, y + 9, hov ? t.button + 0x00101010 : t.button);
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 6; c++) {
                double tone = (r + c) / 10.0;
                double level = Math.max(0, Math.min(4, Math.round(tone * 4 + BAYER[r & 1][c & 1] / 4.0 - 0.375))) / 4.0;
                int v = (int) Math.round(240 - level * 216);
                p.fill(x + 2 + c, y + 2 + r, x + 3 + c, y + 3 + r, 0xFF000000 | (v << 16) | (v << 8) | v);
            }
        }
        if (hov) {
            tipText = "Theme: " + t.label();
        }
    }
}
