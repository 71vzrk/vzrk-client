package pl.vzrk.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

final class KeyBindingRefresh {
    private KeyBindingRefresh() {}

    static void apply(MinecraftClient mc) {
        KeyBinding.updateKeysByCode();
        if (mc != null) mc.options.write();
    }
}
