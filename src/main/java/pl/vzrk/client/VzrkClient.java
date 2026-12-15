package pl.vzrk.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pl.vzrk.client.gui.ModulesScreen;

public class VzrkClient implements ClientModInitializer {
    public static KeyBinding OPEN_KEY;
    public static KeyBinding RESTORE_KEY;

    @Override
    public void onInitializeClient() {
        Config.load();

        OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vzrk.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.vzrk"));
        RESTORE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vzrk.restore", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "category.vzrk"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN_KEY.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ModulesScreen());
            }
            while (RESTORE_KEY.wasPressed()) {
                if (mc.currentScreen == null) HotbarRestorer.start(mc);
            }
            HotbarRestorer.tick(mc);
        });
    }
}
