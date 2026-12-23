package com.itmecasey.torchesremastered.v26_2;

import com.itmecasey.torchesremastered.core.TorchSettings;
import com.itmecasey.torchesremastered.core.TorchType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens262 {
    private ClientScreens262() {}

    static Screen torchConfig(BlockPos pos, TorchType type, TorchSettings settings, boolean hasSignal) {
        return new TorchConfigScreen262(pos, type, settings, hasSignal);
    }
}
