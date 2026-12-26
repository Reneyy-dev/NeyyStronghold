package dev.neyy.stronghold.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class NeyyStrongholdClient implements ClientModInitializer {
    public static final CaptureSession SESSION = new CaptureSession();
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        KeyBinding captureKey = register("key.neyystronghold.capture", GLFW.GLFW_KEY_H);
        KeyBinding panelKey = register("key.neyystronghold.panel", GLFW.GLFW_KEY_G);

        HudOverlay.register();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SESSION.clear());

        // Opening a screen inside the command would be undone when chat closes, so defer to the next tick.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("ns").executes(context -> {
                    openRequested = true;
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (captureKey.wasPressed()) {
                if (client.player != null) {
                    client.player.sendMessage(CaptureService.capture(client), true);
                }
            }
            boolean pressed = false;
            while (panelKey.wasPressed()) {
                pressed = true;
            }
            if ((pressed || openRequested) && client.player != null && client.currentScreen == null) {
                openRequested = false;
                client.setScreen(new StrongholdScreen());
            }
        });
    }

    private static KeyBinding register(String key, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(key, InputUtil.Type.KEYSYM, code, "category.neyystronghold"));
    }
}
