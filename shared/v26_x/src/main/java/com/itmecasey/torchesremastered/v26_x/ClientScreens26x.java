package com.itmecasey.torchesremastered.v26_x;

import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens26x {
    private ClientScreens26x() {}

    static Screen torchConfig(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        return new TorchConfigScreen26x(pos, type, settings, hasSignal);
    }
}
