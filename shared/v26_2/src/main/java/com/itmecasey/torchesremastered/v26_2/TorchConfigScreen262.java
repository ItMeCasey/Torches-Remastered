package com.itmecasey.torchesremastered.v26_2;

import com.mojang.blaze3d.platform.InputConstants;
import com.itmecasey.torchesremastered.client.TorchConfigScreenModel;
import com.itmecasey.torchesremastered.client.TorchConfigUi;
import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import com.itmecasey.torchesremastered.registry.TorchesRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Shift+Right-Click configuration screen for Minecraft 26.2 and 26.3 (layout lives in {@link TorchConfigUi}). */
public final class TorchConfigScreen262 extends Screen {
    private final TorchConfigUi ui;
    private EditBox filterInput;

    public TorchConfigScreen262(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        super(Component.literal(type.displayName()));
        TorchConfigScreenModel model = new TorchConfigScreenModel(pos, type, settings, hasSignal);
        this.ui = new TorchConfigUi(
            model,
            new ItemStack(TorchesRegistry.item(type)),
            () -> Minecraft.getInstance().gameDirectory.toPath(),
            () -> filterInput == null ? "" : filterInput.getValue(),
            v -> {
                if (filterInput != null) {
                    filterInput.setValue(v);
                }
            },
            this::onClose
        );
    }

    @Override
    protected void init() {
        clearWidgets();
        ui.layout(this.width, this.height);
        if (ui.model().torchType().isSpawnBlocker()) {
            filterInput = new EditBox(this.font, ui.inputX(), ui.inputY(), ui.inputW(), 12, Component.literal("entity"));
            filterInput.setBordered(false);
            filterInput.setMaxLength(128);
            filterInput.setHint(Component.literal("minecraft:creeper"));
            filterInput.setResponder(ui.model()::setFilterSearch);
            addRenderableWidget(filterInput);
        } else {
            filterInput = null;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return ui.click(event.x(), event.y(), uiButton(event.button())) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return ui.scroll(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        ui.render(new Paint(g, this.font), mouseX, mouseY);
        if (filterInput != null) {
            filterInput.setTextColor(ui.theme().text);
            filterInput.extractRenderState(g, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Paint(GuiGraphicsExtractor g, Font font) implements TorchConfigUi.Painter {
        @Override
        public void fill(int x1, int y1, int x2, int y2, int argb) {
            g.fill(x1, y1, x2, y2, argb);
        }

        @Override
        public void text(String s, int x, int y, int argb) {
            g.text(font, s, x, y, argb, false);
        }

        @Override
        public int textWidth(String s) {
            return font.width(s);
        }

        @Override
        public void item(ItemStack stack, int x, int y) {
            g.item(stack, x, y);
        }

        @Override
        public void tooltip(String s, int mouseX, int mouseY) {
            g.setTooltipForNextFrame(font, Component.literal(s), mouseX, mouseY);
        }
    }

    /**
     * The game's mouse button as the shared screens number it (0 left, 1 right, 2 middle). 26.3 numbers them 1, 3, 2.
     * Looked up by name at run time: InputConstants.MOUSE_BUTTON_* would be copied into the class at compile time,
     * and the combined jar runs this class on versions other than the one it was compiled for.
     */
    private static int uiButton(int button) {
        if (button == InputConstants.getKey("key.mouse.left").getValue()) {
            return 0;
        }
        if (button == InputConstants.getKey("key.mouse.right").getValue()) {
            return 1;
        }
        return button == InputConstants.getKey("key.mouse.middle").getValue() ? 2 : button;
    }
}
